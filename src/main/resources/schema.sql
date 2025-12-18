-- =========================
-- schema.sql
-- =========================

-- =========================
-- Таблица режиссёров
-- =========================
CREATE TABLE IF NOT EXISTS directors (
  id BIGSERIAL PRIMARY KEY,
  full_name VARCHAR(200) NOT NULL,
  country VARCHAR(100),
  birth_year INT
);

-- Уникальность, чтобы работал ON CONFLICT (full_name)
CREATE UNIQUE INDEX IF NOT EXISTS uk_directors_full_name
  ON directors(full_name);

-- =========================
-- Таблица фильмов
-- =========================
CREATE TABLE IF NOT EXISTS films (
  id BIGSERIAL PRIMARY KEY,
  title VARCHAR(250) NOT NULL,
  release_year INT CHECK (release_year >= 1888),
  duration_min INT CHECK (duration_min >= 1),
  rating NUMERIC(3,1) CHECK (rating >= 0 AND rating <= 10),
  description VARCHAR(2000),
  director_id BIGINT NOT NULL REFERENCES directors(id)
);

-- Уникальность, чтобы работал ON CONFLICT (title, release_year)
CREATE UNIQUE INDEX IF NOT EXISTS uk_films_title_year
  ON films(title, release_year);

-- =========================
-- Практика №4: таблица аудита изменений
-- =========================
CREATE TABLE IF NOT EXISTS audit_log (
  id BIGSERIAL PRIMARY KEY,
  created_at TIMESTAMP NOT NULL DEFAULT now(),
  action_type VARCHAR(20) NOT NULL,   -- INSERT / UPDATE / DELETE
  entity_name VARCHAR(100) NOT NULL,  -- Director / Film
  entity_id BIGINT,
  details TEXT                        -- изменения (можно JSON-строкой)
);

-- Индексы для удобного просмотра журнала
CREATE INDEX IF NOT EXISTS idx_audit_log_created_at
  ON audit_log(created_at);

CREATE INDEX IF NOT EXISTS idx_audit_log_entity
  ON audit_log(entity_name, entity_id);
