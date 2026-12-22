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
	id := sess.Get("id").(int)
	paid, err := h.repo.PaymentVerification(c.Context(), int64(id))
	if err != nil {
		return c.Status(503).JSON(fiber.Map{"error": "Не удалось проверить доступ"})
	}
	admin, err := h.repo.IsAdmin(c.Context(), int64(id))
	if err != nil {
		return c.Status(503).JSON(fiber.Map{"error": "Не удалось проверить права аккаунта"})
	}
	sess.Set("pay", paid)
	sess.Set("admin", admin)
	return c.JSON(dto.User{
		ID:        id,
		Name:      sess.Get("name").(string),
		Email:     sess.Get("email").(string),
		Payment:   paid,
		Admin:     admin,
		CreatedAt: sess.Get("created_at").(time.Time),
	})
}
