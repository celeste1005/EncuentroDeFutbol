CREATE DATABASE IF NOT EXISTS resultados_futbol
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE resultados_futbol;

CREATE TABLE IF NOT EXISTS equipos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  pais VARCHAR(80) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_equipos_nombre_pais UNIQUE (nombre, pais)
);

CREATE TABLE IF NOT EXISTS encuentros (
  id BIGINT NOT NULL AUTO_INCREMENT,
  fecha_hora DATETIME NOT NULL,
  equipo_local_id BIGINT NOT NULL,
  equipo_visitante_id BIGINT NOT NULL,
  estado VARCHAR(20) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT ck_encuentros_equipos_distintos CHECK (equipo_local_id <> equipo_visitante_id),
  CONSTRAINT ck_encuentros_estado CHECK (estado IN ('PROGRAMADO', 'EN_JUEGO', 'FINALIZADO'))
);

CREATE TABLE IF NOT EXISTS resultados (
  id BIGINT NOT NULL AUTO_INCREMENT,
  encuentro_id BIGINT NOT NULL,
  goles_local INT NOT NULL,
  goles_visitante INT NOT NULL,
  actualizado_en DATETIME NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_resultados_encuentro UNIQUE (encuentro_id),
  CONSTRAINT ck_resultados_goles_local CHECK (goles_local >= 0),
  CONSTRAINT ck_resultados_goles_visitante CHECK (goles_visitante >= 0)
);
