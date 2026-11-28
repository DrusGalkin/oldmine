package payment

import (
	"context"
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"

	"github.com/DATA-DOG/go-sqlmock"
	"github.com/gofiber/fiber/v3"
)

func sample() (Order, Payment) {
	o := Order{ID: "00000000-0000-4000-8000-000000000001", UserID: 7, Amount: "300.00"}
	p := Payment{ID: "00000000-0000-4000-8000-000000000002", Status: "succeeded", Paid: true, Metadata: map[string]string{"order_id": o.ID, "user_id": "7"}}
	p.Amount.Value = "300.00"
	p.Amount.Currency = "RUB"
	return o, p
}
func TestPaymentMustMatchOrder(t *testing.T) {
	t.Setenv("YOOKASSA_ALLOW_TEST", "false")
	for _, test := range []struct {
		name   string
		mutate func(*Payment)
	}{
		{"wrong amount", func(p *Payment) { p.Amount.Value = "1.00" }},
		{"wrong currency", func(p *Payment) { p.Amount.Currency = "USD" }},
		{"wrong owner", func(p *Payment) { p.Metadata["user_id"] = "8" }},
		{"wrong order", func(p *Payment) { p.Metadata["order_id"] = "other" }},
		{"test payment on live site", func(p *Payment) { p.Test = true }},
	} {
		t.Run(test.name, func(t *testing.T) {
			o, p := sample()
			if !matches(p, o) {
				t.Fatal("valid payment rejected")
			}
			test.mutate(&p)
			if matches(p, o) {
				t.Fatal("mismatched payment accepted")
			}
		})
	}
}
func TestGrantIsAtomicAndIdempotent(t *testing.T) {
	db, m, err := sqlmock.New()
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()
	h := New(db)
	o, p := sample()
	// The same verified notification can arrive repeatedly. The unique grant is never duplicated.
	for i := 0; i < 2; i++ {
		m.ExpectBegin()
		m.ExpectQuery("SELECT id,user_id,amount").WithArgs(o.ID).WillReturnRows(sqlmock.NewRows([]string{"id", "user_id", "amount", "provider_id", "status"}).AddRow(o.ID, 7, "300.00", p.ID, "pending"))
		m.ExpectExec("INSERT INTO paid_for.*ON CONFLICT").WithArgs(7).WillReturnResult(sqlmock.NewResult(1, 1))
		m.ExpectExec("UPDATE payment_orders").WithArgs("succeeded", p.ID, o.ID).WillReturnResult(sqlmock.NewResult(1, 1))
		m.ExpectCommit()
		if err = h.apply(context.Background(), p); err != nil {
			t.Fatal(err)
		}
	}
	if err = m.ExpectationsWereMet(); err != nil {
		t.Fatal(err)
	}
}
func TestUnpaidSuccessCannotGrantAccess(t *testing.T) {
	db, m, _ := sqlmock.New()
	defer db.Close()
	h := New(db)
	o, p := sample()
	p.Paid = false
	m.ExpectBegin()
	m.ExpectQuery("SELECT id,user_id,amount").WithArgs(o.ID).WillReturnRows(sqlmock.NewRows([]string{"id", "user_id", "amount", "provider_id", "status"}).AddRow(o.ID, 7, "300.00", p.ID, "pending"))
	m.ExpectRollback()
	if err := h.apply(context.Background(), p); err == nil {
		t.Fatal("unpaid payment accepted")
	}
	if err := m.ExpectationsWereMet(); err != nil {
		t.Fatal(err)
	}
}
func TestProviderCredentialsAndIdempotency(t *testing.T) {
	t.Setenv("YOOKASSA_SHOP_ID", "shop")
	t.Setenv("YOOKASSA_SECRET_KEY", "test-secret")
	server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		u, p, ok := r.BasicAuth()
		if !ok || u != "shop" || p != "test-secret" {
			t.Error("missing server credentials")
		}
		if r.Header.Get("Idempotence-Key") != "stable-order" {
			t.Error("missing idempotency key")
		}
		_, payment := sample()
		_ = json.NewEncoder(w).Encode(payment)
	}))
	defer server.Close()
	h := New(nil)
	h.endpoint = server.URL
	if _, err := h.provider(context.Background(), http.MethodPost, "", "stable-order", map[string]string{"test": "value"}); err != nil {
		t.Fatal(err)
	}
}
func TestUnknownNotificationCannotGrant(t *testing.T) {
	// Provider lookup fails. A forged success notification must return retry/failure, never write a grant.
	server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { w.WriteHeader(404) }))
	defer server.Close()
	h := New(nil)
	h.endpoint = server.URL
	app := fiber.New()
	app.Post("/webhook", h.Webhook)
	req := httptest.NewRequest(http.MethodPost, "/webhook", strings.NewReader(`{"event":"payment.succeeded","object":{"id":"00000000-0000-4000-8000-000000000002"}}`))
	res, err := app.Test(req)
	if err != nil {
		t.Fatal(err)
	}
	defer res.Body.Close()
	if res.StatusCode != 503 {
		t.Fatal("forged notification accepted")
	}
}
