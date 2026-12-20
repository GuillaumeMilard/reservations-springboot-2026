CREATE TABLE `password_reset_tokens` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `token_hash` CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expires_at` DATETIME NOT NULL,

  PRIMARY KEY (`id`),

  CONSTRAINT uk_password_reset_tokens_hash
      UNIQUE (`token_hash`),

  CONSTRAINT uk_password_reset_tokens_user
      UNIQUE (`user_id`),

  CONSTRAINT fk_password_reset_tokens_user
      FOREIGN KEY (`user_id`)
          REFERENCES users(`id`)
          ON DELETE CASCADE,

  INDEX idx_password_reset_tokens_expires_at (`expires_at`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
