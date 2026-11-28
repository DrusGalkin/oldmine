package handler

import (
	"auth/internal/dto"
	"auth/internal/models"
	"errors"
	"github.com/gofiber/fiber/v3"
	"github.com/lib/pq"
	"net/mail"
	"regexp"
	"strings"
)

// Register godoc
// @Summary      Регистрация
// @Description  Введите данные для регистрации
// @Tags 		 Auth
// @Accept       json
// @Produce      json
// @Param credential body dto.RegisterRequest true "Register credentials"
// @Success      201  {object}  object
// @Success		 400  {object}  dto.ErrorResponse
// @Success		 500  {object}  dto.ErrorResponse
// @Router       /api/auth/register [post]
func (h *AuthHandler) Register(c fiber.Ctx) error {
	var req dto.RegisterRequest
	if err := c.Bind().Body(&req); err != nil {
		return c.Status(fiber.StatusBadRequest).JSON(fiber.Map{
			"error": "Невалидные данные: " + err.Error(),
		})
	}

	req.Email = strings.ToLower(strings.TrimSpace(req.Email))
	if !regexp.MustCompile(`^[A-Za-z0-9_]{3,16}$`).MatchString(req.Name) || len(req.Password) < 8 || len(req.Password) > 32 {
		return c.Status(400).JSON(fiber.Map{"error": "Ник: 3–16 латинских букв, цифр или _. Пароль: 8–32 символа."})
	}
	if _, err := mail.ParseAddress(req.Email); err != nil {
		return c.Status(400).JSON(fiber.Map{"error": "Некорректный email"})
	}
	if err := h.repo.Create(models.User{
		Name:     req.Name,
		Email:    req.Email,
		Password: req.Password,
	}); err != nil {
		var pgErr *pq.Error
		if errors.As(err, &pgErr) && pgErr.Code == "23505" {
			return c.Status(409).JSON(fiber.Map{"error": "Этот ник или email уже занят"})
		}
		return c.Status(500).JSON(fiber.Map{"error": "Не удалось создать аккаунт"})
	}

	return c.Status(fiber.StatusCreated).JSON(fiber.Map{})
}
