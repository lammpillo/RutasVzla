-- Modulo A: Darwin Marcano
-- INSERT.sql

-- 1. ESTADOS
INSERT INTO estado (nombre_estado) VALUES
('Distrito Capital'),
('Miranda'),
('Mérida');

-- 2. MUNICIPIOS
INSERT INTO municipio (nombre_estado, nombre_municipio) VALUES
('Distrito Capital', 'Libertador'),
('Miranda', 'Chacao'),
('Miranda', 'Sucre'),
('Mérida', 'Libertador');

-- 3. PARROQUIAS
INSERT INTO parroquia (nombre_estado, nombre_municipio, nombre_parroquia) VALUES
('Distrito Capital', 'Libertador', 'Catedral'),
('Distrito Capital', 'Libertador', 'Altagracia'),
('Miranda', 'Chacao', 'Chacao'),
('Miranda', 'Sucre', 'Petare'),
('Mérida', 'Libertador', 'El Sagrario');

-- 4. CATEGORÍAS
INSERT INTO categoria (nombre_categoria, descripcion) VALUES
('Monumento Histórico', 'Edificaciones, plazas o sitios de alto valor patrimonial e histórico.'),
('Museo y Galería', 'Espacios culturales dedicados a la exhibición artística, científica o histórica.'),
('Parque Natural', 'Áreas verdes, miradores y reservas ecológicas abiertas al público.'),
('Arquitectura Religiosa', 'Templos, catedrales y basílicas de interés arquitectónico y cultural.');

-- 5 y 6. HITOS + CLASIFICACIÓN OBLIGATORIA (Transacción atómica para cumplir participación total)
BEGIN;

INSERT INTO hito (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
    nombre_hito, latitud_hito, longitud_hito, elevacion,
    libre_acceso, hora_apertura, hora_cierre, estado_operativo
) VALUES
(
    'Distrito Capital', 'Libertador', 'Catedral', 1,
    'Plaza Bolívar de Caracas', 10.506093, -66.914602, 920.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 2,
    'Catedral Metropolitana de Caracas', 10.506310, -66.913850, 922.50,
    FALSE, '08:00:00', '17:30:00', 'operativo'
),
(
    'Miranda', 'Chacao', 'Chacao', 1,
    'Plaza Francia de Altamira', 10.496045, -66.848820, 885.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Mérida', 'Libertador', 'El Sagrario', 1,
    'Catedral Basílica Menor de Mérida', 8.597812, -71.144510, 1630.00,
    FALSE, '07:30:00', '18:00:00', 'operativo'
);

INSERT INTO clasificado_en (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito, nombre_categoria
) VALUES
('Distrito Capital', 'Libertador', 'Catedral', 1, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'Catedral', 2, 'Arquitectura Religiosa'),
('Distrito Capital', 'Libertador', 'Catedral', 2, 'Monumento Histórico'),
('Miranda', 'Chacao', 'Chacao', 1, 'Monumento Histórico'),
('Mérida', 'Libertador', 'El Sagrario', 1, 'Arquitectura Religiosa');

COMMIT;

-- 7. ACTIVIDADES CULTURALES
INSERT INTO actividad_cultural (
    nombre, descripcion, fecha_inicio, fecha_fin,
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito
) VALUES
(
    'Recorrido Guiado Casco Histórico',
    'Visita comentada por la Plaza Bolívar y sus alrededores patrimoniales.',
    '2026-12-10', '2026-12-15',
    'Distrito Capital', 'Libertador', 'Catedral', 1
),
(
    'Concierto Coral de Navidad',
    'Presentación de coros polifónicos en la nave central.',
    '2026-12-18', '2026-12-20',
    'Distrito Capital', 'Libertador', 'Catedral', 2
);

-- 8. PUNTOS DE ANCLAJE AR (HU-VA-001)
INSERT INTO punto_anclaje (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito, id_anclaje,
    latitud_anclaje, longitud_anclaje, altitud_suelo,
    azimut, inclinacion, radio_efectividad, rotacion, escala_visualizacion
) VALUES
(
    'Distrito Capital', 'Libertador', 'Catedral', 1, 1,
    10.506100, -66.914590, 920.10,
    45.00, 0.00, 25.00, 0.00, 1.000
),
(
    'Miranda', 'Chacao', 'Chacao', 1, 1,
    10.496050, -66.848815, 885.20,
    180.00, -5.00, 40.00, 15.00, 1.250
);


--Modulo B: Luis Morales



-- Modulo C: Juan Sánchez



-- Modulo D: Marco Di Mare


