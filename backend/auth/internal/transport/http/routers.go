package http

import (
	"auth/internal/config"
	"auth/internal/launchercatalog"
	"auth/internal/payment"
	"auth/internal/transport/http/handler"
	"auth/internal/transport/http/middleware"
	"github.com/gofiber/fiber/v3"
	"github.com/gofiber/fiber/v3/extractors"
	"github.com/gofiber/fiber/v3/middleware/cors"
	"github.com/gofiber/fiber/v3/middleware/limiter"
	"github.com/gofiber/fiber/v3/middleware/logger"
	"github.com/gofiber/fiber/v3/middleware/session"
	"github.com/gofiber/swagger/v2"
	"github.com/google/uuid"
	"os"
	"time"
)

const COOKIE_NAME_SESSION = "session_id"

func SetupRouters(app *fiber.App, hd handler.Handler, rdb fiber.Storage, cfg *config.Config, pay *payment.Handler, catalog *launchercatalog.Catalog) *fiber.App {
	sessCfg := session.Config{
		Storage:         rdb,
		Extractor:       extractors.FromCookie(COOKIE_NAME_SESSION),
		IdleTimeout:     cfg.ServerConfig.SessTTl,
		AbsoluteTimeout: cfg.ServerConfig.AbsoluteSessTTl,
		CookieSecure:    os.Getenv("COOKIE_SECURE") == "true",
		CookieSameSite:  "Lax",
		CookiePath:      "/",
		CookieHTTPOnly:  true,
		KeyGenerator: func() string {
			return uuid.NewString()
		},
	}

	app.Use(
		logger.New(),
		cors.New(cors.Config{
			AllowOrigins:     []string{"http://localhost:5173", "http://localhost:3000"},
			AllowMethods:     []string{"GET", "POST", "PUT", "DELETE", "OPTIONS"},
			AllowHeaders:     []string{"Origin", "Content-Type", "Accept", "Authorization"},
			AllowCredentials: true,
			ExposeHeaders:    []string{"Set-Cookie"},
			MaxAge:           86400,
		}),
		//encryptcookie.New(
		//	encryptcookie.Config{
		//		Key: base64.StdEncoding.
		//			EncodeToString(
		//				[]byte(os.Getenv("COOKIE_SECRET")),
		//			),
		//	},
		//),
	)

	app.Get("/launcher/servers", catalog.Public)
	app.Use(session.New(sessCfg))
	app.Get("/swagger/*", swagger.HandlerDefault)
	loginLimit := limiter.New(limiter.Config{Max: 10, Expiration: time.Minute,
		LimitReached: func(c fiber.Ctx) error {
			return c.Status(429).JSON(fiber.Map{"error": "Слишком много попыток. Подождите минуту."})
		},
	})
	app.Post("/login", loginLimit, hd.Login)
	app.Post("/register", loginLimit, hd.Register)
	app.Get("/logout", hd.Logout)
	app.Get("/payment/config", pay.Config)
	app.Post("/payment/webhook", pay.Webhook)
	app.Get("/launcher/admin/servers", middleware.AuthMiddleware(), catalog.Admin, catalog.All)
	app.Post("/launcher/admin/servers", middleware.AuthMiddleware(), catalog.Admin, catalog.Create)
	app.Put("/launcher/admin/servers/:id", middleware.AuthMiddleware(), catalog.Admin, catalog.Update)
	app.Delete("/launcher/admin/servers/:id", middleware.AuthMiddleware(), catalog.Admin, catalog.Delete)

	auth := app.Use(middleware.AuthMiddleware())
	{
		auth.Get("/profile", hd.Profile)
		auth.Post("/payment", pay.Create)
		auth.Get("/payment/:id", pay.Status)
	}

	return app
}
