CREATE TABLE `types` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `type` VARCHAR (30) NOT NULL,

  PRIMARY KEY (`id`),
  CONSTRAINT `uk_types_type` UNIQUE (`type`)
) ENGINE=InnoDB
    DEFAULT CHARSET=utf8mb4
    COLLATE=utf8mb4_unicode_ci;

