package app

import (
	"context"
	"database/sql"
	"errors"
	"net/http"
	"regexp"
	"sync"
	"time"

	"github.com/DrusGalkin/libs"
)

const minecraftAddress = "127.0.0.1:8124"

var minecraftName = regexp.MustCompile(`^[A-Za-z0-9_]{3,16}$`)

func MinecraftRegistration(db *sql.DB) *http.Server {
	var mu sync.Mutex
	var nextAttempt time.Time
	mux := http.NewServeMux()
	withName := func(next http.HandlerFunc) http.HandlerFunc {
		return func(w http.ResponseWriter, r *http.Request) {
			if !minecraftName.MatchString(r.PathValue("name")) {
				w.WriteHeader(http.StatusBadRequest)
				return
			}
			next(w, r)
		}
	}

	mux.HandleFunc("GET /registered/{name}", withName(func(w http.ResponseWriter, r *http.Request) {
		ctx, cancel := context.WithTimeout(r.Context(), time.Second)
		defer cancel()
		var registered bool
		err := db.QueryRowContext(ctx, "SELECT EXISTS (SELECT 1 FROM users WHERE lower(name) = lower($1))",
			r.PathValue("name")).Scan(&registered)
		switch {
		case err != nil:
			w.WriteHeader(http.StatusServiceUnavailable)
		case !registered:
			w.WriteHeader(http.StatusNotFound)
		default:
			w.WriteHeader(http.StatusNoContent)
		}
	}))

	mux.HandleFunc("GET /staff/{name}", withName(func(w http.ResponseWriter, r *http.Request) {
		ctx, cancel := context.WithTimeout(r.Context(), time.Second)
		defer cancel()

		var role string
		err := db.QueryRowContext(ctx, `SELECT CASE
			WHEN EXISTS (SELECT 1 FROM admins a WHERE a.user_id = u.id) THEN 'admin'
			WHEN EXISTS (SELECT 1 FROM minecraft_moderators m WHERE m.user_id = u.id) THEN 'moderator'
			ELSE 'player'
		END FROM users u WHERE lower(u.name) = lower($1)`, r.PathValue("name")).Scan(&role)
		switch {
		case errors.Is(err, sql.ErrNoRows) || role == "player":
			w.WriteHeader(http.StatusForbidden)
		case err != nil:
			w.WriteHeader(http.StatusServiceUnavailable)
		default:
			w.Header().Set("X-Oldmine-Role", role)
			w.WriteHeader(http.StatusNoContent)
		}
	}))

	mux.HandleFunc("POST /login/{name}", withName(func(w http.ResponseWriter, r *http.Request) {
		r.Body = http.MaxBytesReader(w, r.Body, 1024)
		if err := r.ParseForm(); err != nil {
			w.WriteHeader(http.StatusBadRequest)
			return
		}
		password := r.PostForm.Get("password")
		if len(password) == 0 || len(password) > 72 {
			w.WriteHeader(http.StatusBadRequest)
			return
		}

		now := time.Now()
		mu.Lock()
		if now.Before(nextAttempt) {
			mu.Unlock()
			w.WriteHeader(http.StatusTooManyRequests)
			return
		}
		nextAttempt = now.Add(time.Second)
		mu.Unlock()

		ctx, cancel := context.WithTimeout(r.Context(), time.Second)
		defer cancel()
		var hash string
		err := db.QueryRowContext(ctx, "SELECT password FROM users WHERE lower(name) = lower($1)",
			r.PathValue("name")).Scan(&hash)
		switch {
		case err != nil && !errors.Is(err, sql.ErrNoRows):
			w.WriteHeader(http.StatusServiceUnavailable)
		case err != nil || !libs.CheckPass(hash, password):
			w.WriteHeader(http.StatusUnauthorized)
		default:
			w.WriteHeader(http.StatusNoContent)
		}
	}))

	return &http.Server{
		Addr: minecraftAddress,
		Handler: http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
			w.Header().Set("Cache-Control", "no-store")
			if r.Host != minecraftAddress || r.Header.Get("Origin") != "" || r.Header.Get("X-Oldmine-Minecraft") != "1" {
				w.WriteHeader(http.StatusForbidden)
				return
			}
			mux.ServeHTTP(w, r)
		}),
		ReadTimeout:  4 * time.Second,
		WriteTimeout: 4 * time.Second,
	}
}
