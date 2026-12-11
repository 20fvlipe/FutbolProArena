SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS futbol_pro_arena
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE futbol_pro_arena;

DROP TABLE IF EXISTS reserva_futbol11;
DROP TABLE IF EXISTS reserva_futbolito;
DROP TABLE IF EXISTS reserva;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
                         rut              VARCHAR(10) NOT NULL,
                         nombre_completo  VARCHAR(60) NOT NULL,
                         telefono         CHAR(9)     NOT NULL,
                         PRIMARY KEY (rut),
                         CONSTRAINT chk_cliente_rut      CHECK (rut REGEXP '^[0-9]{7,8}-[0-9Kk]$'),
    CONSTRAINT chk_cliente_nombre   CHECK (CHAR_LENGTH(TRIM(nombre_completo)) BETWEEN 3 AND 60),
    CONSTRAINT chk_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE = InnoDB;

CREATE TABLE reserva (
                         codigo          VARCHAR(8)  NOT NULL,
                         rut_cliente     VARCHAR(10) NOT NULL,
                         tipo_reserva    ENUM('FUTBOLITO', 'FUTBOL11') NOT NULL,
                         nombre_equipo   VARCHAR(40) NOT NULL,
                         fecha_partido   DATE        NOT NULL,
                         hora_inicio     TIME        NOT NULL,
                         horario         ENUM('DIURNO', 'NOCTURNO') NOT NULL,
                         numero_cancha   INT         NOT NULL,
                         estado          ENUM('PENDIENTE', 'CONFIRMADA', 'EN_CURSO', 'FINALIZADA') NOT NULL DEFAULT 'PENDIENTE',
                         PRIMARY KEY (codigo),
                         CONSTRAINT fk_reserva_cliente FOREIGN KEY (rut_cliente)
                             REFERENCES cliente(rut)
                             ON UPDATE CASCADE
                             ON DELETE CASCADE,
                         CONSTRAINT chk_reserva_codigo CHECK (codigo REGEXP '^RES-[0-9]{4}$'),
    CONSTRAINT chk_reserva_equipo CHECK (CHAR_LENGTH(TRIM(nombre_equipo)) BETWEEN 2 AND 40),
    CONSTRAINT chk_reserva_cancha CHECK (numero_cancha BETWEEN 1 AND 8)
) ENGINE = InnoDB;

CREATE TABLE reserva_futbolito (
                                   codigo_reserva   VARCHAR(8) NOT NULL,
                                   duracion_minutos INT        NOT NULL,
                                   cantidad_petos   INT        NOT NULL,
                                   PRIMARY KEY (codigo_reserva),
                                   CONSTRAINT fk_futbolito_reserva FOREIGN KEY (codigo_reserva)
                                       REFERENCES reserva(codigo)
                                       ON UPDATE CASCADE
                                       ON DELETE CASCADE,
                                   CONSTRAINT chk_futbolito_duracion CHECK (duracion_minutos IN (60, 80)),
                                   CONSTRAINT chk_futbolito_petos    CHECK (cantidad_petos BETWEEN 0 AND 14)
) ENGINE = InnoDB;

CREATE TABLE reserva_futbol11 (
                                  codigo_reserva      VARCHAR(8) NOT NULL,
                                  categoria           ENUM('INFANTIL', 'JUVENIL', 'SENIOR', 'ADULTA') NOT NULL,
                                  tipo_superficie     ENUM('PASTO_SINTETICO', 'PASTO_NATURAL') NOT NULL,
                                  incluye_arbitro     BOOLEAN    NOT NULL DEFAULT FALSE,
                                  cantidad_camarines  INT        NOT NULL,
                                  PRIMARY KEY (codigo_reserva),
                                  CONSTRAINT fk_futbol11_reserva FOREIGN KEY (codigo_reserva)
                                      REFERENCES reserva(codigo)
                                      ON UPDATE CASCADE
                                      ON DELETE CASCADE,
                                  CONSTRAINT chk_futbol11_camarines CHECK (cantidad_camarines BETWEEN 0 AND 2)
) ENGINE = InnoDB;

CREATE USER IF NOT EXISTS 'futbol_app'@'%' IDENTIFIED BY 'FutbolProArena2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON futbol_pro_arena.* TO 'futbol_app'@'%';
FLUSH PRIVILEGES;