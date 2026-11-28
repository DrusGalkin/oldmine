package handler

import (
	"auth/internal/dto"
	"github.com/gofiber/fiber/v3"
	"github.com/gofiber/fiber/v3/middleware/session"
	"time"
)

// Profile godoc
// @Summary      Профиль текущей сессии
// @Description  Для того чтобы получить данные пользователя, требуется авторизация
// @Tags 		 Auth
// @Accept       json
// @Produce      json
// @Security	 CookieAuth
// @Success      200  {object}	dto.User
// @Success		 401  {object}  object
// @Router       /api/auth/profile [get]
func (h *AuthHandler) Profile(c fiber.Ctx) error {
	sess := session.FromContext(c)
	paid, err := h.repo.PaymentVerification(c.Context(), int64(sess.Get("id").(int)))
	if err != nil {
		return c.Status(503).JSON(fiber.Map{"error": "Не удалось проверить доступ"})
	}
	sess.Set("pay", paid)
	return c.JSON(dto.User{
		ID:        sess.Get("id").(int),
		Name:      sess.Get("name").(string),
		Email:     sess.Get("email").(string),
		Payment:   paid,
		Admin:     sess.Get("admin").(bool),
		CreatedAt: sess.Get("created_at").(time.Time),
	})
}
