package storage

import (
	"log"
	"migrator/internal/domain/models"
	"strings"
)

type SQL = string

var AllMigrations = []*models.Migration{
	setMigration(
		"users",
		`create table users (
				id serial primary key,
				name text,
				email text,
				password text,
				created_at date 
				);`,
		`drop table users;`,
	),

	setMigration(
		"admins",
		`create table admins (
				id serial primary key,
				user_id integer,
				foreign key (user_id) references users(id) 
				);`,
		`drop table admins;`,
	),

	setMigration(
		"paid_for",
		`create table paid_for (
				id serial primary key,
				user_id integer,
				foreign key (user_id) references users(id) 
				);`,
		`drop table paid_for;`,
	),

	setMigration(
		"skins",
		`create table skins (
				id serial primary key, 
				user_id integer, 
				path text,
				foreign key (user_id) references users(id)
				);`,
		`drop table skins;`,
	),

	setMigration(
		"cloaks",
		`create table cloaks (
				id serial primary key, 
				user_id integer, 
				path text,
				foreign key (user_id) references users(id)
				);`,
		`drop table cloaks;`,
	),
	setMigration("website_payments",
		`CREATE UNIQUE INDEX IF NOT EXISTS users_name_unique ON users (lower(name));
		CREATE UNIQUE INDEX IF NOT EXISTS users_email_unique ON users (lower(email));
		CREATE UNIQUE INDEX IF NOT EXISTS paid_for_user_unique ON paid_for (user_id);
		CREATE TABLE IF NOT EXISTS payment_orders (
		 id UUID PRIMARY KEY, user_id INTEGER NOT NULL REFERENCES users(id),
		 amount NUMERIC(8,2) NOT NULL CHECK(amount>0), provider_id TEXT UNIQUE,
		 status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending','succeeded','canceled')),
		 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(), updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
		);
		CREATE UNIQUE INDEX IF NOT EXISTS payment_pending_user ON payment_orders(user_id) WHERE status='pending';`,
		`DROP TABLE payment_orders; DROP INDEX paid_for_user_unique; DROP INDEX users_email_unique; DROP INDEX users_name_unique;`,
	),
	setMigration("launcher_servers",
		`DO $$
		BEGIN
			IF to_regclass('launcher_servers') IS NULL THEN
				CREATE TABLE launcher_servers (
					id SERIAL PRIMARY KEY,
					name VARCHAR(80) NOT NULL,
					description VARCHAR(300) NOT NULL DEFAULT '',
					address VARCHAR(260) NOT NULL DEFAULT '',
					repository VARCHAR(200) NOT NULL,
					branch VARCHAR(64) NOT NULL,
					version VARCHAR(40) NOT NULL,
					java_major INTEGER NOT NULL CHECK (java_major BETWEEN 8 AND 99),
					enabled BOOLEAN NOT NULL DEFAULT TRUE
				);
				INSERT INTO launcher_servers (name, repository, branch, version, java_major)
				VALUES ('Vanilla 1.4.7', 'https://github.com/DrusGalkin/oldmine', 'vanila-1.4.7', '1.4.7', 8);
			END IF;
		END $$;`,
		`DROP TABLE launcher_servers;`,
	),
	// Up runs every migration again. Remember seeds so admin deletions stay deleted.
	setMigration("launcher_client_seeds",
		`CREATE TABLE IF NOT EXISTS launcher_client_seeds (branch TEXT PRIMARY KEY);
		WITH seed AS (
			INSERT INTO launcher_client_seeds (branch) VALUES ('beta-1.8.1-scp')
			ON CONFLICT DO NOTHING RETURNING branch
		)
		INSERT INTO launcher_servers (name, description, repository, branch, version, java_major)
		SELECT 'SCP Beta 1.8.1', 'Linux · SCPCraft с русским переводом',
			'https://github.com/DrusGalkin/oldmine', seed.branch, 'Beta 1.8.1', 8
		FROM seed WHERE NOT EXISTS (
			SELECT 1 FROM launcher_servers s WHERE s.branch = seed.branch
			AND lower(s.repository) = 'https://github.com/drusgalkin/oldmine'
		);
		WITH seed AS (
			INSERT INTO launcher_client_seeds (branch) VALUES ('alpha-1.1.0')
			ON CONFLICT DO NOTHING RETURNING branch
		)
		INSERT INTO launcher_servers (name, description, repository, branch, version, java_major)
		SELECT 'Alpha 1.1.0', 'Одиночная игра на русском · Windows и Linux · JDK 8 x64',
			'https://github.com/DrusGalkin/oldmine', seed.branch, 'Alpha 1.1.0', 8
		FROM seed WHERE NOT EXISTS (
			SELECT 1 FROM launcher_servers s WHERE s.branch = seed.branch
			AND lower(s.repository) = 'https://github.com/drusgalkin/oldmine'
		);
		UPDATE launcher_servers AS s SET description = defaults.summary
		FROM (VALUES
			('vanila-1.4.7', '', 'Классическое выживание в Minecraft 1.4.7. Строй базы и исследуй мир в одиночку или с друзьями.', 'OptiFine, TooManyItems'),
			('beta-1.8.1-scp', 'Linux · SCPCraft с русским переводом', 'Сборка для Linux с русским переводом. Изучай объекты SCP и строй автоматические фабрики с IndustrialCraft 2.', 'SCPCraft Beta, SCPNet, FlanBeta, IndustrialCraft 2, TooManyItems, Rei’s Minimap'),
			('alpha-1.1.0', 'Одиночная игра на русском · Windows и Linux · JDK 8 x64', 'Одиночная игра на русском для Windows и Linux. Освой ранний Minecraft в учебном мире и найди руду Realmite.', 'Realmite, Шашлык, DivineRPG (опционально)')
		) AS defaults(branch, previous, previous_summary, summary)
		WHERE lower(s.repository) = 'https://github.com/drusgalkin/oldmine'
			AND s.branch = defaults.branch AND s.description IN (defaults.previous, defaults.previous_summary);`,
		`DROP TABLE launcher_client_seeds;`,
	),
	setMigration("minecraft_moderators",
		`CREATE TABLE IF NOT EXISTS minecraft_moderators (
			user_id INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE
		);`,
		`DROP TABLE minecraft_moderators;`,
	),
	setMigration("community_media",
		`CREATE TABLE IF NOT EXISTS community_media (
			id SERIAL PRIMARY KEY,
			slot TEXT UNIQUE,
			author INTEGER REFERENCES users(id) ON DELETE CASCADE,
			picture BYTEA NOT NULL,
			preview BYTEA,
			CHECK ((slot IS NULL) = (author IS NOT NULL))
		);`,
		`DROP TABLE community_media;`,
	),
}

func setMigration(version string, codes ...SQL) *models.Migration {
	var correctedCodes []SQL

	if len(codes) >= 2 {
		if !strings.Contains(strings.ToLower(codes[1]), "drop") {
			for i, c := range codes {
				if strings.Contains(strings.ToLower(c), "drop") {
					tmp := codes[0:i]
					tmp2 := codes[i : len(codes)+1]
					for j := 0; j < (len(tmp)+len(tmp2))-2; j++ {
						if i < len(tmp)-1 {
							correctedCodes = append(correctedCodes, tmp[j])
						} else {
							correctedCodes = append(correctedCodes, tmp2[j])
						}
					}
				}
			}
		}
	} else {
		log.Println("Файл", version, "не содержит кода")
		return nil
	}

	return &models.Migration{
		Version: version,
		UpSQL:   codes[0],
		DownSQL: codes[1],
	}
}
