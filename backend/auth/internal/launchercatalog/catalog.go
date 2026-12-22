package launchercatalog

import (
	"context"
	"database/sql"
	"errors"
	"net"
	"regexp"
	"strconv"
	"strings"
	"unicode/utf8"

	"github.com/gofiber/fiber/v3"
	"github.com/gofiber/fiber/v3/middleware/session"
)

type adminLookup interface {
	IsAdmin(context.Context, int64) (bool, error)
}

type Catalog struct {
	db     *sql.DB
	admins adminLookup
}

type server struct {
	ID          int    `json:"id"`
	Name        string `json:"name"`
	Description string `json:"description"`
	Address     string `json:"address"`
	Repository  string `json:"repository"`
	Branch      string `json:"branch"`
	Version     string `json:"version"`
	JavaMajor   int    `json:"javaMajor"`
	Enabled     bool   `json:"enabled"`
}

const columns = "id, name, description, address, repository, branch, version, java_major, enabled"

var (
	githubURL    = regexp.MustCompile(`^https://github\.com/([a-zA-Z0-9][a-zA-Z0-9-]{0,38})/([a-zA-Z0-9_.-]+)(?:/tree/([a-zA-Z0-9._-]+))?/?$`)
	branchName   = regexp.MustCompile(`^[a-zA-Z0-9][a-zA-Z0-9._-]{0,63}$`)
	reservedName = regexp.MustCompile(`(?i)^(con|prn|aux|nul|com[0-9]|lpt[0-9])(\.|$)`)
	hostName     = regexp.MustCompile(`^[a-zA-Z0-9](?:[a-zA-Z0-9.-]*[a-zA-Z0-9])?$`)
)

func New(db *sql.DB, admins adminLookup) *Catalog {
	return &Catalog{db: db, admins: admins}
}

func (h *Catalog) Admin(c fiber.Ctx) error {
	id, ok := session.FromContext(c).Get("id").(int)
	if !ok {
		return fail(c, 401, "Требуется авторизация.")
	}
	admin, err := h.admins.IsAdmin(c.Context(), int64(id))
	if err != nil {
		return fail(c, 500, "Не удалось проверить права администратора.")
	}
	if !admin {
		return fail(c, 403, "Требуются права администратора.")
	}
	return c.Next()
}

func (h *Catalog) Public(c fiber.Ctx) error {
	return h.list(c, " WHERE enabled")
}

func (h *Catalog) All(c fiber.Ctx) error {
	return h.list(c, "")
}

func (h *Catalog) list(c fiber.Ctx, filter string) error {
	rows, err := h.db.QueryContext(c.Context(), "SELECT "+columns+" FROM launcher_servers"+filter+" ORDER BY id")
	if err != nil {
		return fail(c, 500, "Не удалось загрузить серверы.")
	}
	defer rows.Close()
	servers := make([]server, 0)
	for rows.Next() {
		var entry server
		if err := entry.scan(rows); err != nil {
			return fail(c, 500, "Не удалось загрузить серверы.")
		}
		servers = append(servers, entry)
	}
	if rows.Err() != nil {
		return fail(c, 500, "Не удалось загрузить серверы.")
	}
	c.Set("Cache-Control", "no-store")
	return c.JSON(servers)
}

func (h *Catalog) Create(c fiber.Ctx) error {
	entry, err := readServer(c)
	if err != nil {
		return fail(c, 400, err.Error())
	}
	row := h.db.QueryRowContext(c.Context(), `INSERT INTO launcher_servers
		(name, description, address, repository, branch, version, java_major, enabled)
		VALUES ($1,$2,$3,$4,$5,$6,$7,$8) RETURNING `+columns, entry.values()...)
	if err := entry.scan(row); err != nil {
		return fail(c, 500, "Не удалось создать сервер.")
	}
	return c.Status(201).JSON(entry)
}

func (h *Catalog) Update(c fiber.Ctx) error {
	id, err := strconv.Atoi(c.Params("id"))
	if err != nil || id < 1 {
		return fail(c, 400, "Некорректный номер сервера.")
	}
	entry, err := readServer(c)
	if err != nil {
		return fail(c, 400, err.Error())
	}
	row := h.db.QueryRowContext(c.Context(), `UPDATE launcher_servers SET
		name=$1, description=$2, address=$3, repository=$4, branch=$5, version=$6, java_major=$7, enabled=$8
		WHERE id=$9 RETURNING `+columns, append(entry.values(), id)...)
	if err := entry.scan(row); errors.Is(err, sql.ErrNoRows) {
		return fail(c, 404, "Сервер не найден.")
	} else if err != nil {
		return fail(c, 500, "Не удалось сохранить сервер.")
	}
	return c.JSON(entry)
}

func (h *Catalog) Delete(c fiber.Ctx) error {
	id, err := strconv.Atoi(c.Params("id"))
	if err != nil || id < 1 {
		return fail(c, 400, "Некорректный номер сервера.")
	}
	res, err := h.db.ExecContext(c.Context(), "DELETE FROM launcher_servers WHERE id=$1", id)
	if err != nil {
		return fail(c, 500, "Не удалось удалить сервер.")
	}
	count, err := res.RowsAffected()
	if err != nil {
		return fail(c, 500, "Не удалось подтвердить удаление.")
	}
	if count == 0 {
		return fail(c, 404, "Сервер не найден.")
	}
	return c.SendStatus(204)
}

func readServer(c fiber.Ctx) (server, error) {
	entry := server{Enabled: true}
	if !c.Is("json") || c.Bind().JSON(&entry) != nil {
		return entry, errors.New("Ожидаются данные сервера в формате JSON.")
	}
	entry.Name = strings.TrimSpace(entry.Name)
	entry.Description = strings.TrimSpace(entry.Description)
	entry.Address = strings.TrimSpace(entry.Address)
	entry.Version = strings.TrimSpace(entry.Version)
	entry.Branch = strings.TrimSpace(entry.Branch)
	if entry.Name == "" || utf8.RuneCountInString(entry.Name) > 80 || utf8.RuneCountInString(entry.Description) > 300 ||
		entry.Version == "" || utf8.RuneCountInString(entry.Version) > 40 || entry.JavaMajor < 8 || entry.JavaMajor > 99 {
		return entry, errors.New("Проверьте название, описание, версию Minecraft и версию Java.")
	}
	if !validAddress(entry.Address) {
		return entry, errors.New("Укажите адрес Minecraft в формате host или host:порт.")
	}
	repository := githubURL.FindStringSubmatch(strings.TrimSpace(entry.Repository))
	if repository == nil {
		return entry, errors.New("Укажите HTTPS-ссылку на репозиторий GitHub или его ветку.")
	}
	repoName := strings.TrimSuffix(repository[2], ".git")
	if len(repoName) > 100 || strings.Trim(repoName, ".") == "" {
		return entry, errors.New("Некорректное имя репозитория GitHub.")
	}
	entry.Repository = "https://github.com/" + repository[1] + "/" + repoName
	if entry.Branch == "" {
		entry.Branch = repository[3]
	}
	if (repository[3] != "" && repository[3] != entry.Branch) || !branchName.MatchString(entry.Branch) ||
		strings.Contains(entry.Branch, "..") || strings.HasSuffix(entry.Branch, ".") ||
		strings.HasSuffix(strings.ToLower(entry.Branch), ".lock") || reservedName.MatchString(entry.Branch) {
		return entry, errors.New("Укажите имя ветки без пробелов и слешей. Если ветка есть в ссылке, имена должны совпадать.")
	}
	return entry, nil
}

func validAddress(address string) bool {
	if address == "" {
		return true
	}
	host := address
	if strings.Contains(address, ":") {
		var port string
		var err error
		host, port, err = net.SplitHostPort(address)
		number, parseErr := strconv.Atoi(port)
		if err != nil || parseErr != nil || number < 1 || number > 65535 {
			return false
		}
	}
	return len(address) <= 260 && len(host) <= 253 && (net.ParseIP(host) != nil || hostName.MatchString(host))
}

func (s server) values() []any {
	return []any{s.Name, s.Description, s.Address, s.Repository, s.Branch, s.Version, s.JavaMajor, s.Enabled}
}

func (s *server) scan(row interface{ Scan(...any) error }) error {
	return row.Scan(&s.ID, &s.Name, &s.Description, &s.Address, &s.Repository, &s.Branch, &s.Version, &s.JavaMajor, &s.Enabled)
}

func fail(c fiber.Ctx, status int, message string) error {
	return c.Status(status).JSON(fiber.Map{"error": message})
}
