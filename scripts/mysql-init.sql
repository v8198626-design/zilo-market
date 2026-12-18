CREATE DATABASE IF NOT EXISTS wheelo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'wheelo'@'localhost'
  IDENTIFIED BY 'wheelo';

ALTER USER 'wheelo'@'localhost'
  IDENTIFIED BY 'wheelo';

GRANT ALL PRIVILEGES ON wheelo.* TO 'wheelo'@'localhost';

FLUSH PRIVILEGES;
