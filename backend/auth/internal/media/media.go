package media

import (
	"bytes"
	"database/sql"
	"errors"
	"image"
	"image/jpeg"
	_ "image/png"
	"strconv"

	"github.com/gofiber/fiber/v3"
	"github.com/gofiber/fiber/v3/middleware/session"
)

type Handler struct {
	db      *sql.DB
	workers chan struct{}
}

func New(db *sql.DB) *Handler { return &Handler{db, make(chan struct{}, 2)} }
func fail(c fiber.Ctx, code int, message string) error {
	return c.Status(code).JSON(fiber.Map{"error": message})
}
func dbError(c fiber.Ctx) error {
	return fail(c, 500, "Ошибка хранилища изображений")
}
func validSlot(slot string) bool {
	switch slot {
	case "site-bg", "site-cover", "site-banner", "launcher-bg", "launcher-cover":
		return true
	}
	return false
}
func (h *Handler) Art(c fiber.Ctx) error {
	rows, err := h.db.QueryContext(c.Context(), "SELECT slot,id FROM community_media WHERE slot IS NOT NULL")
	if err != nil {
		return dbError(c)
	}
	defer rows.Close()
	result := map[string]int{}
	for rows.Next() {
		var slot string
		var id int
		if rows.Scan(&slot, &id) != nil {
			return dbError(c)
		}
		result[slot] = id
	}
	if rows.Err() != nil {
		return dbError(c)
	}
	c.Set("Cache-Control", "no-store")
	return c.JSON(result)
}

type shot struct {
	ID     int    `json:"id"`
	Author int    `json:"author"`
	Name   string `json:"name"`
}

func (h *Handler) List(c fiber.Ctx) error {
	before, err := strconv.Atoi(c.Params("before", "0"))
	if err != nil || before < 0 {
		return fail(c, 400, "Неверная страница")
	}
	rows, err := h.db.QueryContext(c.Context(), `SELECT m.id,u.id,u.name FROM community_media m JOIN users u ON u.id=m.author
 WHERE m.slot IS NULL AND ($1::bigint=0 OR m.id<$1) ORDER BY m.id DESC LIMIT 13`, before)
	if err != nil {
		return dbError(c)
	}
	defer rows.Close()
	items := []shot{}
	for rows.Next() {
		var s shot
		if rows.Scan(&s.ID, &s.Author, &s.Name) != nil {
			return dbError(c)
		}
		items = append(items, s)
	}
	if rows.Err() != nil {
		return dbError(c)
	}
	c.Set("Cache-Control", "no-store")
	return c.JSON(fiber.Map{"items": items[:min(len(items), 12)], "more": len(items) > 12})
}
func (h *Handler) File(c fiber.Ctx) error  { return h.serve(c, false) }
func (h *Handler) Thumb(c fiber.Ctx) error { return h.serve(c, true) }
func (h *Handler) serve(c fiber.Ctx, thumb bool) error {
	id, err := strconv.Atoi(c.Params("id"))
	if err != nil || id < 1 {
		return fail(c, 400, "Неверный номер")
	}
	query := "SELECT picture FROM community_media WHERE id=$1"
	if thumb {
		query = "SELECT preview FROM community_media WHERE id=$1 AND slot IS NULL"
	}
	var pic []byte
	err = h.db.QueryRowContext(c.Context(), query, id).Scan(&pic)
	if errors.Is(err, sql.ErrNoRows) {
		return fail(c, 404, "Фото не найдено")
	}
	if err != nil {
		return dbError(c)
	}
	c.Set("Content-Type", "image/jpeg")
	c.Set("X-Content-Type-Options", "nosniff")
	c.Set("Cache-Control", "private, max-age=60")
	return c.Send(pic)
}

// Re-encode decoded pixels only. Never serve client filenames, metadata or raw uploads.
func encode(src image.Image, maxSide int) ([]byte, error) {
	b := src.Bounds()
	w, h := b.Dx(), b.Dy()
	if size := max(w, h); size > maxSide {
		tw, th := max(1, w*maxSide/size), max(1, h*maxSide/size)
		dst := image.NewRGBA(image.Rect(0, 0, tw, th))
		for y := 0; y < th; y++ {
			for x := 0; x < tw; x++ {
				dst.Set(x, y, src.At(x*w/tw, y*h/th))
			}
		}
		src = dst
	}
	var buf bytes.Buffer
	err := jpeg.Encode(&buf, src, &jpeg.Options{Quality: 91})
	return buf.Bytes(), err
}
func (h *Handler) Publish(c fiber.Ctx) error { return h.upload(c, "") }
func (h *Handler) Replace(c fiber.Ctx) error {
	slot := c.Params("slot")
	if !validSlot(slot) {
		return fail(c, 400, "Неизвестный раздел")
	}
	return h.upload(c, slot)
}
func (h *Handler) upload(c fiber.Ctx, slot string) error {
	data := c.Body()
	if len(data) > 3<<20 {
		return fail(c, 413, "Максимум 3 МБ")
	}
	cfg, format, err := image.DecodeConfig(bytes.NewReader(data))
	if err != nil || (format != "png" && format != "jpeg") || c.Get("Content-Type") != "image/"+format {
		return fail(c, 400, "Нужен файл PNG или JPEG")
	}
	if cfg.Width > 6000 || cfg.Height > 6000 || cfg.Width*cfg.Height > 12582912 {
		return fail(c, 400, "Максимум 12 Мп и 6000 пикселей по стороне")
	}
	select {
	case h.workers <- struct{}{}:
		defer func() { <-h.workers }()
	default:
		return fail(c, 429, "Сервер занят, повторите позже")
	}
	src, _, err := image.Decode(bytes.NewReader(data))
	if err != nil {
		return fail(c, 400, "Файл повреждён")
	}
	pic, err := encode(src, 2560)
	if err != nil {
		return fail(c, 400, "Не удалось обработать фото")
	}
	var id int
	if slot == "" {
		thumb, err := encode(src, 480)
		if err != nil {
			return fail(c, 400, "Не удалось создать миниатюру")
		}
		err = h.db.QueryRowContext(c.Context(), `INSERT INTO community_media(author,picture,preview) VALUES($1,$2,$3) RETURNING id`, session.FromContext(c).Get("id"), pic, thumb).Scan(&id)
		if err != nil {
			return dbError(c)
		}
	} else {
		err = h.db.QueryRowContext(c.Context(), `INSERT INTO community_media(slot,picture) VALUES($1,$2)
 ON CONFLICT(slot) DO UPDATE SET picture=EXCLUDED.picture,id=EXCLUDED.id RETURNING id`, slot, pic).Scan(&id)
		if err != nil {
			return dbError(c)
		}
	}
	return c.Status(201).JSON(fiber.Map{"id": id})
}
func (h *Handler) Reset(c fiber.Ctx) error {
	if !validSlot(c.Params("slot")) {
		return fail(c, 400, "Неизвестный раздел")
	}
	_, err := h.db.ExecContext(c.Context(), "DELETE FROM community_media WHERE slot=$1", c.Params("slot"))
	if err != nil {
		return dbError(c)
	}
	return c.SendStatus(204)
}
func (h *Handler) RemoveOwn(c fiber.Ctx) error { return h.remove(c, false) }
func (h *Handler) Remove(c fiber.Ctx) error    { return h.remove(c, true) }
func (h *Handler) remove(c fiber.Ctx, admin bool) error {
	id, err := strconv.Atoi(c.Params("id"))
	if err != nil || id < 1 {
		return fail(c, 400, "Неверный номер")
	}
	res, err := h.db.ExecContext(c.Context(), "DELETE FROM community_media WHERE slot IS NULL AND id=$1 AND (author=$2 OR $3)", id, session.FromContext(c).Get("id"), admin)
	if err != nil {
		return dbError(c)
	}
	if n, _ := res.RowsAffected(); n == 0 {
		return fail(c, 404, "Скриншот не найден или нет прав")
	}
	return c.SendStatus(204)
}
