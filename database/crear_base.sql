-- Ejecutar como el usuario postgres. Las tablas las crea la aplicacion con Flyway
-- (backend/src/main/resources/db/migration). Clave SOLO para la demostracion local.
CREATE ROLE pathmind_user LOGIN PASSWORD 'pathmind_demo';
CREATE DATABASE pathmind_db OWNER pathmind_user ENCODING 'UTF8';
