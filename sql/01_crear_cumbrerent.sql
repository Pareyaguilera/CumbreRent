SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS cumbrerent_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cumbrerent_db;

CREATE TABLE cliente (
                         rut             VARCHAR(12)  NOT NULL,
                         nombre_completo VARCHAR(120) NOT NULL,
                         telefono        CHAR(9)      NOT NULL,
                         PRIMARY KEY (rut)
);

CREATE TABLE equipo_outdoor (
                                codigo        VARCHAR(10)  NOT NULL,
                                tipo          VARCHAR(30)  NOT NULL,
                                marca         VARCHAR(60)  NOT NULL,
                                modelo        VARCHAR(80)  NOT NULL,
                                peso_kg       DECIMAL(4,2) NOT NULL,
                                dias_arriendo INT          NOT NULL,
                                estado        VARCHAR(30)  NOT NULL DEFAULT 'Reservado',
                                cliente_rut   VARCHAR(12)  NOT NULL,
                                PRIMARY KEY (codigo),
                                CONSTRAINT fk_equipo_cliente
                                    FOREIGN KEY (cliente_rut) REFERENCES cliente (rut)
                                        ON UPDATE CASCADE
                                        ON DELETE RESTRICT,
                                CONSTRAINT chk_tipo   CHECK (tipo IN ('Carpa', 'Saco de dormir')),
                                CONSTRAINT chk_estado CHECK (estado IN ('Reservado', 'Entregado', 'En revisión', 'Devuelto')),
                                CONSTRAINT chk_peso   CHECK (peso_kg >= 0.20 AND peso_kg <= 25.00),
                                CONSTRAINT chk_dias   CHECK (dias_arriendo >= 1 AND dias_arriendo <= 30)
);

CREATE TABLE carpa (
                       codigo_equipo      VARCHAR(10) NOT NULL,
                       capacidad_personas INT         NOT NULL,
                       temporada          VARCHAR(30) NOT NULL,
                       PRIMARY KEY (codigo_equipo),
                       CONSTRAINT fk_carpa_equipo
                           FOREIGN KEY (codigo_equipo) REFERENCES equipo_outdoor (codigo)
                               ON UPDATE CASCADE
                               ON DELETE CASCADE,
                       CONSTRAINT chk_capacidad CHECK (capacidad_personas >= 1 AND capacidad_personas <= 8),
                       CONSTRAINT chk_temporada CHECK (temporada IN ('Verano', '3 estaciones', '4 estaciones'))
);

CREATE TABLE saco_dormir (
                             codigo_equipo VARCHAR(10) NOT NULL,
                             temp_minima_c INT         NOT NULL,
                             tipo_relleno  VARCHAR(30) NOT NULL,
                             PRIMARY KEY (codigo_equipo),
                             CONSTRAINT fk_saco_equipo
                                 FOREIGN KEY (codigo_equipo) REFERENCES equipo_outdoor (codigo)
                                     ON UPDATE CASCADE
                                     ON DELETE CASCADE,
                             CONSTRAINT chk_temp    CHECK (temp_minima_c >= -20 AND temp_minima_c <= 15),
                             CONSTRAINT chk_relleno CHECK (tipo_relleno IN ('Sintético', 'Pluma'))
);