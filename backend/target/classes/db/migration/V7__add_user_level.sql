ALTER TABLE "user" ADD COLUMN user_level VARCHAR(50);

UPDATE "user" SET user_level = 'BRONZE' WHERE user_level IS NULL;

CREATE INDEX idx_user_level ON "user" (user_level);
