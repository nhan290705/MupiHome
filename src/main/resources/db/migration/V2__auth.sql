ALTER TABLE users ADD COLUMN google_subject text UNIQUE;
ALTER TABLE users ADD COLUMN auth_version bigint NOT NULL DEFAULT 0;
CREATE UNIQUE INDEX users_email_normalized ON users(lower(trim(email)));
