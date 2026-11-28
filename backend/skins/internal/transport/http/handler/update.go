package handler

import "github.com/gofiber/fiber/v3"

// Update uses the same validated PNG pipeline as the first upload.
func (h *SkinHandler) Update(ctx fiber.Ctx) error { return h.Save(ctx) }
