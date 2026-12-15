CREATE TABLE `users` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `login` varchar(60) NOT NULL,
  `password` varchar(255) NOT NULL,
  `firstname` varchar(60) NOT NULL,
  `lastname` varchar(60) NOT NULL,
  `email` varchar(255) NOT NULL,
  `langue` varchar(2) NOT NULL,
  `role` enum('ADMIN','MEMBER','AFFILIATE','PRESS','PRODUCER') NOT NULL DEFAULT 'MEMBER',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY(id),
  CONSTRAINT `uk_users_login` UNIQUE (`login`),
  CONSTRAINT `uk_users_email` UNIQUE (`email`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
