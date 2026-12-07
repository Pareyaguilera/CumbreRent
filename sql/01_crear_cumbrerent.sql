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
                                tipo          ENUM('CARPA', 'SACO_DORMIR') NOT NULL,
                                marca         VARCHAR(60)  NOT NULL,
                                modelo        VARCHAR(80)  NOT NULL,
                                peso_kg       DECIMAL(4,2) NOT NULL,
                                dias_arriendo INT          NOT NULL,
                                estado        ENUM('RESERVADO', 'ENTREGADO', 'EN_REVISION', 'DEVUELTO') NOT NULL DEFAULT 'RESERVADO',
                                cliente_rut   VARCHAR(12)  NOT NULL,
                                PRIMARY KEY (codigo),
                                CONSTRAINT fk_equipo_cliente
                                    FOREIGN KEY (cliente_rut) REFERENCES cliente (rut)
                                        ON UPDATE CASCADE
                                        ON DELETE RESTRICT,
                                CONSTRAINT chk_peso CHECK (peso_kg >= 0.20 AND peso_kg <= 25.00),
                                CONSTRAINT chk_dias CHECK (dias_arriendo >= 1 AND dias_arriendo <= 30)
);

CREATE TABLE carpa (
                       codigo_equipo      VARCHAR(10) NOT NULL,
                       capacidad_personas INT         NOT NULL,
                       temporada          ENUM('VERANO', 'TRES_ESTACIONES', 'CUATRO_ESTACIONES') NOT NULL,
                       PRIMARY KEY (codigo_equipo),
                       CONSTRAINT fk_carpa_equipo
                           FOREIGN KEY (codigo_equipo) REFERENCES equipo_outdoor (codigo)
                               ON UPDATE CASCADE
                               ON DELETE CASCADE,
                       CONSTRAINT chk_capacidad CHECK (capacidad_personas >= 1 AND capacidad_personas <= 8)
);

CREATE TABLE saco_dormir (
                             codigo_equipo VARCHAR(10) NOT NULL,
                             temp_minima_c INT         NOT NULL,
                             tipo_relleno  ENUM('SINTETICO', 'PLUMA') NOT NULL,
                             PRIMARY KEY (codigo_equipo),
                             CONSTRAINT fk_saco_equipo
                                 FOREIGN KEY (codigo_equipo) REFERENCES equipo_outdoor (codigo)
                                     ON UPDATE CASCADE
                                     ON DELETE CASCADE,
                             CONSTRAINT chk_temp CHECK (temp_minima_c >= -20 AND temp_minima_c <= 15)
);