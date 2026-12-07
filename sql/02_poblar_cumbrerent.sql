USE cumbrerent_db;

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES
                                                         ('18456789-2', 'Camila Rojas Morales', '987654321'),
                                                         ('19234567-K', 'Matías Fuentes Vega',  '912345678');

-- Camila tiene 3 equipos -> aplica descuento R4 (10%)
INSERT INTO equipo_outdoor (codigo, tipo, marca, modelo, peso_kg, dias_arriendo, estado, cliente_rut) VALUES
                                                                                                          ('CRP-0101', 'CARPA',       'Doite',       'Himalaya 2',   3.40, 4, 'RESERVADO', '18456789-2'),
                                                                                                          ('SAC-0201', 'SACO_DORMIR', 'Lippi',       'Andes Down',   1.25, 4, 'ENTREGADO', '18456789-2'),
                                                                                                          ('SAC-0202', 'SACO_DORMIR', 'North Face',  'Cat Meow',     1.10, 3, 'RESERVADO', '18456789-2');

-- Matías tiene 1 equipo -> sin descuento
INSERT INTO equipo_outdoor (codigo, tipo, marca, modelo, peso_kg, dias_arriendo, estado, cliente_rut) VALUES
    ('CRP-0102', 'CARPA',       'Coleman',     'Sundome 4',    4.80, 2, 'EN_REVISION', '19234567-K');

INSERT INTO carpa (codigo_equipo, capacidad_personas, temporada) VALUES
                                                                     ('CRP-0101', 2, 'CUATRO_ESTACIONES'),
                                                                     ('CRP-0102', 4, 'VERANO');

INSERT INTO saco_dormir (codigo_equipo, temp_minima_c, tipo_relleno) VALUES
                                                                         ('SAC-0201', -8, 'PLUMA'),
                                                                         ('SAC-0202',  2, 'SINTETICO');