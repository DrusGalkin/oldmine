package app

import (
	"net/http"
	"net/http/httptest"
	"net/url"
	"regexp"
	"strings"
	"testing"

	"github.com/DATA-DOG/go-sqlmock"
	"github.com/DrusGalkin/libs"
)

func TestMinecraftPassword(t *testing.T) {
	db, mock, err := sqlmock.New()
	if err != nil {
		t.Fatal(err)
	}
	defer db.Close()

	hash := libs.HashPass("correct password")
	query := regexp.QuoteMeta("SELECT password FROM users WHERE lower(name) = lower($1)")
	for _, test := range []struct {
		password string
		want     int
	}{
		{"correct password", http.StatusNoContent},
		{"wrong password", http.StatusUnauthorized},
	} {
		mock.ExpectQuery(query).WithArgs("TestPlayer").
			WillReturnRows(sqlmock.NewRows([]string{"password"}).AddRow(hash))
		form := url.Values{"password": {test.password}}
		req := httptest.NewRequest(http.MethodPost, "http://"+minecraftAddress+"/login/TestPlayer", strings.NewReader(form.Encode()))
		req.Header.Set("Content-Type", "application/x-www-form-urlencoded")
		req.Header.Set("X-Oldmine-Minecraft", "1")
		res := httptest.NewRecorder()
		MinecraftRegistration(db).Handler.ServeHTTP(res, req)
		if res.Code != test.want {
			t.Fatalf("got %d, want %d", res.Code, test.want)
		}
	}
	if err := mock.ExpectationsWereMet(); err != nil {
		t.Fatal(err)
	}
}
