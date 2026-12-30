ALTER TABLE users ADD COLUMN username text, ADD COLUMN avatar_url text;
CREATE UNIQUE INDEX users_username_ci ON users(lower(username));