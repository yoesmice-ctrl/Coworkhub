-- Ejecutar una sola vez como usuario administrador de MySQL (root) antes del primer arranque.
CREATE DATABASE IF NOT EXISTS coworkhub CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'coworkhub'@'%' IDENTIFIED BY 'coworkhub';
GRANT ALL PRIVILEGES ON coworkhub.* TO 'coworkhub'@'%';
FLUSH PRIVILEGES;
