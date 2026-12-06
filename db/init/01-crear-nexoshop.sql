-- Se ejecuta una sola vez: cuando el volumen está vacío.
-- La aplicación usa su propio usuario, sin permisos de superusuario.
\getenv clave NEXOSHOP_DB_PASSWORD
CREATE ROLE nexoshop LOGIN PASSWORD :'clave';
CREATE DATABASE nexoshop OWNER nexoshop;
REVOKE ALL ON DATABASE nexoshop FROM PUBLIC;
