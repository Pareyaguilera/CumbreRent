SET NAMES utf8mb4;
USE cumbrerent_db;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
                                                         ('18456789-2', 'Camila Rojas Morales', '987654321'),
                                                         ('19234567-K', 'Matías Fuentes Vega',  '912345678');

-- Camila tiene 3 equipos -> aplica descuento R4 (10%)
INSERT INTO equipo_outdoor (codigo, tipo, marca, modelo, peso_kg, dias_arriendo, estado, cliente_rut) VALUES
                                                                                                          ('CRP-0101', 'Carpa',          'Doite',      'Himalaya 2', 3.40, 4, 'Reservado',   '18456789-2'),
                                                                                                          ('SAC-0201', 'Saco de dormir', 'Lippi',      'Andes Down', 1.25, 4, 'Entregado',   '18456789-2'),
                                                                                                          ('SAC-0202', 'Saco de dormir', 'North Face', 'Cat Meow',   1.10, 3, 'Reservado',   '18456789-2');

-- Matías tiene 1 equipo -> sin descuento
INSERT INTO equipo_outdoor (codigo, tipo, marca, modelo, peso_kg, dias_arriendo, estado, cliente_rut) VALUES
    ('CRP-0102', 'Carpa',          'Coleman',    'Sundome 4',  4.80, 2, 'En revisión', '19234567-K');

INSERT INTO carpa (codigo_equipo, capacidad_personas, temporada) VALUES
                                                                     ('CRP-0101', 2, '4 estaciones'),
                                                                     ('CRP-0102', 4, 'Verano');

INSERT INTO saco_dormir (codigo_equipo, temp_minima_c, tipo_relleno) VALUES
                                                                         ('SAC-0201', -8, 'Pluma'),
                                                                         ('SAC-0202',  2, 'Sintético');