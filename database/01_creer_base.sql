-- =====================================================================
--  AmbulancePro — création de la base et de son utilisateur
--  À lancer UNE fois, en administrateur du serveur :
--      sudo mariadb < database/01_creer_base.sql
--  Les tables sont ensuite créées par l'application au démarrage
--  (src/main/resources/db/schema.sql).
--
--  Mot de passe de l'utilisateur : à changer pour un usage réel, puis
--  le donner à l'application avec la variable DB_PASSWORD.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS ambulancepro
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'ambulancepro'@'localhost' IDENTIFIED BY 'ambulancepro';
GRANT ALL PRIVILEGES ON ambulancepro.* TO 'ambulancepro'@'localhost';
FLUSH PRIVILEGES;
