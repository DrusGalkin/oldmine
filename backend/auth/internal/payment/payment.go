// Package payment creates durable orders and verifies every grant against YooKassa.
package payment

import (
	"bytes"
	"context"
	"database/sql"
	"encoding/json"
	"errors"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"os"
	"regexp"
	"strconv"
	"time"

	"github.com/gofiber/fiber/v3"
	"github.com/gofiber/fiber/v3/middleware/session"
	"github.com/google/uuid"
)

type Handler struct {
	db       *sql.DB
	client   *http.Client
	endpoint string
}
type Order struct {
	ID                         string
	UserID                     int
	Amount, ProviderID, Status string
}
type Payment struct {
	ID     string `json:"id"`
	Status string `json:"status"`
	Paid   bool   `json:"paid"`
	Test   bool   `json:"test"`
	Amount struct {
		Value    string `json:"value"`
		Currency string `json:"currency"`
	} `json:"amount"`
	Metadata     map[string]string `json:"metadata"`
	Confirmation struct {
		URL string `json:"confirmation_url"`
	} `json:"confirmation"`
}

func New(db *sql.DB) *Handler {
	return &Handler{db: db, client: &http.Client{Timeout: 20 * time.Second}, endpoint: "https://api.yookassa.ru/v3/payments"}
}
func amount() string {
	a := os.Getenv("PASS_PRICE_RUB")
	if !regexp.MustCompile(`^[1-9][0-9]{0,5}\.00$`).MatchString(a) {
		return ""
	}
	return a
}
func enabled() bool {
	u, e := url.Parse(os.Getenv("SITE_URL"))
	return e == nil && u.Scheme == "https" && u.Host != "" && amount() != "" && os.Getenv("YOOKASSA_SHOP_ID") != "" && os.Getenv("YOOKASSA_SECRET_KEY") != "" && os.Getenv("PAYMENTS_ENABLED") == "true"
}
func (h *Handler) Config(c fiber.Ctx) error {
	return c.JSON(fiber.Map{"amount": amount(), "currency": "RUB", "enabled": enabled()})
}
func failure(c fiber.Ctx, status int, message string) error {
	return c.Status(status).JSON(fiber.Map{"error": message})
}
func (h *Handler) provider(ctx context.Context, method, path, key string, body any) (Payment, error) {
	var p Payment
	var data []byte
	var err error
	if body != nil {
		data, err = json.Marshal(body)
		if err != nil {
			return p, err
		}
	}
	req, err := http.NewRequestWithContext(ctx, method, h.endpoint+path, bytes.NewReader(data))
	if err != nil {
		return p, err
	}
	req.SetBasicAuth(os.Getenv("YOOKASSA_SHOP_ID"), os.Getenv("YOOKASSA_SECRET_KEY"))
	req.Header.Set("Content-Type", "application/json")
	if key != "" {
		req.Header.Set("Idempotence-Key", key)
	}
	res, err := h.client.Do(req)
	if err != nil {
		return p, err
	}
	defer res.Body.Close()
	if res.StatusCode < 200 || res.StatusCode >= 300 {
		return p, fmt.Errorf("payment provider status %d", res.StatusCode)
	}
	err = json.NewDecoder(io.LimitReader(res.Body, 1<<20)).Decode(&p)
	return p, err
}
func (h *Handler) Create(c fiber.Ctx) error {
	if !enabled() {
		return failure(c, 503, "Оплата пока не настроена")
	}
	uid, ok := session.FromContext(c).Get("id").(int)
	if !ok {
		return failure(c, 401, "Требуется авторизация")
	}
	ctx, cancel := context.WithTimeout(c.Context(), 25*time.Second)
	defer cancel()
	var paid bool
	if err := h.db.QueryRowContext(ctx, "SELECT EXISTS(SELECT 1 FROM paid_for WHERE user_id=$1)", uid).Scan(&paid); err != nil {
		return failure(c, 503, "Ошибка проверки доступа")
	}
	if paid {
		return failure(c, 409, "Проход уже активен")
	}
	// A partial unique index ensures concurrent clicks reuse the same pending order.
	var o Order
	err := h.db.QueryRowContext(ctx, `INSERT INTO payment_orders(id,user_id,amount,status) VALUES($1,$2,$3,'pending') ON CONFLICT (user_id) WHERE status='pending' DO UPDATE SET user_id=EXCLUDED.user_id RETURNING id,user_id,amount,COALESCE(provider_id,''),status`, uuid.NewString(), uid, amount()).Scan(&o.ID, &o.UserID, &o.Amount, &o.ProviderID, &o.Status)
	if err != nil {
		return failure(c, 503, "Ошибка создания заказа")
	}
	var p Payment
	if o.ProviderID != "" {
		p, err = h.provider(ctx, http.MethodGet, "/"+url.PathEscape(o.ProviderID), "", nil)
	} else {
		body := map[string]any{"amount": map[string]string{"value": o.Amount, "currency": "RUB"}, "capture": true, "description": "Oldmine: бессрочный проход на сервер", "confirmation": map[string]string{"type": "redirect", "return_url": os.Getenv("SITE_URL") + "/?payment=return"}, "metadata": map[string]string{"order_id": o.ID, "user_id": strconv.Itoa(uid)}}
		// Enable receipt only after setting tax codes for the merchant's actual configuration.
		if os.Getenv("YOOKASSA_RECEIPT_ENABLED") == "true" {
			vat, e := strconv.Atoi(os.Getenv("YOOKASSA_VAT_CODE"))
			if e != nil || vat < 1 || vat > 12 {
				return failure(c, 503, "Не настроена фискализация")
			}
			email, _ := session.FromContext(c).Get("email").(string)
			body["receipt"] = map[string]any{"customer": map[string]string{"email": email}, "items": []any{map[string]any{"description": "Проход на сервер Oldmine", "quantity": "1.00", "amount": map[string]string{"value": o.Amount, "currency": "RUB"}, "vat_code": vat, "payment_mode": "full_payment", "payment_subject": "service"}}}
		}
		p, err = h.provider(ctx, http.MethodPost, "", o.ID, body)
	}
	if err != nil {
		return failure(c, 502, "Не удалось связаться с ЮKassa. Повторите попытку: заказ будет использован повторно.")
	}
	if !matches(p, o) {
		return failure(c, 502, "Данные платежа не совпадают с заказом")
	}
	if _, err = h.db.ExecContext(ctx, "UPDATE payment_orders SET provider_id=$1 WHERE id=$2 AND (provider_id IS NULL OR provider_id=$1)", p.ID, o.ID); err != nil {
		return failure(c, 503, "Не удалось сохранить платёж")
	}
	if p.Status == "succeeded" || p.Status == "canceled" {
		if err = h.apply(ctx, p); err != nil {
			return failure(c, 503, "Ошибка проверки платежа")
		}
		return failure(c, 409, "Статус платежа изменился. Обновите кабинет.")
	}
	u, e := url.Parse(p.Confirmation.URL)
	if e != nil || u.Scheme != "https" || u.Host == "" {
		return failure(c, 502, "Не получена ссылка на оплату")
	}
	return c.JSON(fiber.Map{"id": p.ID, "status": p.Status, "confirmation_url": p.Confirmation.URL})
}
func matches(p Payment, o Order) bool {
	return p.ID != "" && p.Metadata["order_id"] == o.ID && p.Metadata["user_id"] == strconv.Itoa(o.UserID) && p.Amount.Value == o.Amount && p.Amount.Currency == "RUB" && (!p.Test || os.Getenv("YOOKASSA_ALLOW_TEST") == "true")
}
func (h *Handler) apply(ctx context.Context, p Payment) error {
	tx, err := h.db.BeginTx(ctx, nil)
	if err != nil {
		return err
	}
	defer tx.Rollback()
	var o Order
	// Webhooks may beat the create response; metadata links the already persisted order.
	err = tx.QueryRowContext(ctx, `SELECT id,user_id,amount,COALESCE(provider_id,''),status FROM payment_orders WHERE id=$1 FOR UPDATE`, p.Metadata["order_id"]).Scan(&o.ID, &o.UserID, &o.Amount, &o.ProviderID, &o.Status)
	if err != nil {
		return err
	}
	if !matches(p, o) || (o.ProviderID != "" && o.ProviderID != p.ID) {
		return errors.New("payment mismatch")
	}
	if p.Status == "succeeded" {
		if !p.Paid {
			return errors.New("unpaid payment")
		}
		if _, err = tx.ExecContext(ctx, `INSERT INTO paid_for(user_id) VALUES($1) ON CONFLICT(user_id) DO NOTHING`, o.UserID); err != nil {
			return err
		}
	} else if p.Status != "canceled" {
		return nil
	}
	if _, err = tx.ExecContext(ctx, `UPDATE payment_orders SET status=$1,provider_id=$2,updated_at=NOW() WHERE id=$3`, p.Status, p.ID, o.ID); err != nil {
		return err
	}
	return tx.Commit()
}
func (h *Handler) Status(c fiber.Ctx) error {
	uid, ok := session.FromContext(c).Get("id").(int)
	if !ok {
		return failure(c, 401, "Требуется авторизация")
	}
	id := c.Params("id")
	if _, err := uuid.Parse(id); err != nil {
		return failure(c, 400, "Некорректный платёж")
	}
	ctx, cancel := context.WithTimeout(c.Context(), 25*time.Second)
	defer cancel()
	var order string
	if err := h.db.QueryRowContext(ctx, "SELECT id FROM payment_orders WHERE provider_id=$1 AND user_id=$2", id, uid).Scan(&order); err != nil {
		return failure(c, 404, "Платёж не найден")
	}
	p, err := h.provider(ctx, http.MethodGet, "/"+url.PathEscape(id), "", nil)
	if err != nil {
		return failure(c, 502, "Не удалось проверить платёж")
	}
	if p.ID != id || p.Metadata["order_id"] != order {
		return failure(c, 502, "Несовпадение платежа")
	}
	if err = h.apply(ctx, p); err != nil {
		return failure(c, 503, "Не удалось подтвердить платёж")
	}
	return c.JSON(fiber.Map{"id": p.ID, "status": p.Status, "confirmation_url": p.Confirmation.URL})
}
func (h *Handler) Webhook(c fiber.Ctx) error {
	var event struct {
		Event  string `json:"event"`
		Object struct {
			ID string `json:"id"`
		} `json:"object"`
	}
	if err := json.Unmarshal(c.Body(), &event); err != nil {
		return failure(c, 400, "Некорректное уведомление")
	}
	if event.Event != "payment.succeeded" && event.Event != "payment.canceled" {
		return c.SendStatus(200)
	}
	if _, err := uuid.Parse(event.Object.ID); err != nil {
		return failure(c, 400, "Некорректный платёж")
	}
	ctx, cancel := context.WithTimeout(c.Context(), 25*time.Second)
	defer cancel()
	// Never trust notification fields. Fetch the authoritative object using server credentials.
	p, err := h.provider(ctx, http.MethodGet, "/"+url.PathEscape(event.Object.ID), "", nil)
	if err != nil {
		return c.SendStatus(503)
	}
	if p.ID != event.Object.ID {
		return c.SendStatus(400)
	}
	if err = h.apply(ctx, p); err != nil {
		return c.SendStatus(503)
	}
	return c.SendStatus(200)
}
