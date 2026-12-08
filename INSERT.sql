-- Modulo A: Darwin Marcano
-- INSERT.sql

-- 1. ESTADOS
INSERT INTO estado (nombre_estado) VALUES
('Distrito Capital'),
('Miranda'),
('Mérida'),
('Carabobo'),
('Zulia'),
('Lara'),
('Bolívar'),
('Nueva Esparta'),
('Aragua');

-- 2. MUNICIPIOS
INSERT INTO municipio (nombre_estado, nombre_municipio) VALUES
('Distrito Capital', 'Libertador'),
('Miranda', 'Chacao'),
('Miranda', 'Sucre'),
('Miranda', 'El Hatillo'),
('Mérida', 'Libertador'),
('Carabobo', 'Valencia'),
('Zulia', 'Maracaibo'),
('Lara', 'Iribarren'),
('Bolívar', 'Angostura del Orinoco'),
('Nueva Esparta', 'Mariño'),
('Aragua', 'Girardot');

-- 3. PARROQUIAS
INSERT INTO parroquia (nombre_estado, nombre_municipio, nombre_parroquia) VALUES
('Distrito Capital', 'Libertador', 'Catedral'),
('Distrito Capital', 'Libertador', 'Altagracia'),
('Distrito Capital', 'Libertador', 'San Agustín'),
('Distrito Capital', 'Libertador', 'San Bernardino'),
('Distrito Capital', 'Libertador', 'El Recreo'),
('Miranda', 'Chacao', 'Chacao'),
('Miranda', 'Sucre', 'Petare'),
('Miranda', 'El Hatillo', 'El Hatillo'),
('Mérida', 'Libertador', 'El Sagrario'),
('Carabobo', 'Valencia', 'Catedral'),
('Zulia', 'Maracaibo', 'Bolívar'),
('Lara', 'Iribarren', 'Catedral'),
('Bolívar', 'Angostura del Orinoco', 'Catedral'),
('Nueva Esparta', 'Mariño', 'Porlamar'),
('Aragua', 'Girardot', 'Las Delicias');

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
),
(
    'Distrito Capital', 'Libertador', 'Altagracia', 1,
    'Panteón Nacional de Venezuela', 10.511389, -66.912222, 955.00,
    FALSE, '09:00:00', '16:30:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 3,
    'Capitolio Federal (Palacio Federal Legislativo)', 10.505000, -66.915833, 918.00,
    FALSE, '09:00:00', '16:00:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 4,
    'Casa Natal del Libertador', 10.504444, -66.912778, 915.00,
    FALSE, '09:00:00', '16:30:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 5,
    'Museo Bolivariano', 10.504167, -66.912500, 915.00,
    FALSE, '09:00:00', '16:30:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 6,
    'Teatro Municipal de Caracas', 10.502222, -66.917778, 910.00,
    FALSE, '09:00:00', '17:00:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'San Agustín', 1,
    'Museo de Bellas Artes de Caracas', 10.499167, -66.898056, 902.00,
    FALSE, '09:00:00', '17:00:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'San Agustín', 2,
    'Galería de Arte Nacional', 10.500833, -66.896944, 905.00,
    FALSE, '09:00:00', '17:00:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'San Agustín', 3,
    'Parque Los Caobos', 10.498056, -66.893889, 898.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'El Recreo', 1,
    'Parque del Este (Generalísimo Francisco de Miranda)', 10.496389, -66.839722, 875.00,
    FALSE, '05:30:00', '17:00:00', 'operativo'
),
(
    'Distrito Capital', 'Libertador', 'San Bernardino', 1,
    'Museo de Arte Colonial Quinta de Anauco', 10.514444, -66.899444, 960.00,
    FALSE, '09:00:00', '16:00:00', 'operativo'
),
(
    'Miranda', 'Chacao', 'Chacao', 2,
    'Centro Cultural Chacao', 10.491944, -66.854167, 880.00,
    FALSE, '10:00:00', '19:00:00', 'operativo'
),
(
    'Miranda', 'Sucre', 'Petare', 1,
    'Centro Histórico de Petare', 10.478333, -66.809444, 865.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Miranda', 'El Hatillo', 'El Hatillo', 1,
    'Plaza Bolívar de El Hatillo', 10.424167, -66.825833, 1130.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Mérida', 'Libertador', 'El Sagrario', 2,
    'Plaza Bolívar de Mérida', 8.597500, -71.145000, 1628.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Carabobo', 'Valencia', 'Catedral', 1,
    'Catedral Basílica de Nuestra Señora del Socorro', 10.180833, -68.001944, 480.00,
    FALSE, '07:00:00', '18:00:00', 'operativo'
),
(
    'Zulia', 'Maracaibo', 'Bolívar', 1,
    'Basílica de Nuestra Señora de Chiquinquirá', 10.642778, -71.616944, 15.00,
    FALSE, '06:30:00', '19:00:00', 'operativo'
),
(
    'Lara', 'Iribarren', 'Catedral', 1,
    'Catedral de Barquisimeto', 10.066667, -69.316667, 566.00,
    FALSE, '07:30:00', '18:30:00', 'operativo'
),
(
    'Bolívar', 'Angostura del Orinoco', 'Catedral', 1,
    'Museo de Arte Moderno Jesús Soto', 8.121944, -63.535833, 54.00,
    FALSE, '09:30:00', '17:00:00', 'operativo'
),
(
    'Nueva Esparta', 'Mariño', 'Porlamar', 1,
    'Faro de Punta Ballena', 10.996389, -63.776944, 28.00,
    TRUE, NULL, NULL, 'operativo'
),
(
    'Aragua', 'Girardot', 'Las Delicias', 1,
    'Parque Nacional Henri Pittier (Estación Rancho Grande)', 10.348889, -67.684444, 1100.00,
    FALSE, '08:00:00', '16:00:00', 'operativo'
);

INSERT INTO clasificado_en (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito, nombre_categoria
) VALUES
('Distrito Capital', 'Libertador', 'Catedral', 1, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'Catedral', 2, 'Arquitectura Religiosa'),
('Distrito Capital', 'Libertador', 'Catedral', 2, 'Monumento Histórico'),
('Miranda', 'Chacao', 'Chacao', 1, 'Monumento Histórico'),
('Mérida', 'Libertador', 'El Sagrario', 1, 'Arquitectura Religiosa'),
('Distrito Capital', 'Libertador', 'Altagracia', 1, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'Catedral', 3, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'Catedral', 4, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'Catedral', 4, 'Museo y Galería'),
('Distrito Capital', 'Libertador', 'Catedral', 5, 'Museo y Galería'),
('Distrito Capital', 'Libertador', 'Catedral', 6, 'Monumento Histórico'),
('Distrito Capital', 'Libertador', 'San Agustín', 1, 'Museo y Galería'),
('Distrito Capital', 'Libertador', 'San Agustín', 2, 'Museo y Galería'),
('Distrito Capital', 'Libertador', 'San Agustín', 3, 'Parque Natural'),
('Distrito Capital', 'Libertador', 'El Recreo', 1, 'Parque Natural'),
('Distrito Capital', 'Libertador', 'San Bernardino', 1, 'Museo y Galería'),
('Distrito Capital', 'Libertador', 'San Bernardino', 1, 'Monumento Histórico'),
('Miranda', 'Chacao', 'Chacao', 2, 'Museo y Galería'),
('Miranda', 'Sucre', 'Petare', 1, 'Monumento Histórico'),
('Miranda', 'El Hatillo', 'El Hatillo', 1, 'Monumento Histórico'),
('Mérida', 'Libertador', 'El Sagrario', 2, 'Monumento Histórico'),
('Carabobo', 'Valencia', 'Catedral', 1, 'Arquitectura Religiosa'),
('Zulia', 'Maracaibo', 'Bolívar', 1, 'Arquitectura Religiosa'),
('Lara', 'Iribarren', 'Catedral', 1, 'Arquitectura Religiosa'),
('Bolívar', 'Angostura del Orinoco', 'Catedral', 1, 'Museo y Galería'),
('Nueva Esparta', 'Mariño', 'Porlamar', 1, 'Monumento Histórico'),
('Aragua', 'Girardot', 'Las Delicias', 1, 'Parque Natural');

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
),
(
    'Jornada de Historia Republicana',
    'Charla abierta sobre los próceres y el patrimonio cívico en la plaza central.',
    '2026-12-11', '2026-12-13',
    'Distrito Capital', 'Libertador', 'Catedral', 1
),
(
    'Ciclo de Música Sacra',
    'Recital de órgano y música barroca en el recinto catedralicio.',
    '2026-12-14', '2026-12-16',
    'Distrito Capital', 'Libertador', 'Catedral', 2
),
(
    'Tarde de Danza Contemporánea',
    'Muestra de compañías emergentes en la plaza de Altamira.',
    '2026-12-12', '2026-12-14',
    'Miranda', 'Chacao', 'Chacao', 1
),
(
    'Ruta de los Templos Andinos',
    'Visita guiada por la arquitectura religiosa y arte sacro de Mérida.',
    '2026-12-15', '2026-12-17',
    'Mérida', 'Libertador', 'El Sagrario', 1
),
(
    'Guardia de Honor y Memoria Histórica',
    'Recorrido patrimonial por el mausoleo y salas conmemorativas nacionales.',
    '2026-12-16', '2026-12-19',
    'Distrito Capital', 'Libertador', 'Altagracia', 1
),
(
    'Sesión de Derecho e Historia Parlamentaria',
    'Exposición documental sobre la evolución institucional en el Capitolio.',
    '2026-12-17', '2026-12-18',
    'Distrito Capital', 'Libertador', 'Catedral', 3
),
(
    'Lectura de Cartas y Crónicas del Libertador',
    'Actividad literaria y dramatizada en los patios de la Casa Natal.',
    '2026-12-19', '2026-12-21',
    'Distrito Capital', 'Libertador', 'Catedral', 4
),
(
    'Exposición de Reliquias y Campañas',
    'Muestra especial de piezas históricas y cartografía bolivariana.',
    '2026-12-20', '2026-12-23',
    'Distrito Capital', 'Libertador', 'Catedral', 5
),
(
    'Temporada de Zarzuela y Ópera',
    'Funciones líricas y de repertorio clásico en la sala principal del teatro.',
    '2026-12-21', '2026-12-27',
    'Distrito Capital', 'Libertador', 'Catedral', 6
),
(
    'Taller de Grabado y Artes Plásticas',
    'Laboratorio participativo de técnicas gráficas para visitantes.',
    '2026-12-14', '2026-12-18',
    'Distrito Capital', 'Libertador', 'San Agustín', 1
),
(
    'Retrospectiva de Arte Moderno Venezolano',
    'Recorrido curatorial por las colecciones permanentes de la galería.',
    '2026-12-15', '2026-12-22',
    'Distrito Capital', 'Libertador', 'San Agustín', 2
),
(
    'Domingo Familiar y Yoga al Aire Libre',
    'Encuentro recreativo, lectura y bienestar en las áreas verdes del parque.',
    '2026-12-13', '2026-12-20',
    'Distrito Capital', 'Libertador', 'San Agustín', 3
),
(
    'Caminata Ecológica y Avistamiento de Aves',
    'Recorrido ambiental por senderos y lagunas del Parque del Este.',
    '2026-12-12', '2026-12-19',
    'Distrito Capital', 'Libertador', 'El Recreo', 1
),
(
    'Concierto de Cámara en la Casona Colonial',
    'Presentación acústica en los jardines y salones de la Quinta de Anauco.',
    '2026-12-18', '2026-12-20',
    'Distrito Capital', 'Libertador', 'San Bernardino', 1
),
(
    'Feria de Diseño y Artesanía Urbana',
    'Exhibición de creadores locales, cine foro y actividades culturales.',
    '2026-12-16', '2026-12-20',
    'Miranda', 'Chacao', 'Chacao', 2
),
(
    'Festival de Tambor y Tradición Mirandina',
    'Celebración de música tradicional y expresiones populares en el centro histórico.',
    '2026-12-19', '2026-12-21',
    'Miranda', 'Sucre', 'Petare', 1
);

-- 8. PUNTOS DE ANCLAJE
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
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 1, 2,
    10.506150, -66.914650, 920.25,
    90.00, 2.50, 30.00, 10.00, 1.100
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 2, 1,
    10.506320, -66.913840, 922.60,
    120.00, 0.00, 20.00, 0.00, 1.000
),
(
    'Distrito Capital', 'Libertador', 'Altagracia', 1, 1,
    10.511400, -66.912210, 955.15,
    35.00, 4.00, 35.00, 0.00, 1.150
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 3, 1,
    10.505020, -66.915820, 918.10,
    270.00, 0.00, 25.00, 5.00, 1.000
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 4, 1,
    10.504450, -66.912770, 915.05,
    135.00, -2.00, 18.00, 0.00, 0.950
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 5, 1,
    10.504175, -66.912490, 915.10,
    150.00, 0.00, 22.00, 0.00, 1.000
),
(
    'Distrito Capital', 'Libertador', 'Catedral', 6, 1,
    10.502230, -66.917760, 910.20,
    310.00, 3.00, 30.00, 12.00, 1.200
),
(
    'Distrito Capital', 'Libertador', 'San Agustín', 1, 1,
    10.499175, -66.898045, 902.15,
    75.00, 0.00, 25.00, 0.00, 1.000
),
(
    'Distrito Capital', 'Libertador', 'San Agustín', 2, 1,
    10.500840, -66.896935, 905.10,
    60.00, 1.50, 28.00, 0.00, 1.050
);


-- Modulo B: Luis Morales

-- ============================================================================
-- 1, 2, 3 y 4. RED VIAL: VÍAS + MODOS + TRAMOS INICIALES + CONEXIONES
-- (Transacción atómica para cumplir R15: toda vía tiene al menos 1 tramo)
-- ============================================================================
BEGIN;

INSERT INTO via (
    id_via, nombre_via, tipo_infraestructura, tipo_desnivel,
    condicion_terreno, estado_via
) VALUES
(1, 'Avenida Universidad', 'avenida', 'ninguno', 'plano', 'habilitada'),
(2, 'Bulevar Panteón', 'bulevare', 'ninguno', 'plano', 'habilitada'),
(3, 'Avenida Francisco de Miranda', 'avenida', 'puente', 'plano', 'habilitada'),
(4, 'Paseo de la Feria', 'camineria', 'rampa', 'ondulado', 'habilitada');

INSERT INTO via_modo_recorrido (id_via, modo_recorrido) VALUES
(1, 'a pie'),
(1, 'transporte publico'),
(1, 'vehiculo'),
(2, 'a pie'),
(2, 'bicicleta'),
(3, 'a pie'),
(3, 'bicicleta'),
(3, 'transporte publico'),
(3, 'vehiculo'),
(4, 'a pie');

INSERT INTO tramo (
    id_via, id_tramo, latitud_inicio, longitud_inicio, elevacion_inicio,
    latitud_final, longitud_final, elevacion_final, longitud_metros
) VALUES
(1, 1, 10.505500, -66.915200, 918.00, 10.506093, -66.914602, 920.00, 120.50),
(1, 2, 10.506093, -66.914602, 920.00, 10.506500, -66.913500, 923.00, 145.00),
(2, 1, 10.506093, -66.914602, 920.00, 10.507800, -66.914400, 932.00, 210.00),
(3, 1, 10.495500, -66.850100, 882.00, 10.496045, -66.848820, 885.00, 180.00),
(4, 1, 8.597100, -71.145200, 1625.00, 8.597812, -71.144510, 1630.00, 160.00);

INSERT INTO conecta (
    id_via_origen, id_tramo_origen, id_via_destino, id_tramo_destino
) VALUES
(1, 1, 1, 2),
(1, 1, 2, 1);

COMMIT;

-- ============================================================================
-- 5, 6 y 7. PARADAS DE TRANSPORTE + EQUIPAMIENTO + VÍAS ADYACENTES
-- (Transacción atómica para cumplir R14 y R16)
-- ============================================================================
BEGIN;

INSERT INTO parada_transporte (
    codigo_terminal, nombre_descriptivo, modalidad_transporte,
    tarifa_basica, capacidad_aforo, frecuencia_paso_min,
    hora_apertura, hora_cierre, latitud_parada, longitud_parada,
    elevacion_parada, nivel_accesibilidad, estado_disponibilidad
) VALUES
(
    'TERM-CCS-01', 'Estacion Metro Capitolio', 'metro',
    10.00, 400, 5,
    '05:30:00', '23:00:00', 10.505600, -66.915800,
    917.00, 'alta', 'activa'
),
(
    'TERM-CCS-02', 'Parada Autobus Plaza Bolivar', 'autobus',
    15.00, 60, 10,
    '06:00:00', '21:00:00', 10.506200, -66.914100,
    921.00, 'media', 'activa'
),
(
    'TERM-CHA-01', 'Estacion Metro Altamira', 'metro',
    10.00, 500, 4,
    '05:30:00', '23:00:00', 10.495800, -66.849000,
    884.00, 'alta', 'activa'
),
(
    'TERM-MER-01', 'Estacion Teleferico Barinitas', 'teleferico',
    50.00, 120, 15,
    '08:00:00', '18:00:00', 8.595200, -71.141800,
    1577.00, 'alta', 'activa'
);

INSERT INTO parada_equipamiento (codigo_terminal, equipamiento) VALUES
('TERM-CCS-01', 'techo'),
('TERM-CCS-01', 'iluminación_nocturna'),
('TERM-CCS-01', 'punto_venta_taquilla'),
('TERM-CCS-01', 'vigilancia'),
('TERM-CCS-02', 'techo'),
('TERM-CCS-02', 'iluminación_nocturna'),
('TERM-CHA-01', 'techo'),
('TERM-CHA-01', 'iluminación_nocturna'),
('TERM-CHA-01', 'punto_venta_taquilla'),
('TERM-CHA-01', 'vigilancia'),
('TERM-CHA-01', 'módulo_bicicletas'),
('TERM-MER-01', 'techo'),
('TERM-MER-01', 'punto_venta_taquilla'),
('TERM-MER-01', 'vigilancia'),
('TERM-MER-01', 'estacionamiento_transferencia');

INSERT INTO adyacente (codigo_terminal, id_via) VALUES
('TERM-CCS-01', 1),
('TERM-CCS-02', 1),
('TERM-CCS-02', 2),
('TERM-CHA-01', 3),
('TERM-MER-01', 4);

COMMIT;

-- ============================================================================
-- 8 y 9. RUTAS TURÍSTICAS + DETALLE RUTA PARADA
-- (Transacción atómica para cumplir participación total de ruta_turistica)
-- ============================================================================
BEGIN;

INSERT INTO ruta_turistica (
    id_ruta, nombre_ruta, tipo_ruta,
    nombre_estado_origen, nombre_municipio_origen,
    nivel_dificultad, mejor_horario_inicio, duracion_estimada
) VALUES
(
    1, 'Circuito Histórico Casco Central de Caracas', 'fija',
    'Distrito Capital', 'Libertador',
    'facil', '09:00:00', 120
),
(
    2, 'Paseo Urbano Plaza Altamira', 'fija',
    'Miranda', 'Chacao',
    'facil', '10:00:00', 90
),
(
    3, 'Ruta Patrimonial Centro de Mérida', 'dinamica',
    'Mérida', 'Libertador',
    'medio', '08:30:00', 150
);

INSERT INTO detalle_ruta_parada (
    id_ruta, numero_secuencia,
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
    codigo_terminal
) VALUES
(1, 1, 'Distrito Capital', 'Libertador', 'Catedral', 1, 'TERM-CCS-01'),
(1, 2, 'Distrito Capital', 'Libertador', 'Catedral', 2, 'TERM-CCS-02'),
(2, 1, 'Miranda', 'Chacao', 'Chacao', 1, 'TERM-CHA-01'),
(3, 1, 'Mérida', 'Libertador', 'El Sagrario', 1, 'TERM-MER-01');

COMMIT;

-- ============================================================================
-- 10 y 11. RELACIONES DE PROXIMIDAD Y ACCESO CON HITOS
-- ============================================================================
INSERT INTO cercana_a (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito, codigo_terminal
) VALUES
('Distrito Capital', 'Libertador', 'Catedral', 1, 'TERM-CCS-01'),
('Distrito Capital', 'Libertador', 'Catedral', 2, 'TERM-CCS-02'),
('Miranda', 'Chacao', 'Chacao', 1, 'TERM-CHA-01'),
('Mérida', 'Libertador', 'El Sagrario', 1, 'TERM-MER-01');

INSERT INTO accede_por (
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito, id_via, id_tramo
) VALUES
('Distrito Capital', 'Libertador', 'Catedral', 1, 1, 1),
('Distrito Capital', 'Libertador', 'Catedral', 2, 1, 2),
('Miranda', 'Chacao', 'Chacao', 1, 3, 1),
('Mérida', 'Libertador', 'El Sagrario', 1, 4, 1);

-- Sincronizar secuencias SERIAL para evitar conflictos al insertar desde Spring Boot
SELECT setval(pg_get_serial_sequence('via', 'id_via'), (SELECT MAX(id_via) FROM via));
SELECT setval(pg_get_serial_sequence('ruta_turistica', 'id_ruta'), (SELECT MAX(id_ruta) FROM ruta_turistica));



-- Modulo C: Juan Sanchez


-- Datos ficticios para la base de pruebas.
-- Ejecutar despues de cargar los datos de los modulos A y B.

BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM hito
        WHERE (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
            = ('Distrito Capital', 'Libertador', 'Catedral', 1)
    ) THEN
        RAISE EXCEPTION 'Carga primero el hito Plaza Bolivar del Modulo A.';
    END IF;
END;
$$;

INSERT INTO visitante (
    tipo_doc, numero_doc, nombres, apellidos, contrasena_visitante,
    pais_origen, idioma_nativo
)
VALUES (
    'pasaporte', 'DEMO-C-V001', 'Valeria', 'Mendoza',
    '$2b$12$C30pbAoRyJnc1X7MfdU2T.1h.jFTXEf5dDT/nl5TC2gY4vrgbIfai',
    'Venezuela', 'Espanol'
)
ON CONFLICT (tipo_doc, numero_doc) DO NOTHING;

INSERT INTO guia_baquiano (
    numero_rtn, codigo_licencia, contrasena_guia, acreditacion_oficial,
    anios_trayectoria, zona_geografica, tarifa_horario_servicio
)
VALUES (
    'DEMO-C-RTN001', 'DEMO-C-LIC001',
    '$2b$12$IvYivN1uH.l.DIEFL2zyN./SW2GpoawRhKTQvI2jvVu5xIM3tYXnO',
    'Acreditacion ficticia para pruebas',
    6, 'Distrito Capital', 25.00
)
ON CONFLICT (numero_rtn, codigo_licencia) DO NOTHING;

INSERT INTO guia_idioma (numero_rtn, codigo_licencia, idioma)
VALUES
    ('DEMO-C-RTN001', 'DEMO-C-LIC001', 'Espanol'),
    ('DEMO-C-RTN001', 'DEMO-C-LIC001', 'Ingles')
ON CONFLICT DO NOTHING;

INSERT INTO guia_especialidad (numero_rtn, codigo_licencia, especialidad_tematica)
VALUES
    ('DEMO-C-RTN001', 'DEMO-C-LIC001', 'Patrimonio historico'),
    ('DEMO-C-RTN001', 'DEMO-C-LIC001', 'Circuitos urbanos')
ON CONFLICT DO NOTHING;

INSERT INTO visita_hito (
    nombre_estado, nombre_municipio, nombre_parroquia,
    id_hito, tipo_doc, numero_doc, fecha_hora
)
VALUES (
    'Distrito Capital', 'Libertador', 'Catedral',
    1, 'pasaporte', 'DEMO-C-V001', TIMESTAMPTZ '2025-11-15 09:30:00-04'
)
ON CONFLICT DO NOTHING;

INSERT INTO evaluacion_experiencia (
    codigo_resena, tipo_doc_autor, numero_doc_autor,
    nombre_estado_visita, nombre_municipio_visita, nombre_parroquia_visita,
    id_hito_visita, tipo_doc_visita, numero_doc_visita, fecha_hora_visita,
    calificacion_estrellas, indice_seg_percibida, opinion_textual
)
VALUES (
    'DEMO-C-RES-V001', 'pasaporte', 'DEMO-C-V001',
    'Distrito Capital', 'Libertador', 'Catedral',
    1, 'pasaporte', 'DEMO-C-V001', TIMESTAMPTZ '2025-11-15 09:30:00-04',
    5, 4, 'La visita a la plaza permitio conocer la historia del centro de Caracas.'
)
ON CONFLICT (codigo_resena) DO NOTHING;

-- El hito de Darwin es de libre acceso.
-- Para probar el canje, emite otro pase desde la pantalla.
INSERT INTO credencial_digital (
    codigo_verificacion, tipo_doc, numero_doc,
    nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
    fecha_hora_program, monto_abonado, cantidad_benef
)
VALUES (
    'DEMO-C-PASE001', 'pasaporte', 'DEMO-C-V001',
    'Distrito Capital', 'Libertador', 'Catedral', 1,
    CURRENT_TIMESTAMP, 12.50, 1
)
ON CONFLICT (codigo_verificacion) DO NOTHING;

DO $$
DECLARE
    ruta_demo ruta_turistica.id_ruta%TYPE;
    inicio_demo CONSTANT TIMESTAMPTZ := TIMESTAMPTZ '2025-11-15 10:00:00-04';
BEGIN
    -- Si el recorrido ya existe, conserva la ruta que uso la primera carga.
    SELECT id_ruta INTO ruta_demo
    FROM recorrido
    WHERE tipo_doc = 'pasaporte'
      AND numero_doc = 'DEMO-C-V001'
      AND fecha_inicio_rec = inicio_demo
      AND numero_rtn_guia = 'DEMO-C-RTN001'
      AND codigo_licencia_guia = 'DEMO-C-LIC001'
    ORDER BY id_ruta
    LIMIT 1;

    IF ruta_demo IS NULL THEN
        SELECT id_ruta INTO ruta_demo
        FROM ruta_turistica
        WHERE nombre_estado_origen = 'Distrito Capital'
          AND nombre_municipio_origen = 'Libertador'
        ORDER BY id_ruta
        LIMIT 1;
    END IF;

    IF ruta_demo IS NULL THEN
        RAISE NOTICE 'Falta una ruta de Distrito Capital / Libertador. Se omiten los datos vinculados a la ruta.';
        RETURN;
    END IF;

    INSERT INTO adscrito (numero_rtn, codigo_licencia, id_ruta)
    VALUES ('DEMO-C-RTN001', 'DEMO-C-LIC001', ruta_demo)
    ON CONFLICT DO NOTHING;

    INSERT INTO recorrido (
        id_ruta, tipo_doc, numero_doc, fecha_inicio_rec,
        numero_rtn_guia, codigo_licencia_guia, fecha_fin_rec, completado
    )
    VALUES (
        ruta_demo, 'pasaporte', 'DEMO-C-V001', inicio_demo,
        'DEMO-C-RTN001', 'DEMO-C-LIC001', inicio_demo + INTERVAL '90 minutes', TRUE
    )
    ON CONFLICT DO NOTHING;

    INSERT INTO evaluacion_experiencia (
        codigo_resena, tipo_doc_autor, numero_doc_autor,
        id_ruta_rec, fecha_inicio_rec, calificacion_estrellas,
        indice_seg_percibida, opinion_textual
    )
    VALUES (
        'DEMO-C-RES-R001', 'pasaporte', 'DEMO-C-V001',
        ruta_demo, inicio_demo, 4, 5,
        'El guia explico las paradas y mantuvo el recorrido organizado.'
    )
    ON CONFLICT (codigo_resena) DO NOTHING;
END;
$$;

COMMIT;




-- ============================================================================
-- Módulo D: Marco Di Mare
-- Script de datos de prueba (Mínimo 5 registros por entidad)
-- Prerrequisitos: Hito ('Distrito Capital','Libertador','Catedral',1),
--                 Ruta (1), Tramo (1,1), Visitante ('pasaporte','DEMO-C-V001'),
--                 Guía ('DEMO-C-RTN001','DEMO-C-LIC001')
-- ============================================================================

BEGIN;

-- ============================================================================
-- 1. USUARIO_JURIDICO (10 registros: 5 Comercios + 5 Instituciones)
-- ============================================================================
INSERT INTO usuario_juridico (rif, contrasenia_uj) VALUES
    ('J-31245890-1', 'Comercio2026*'),
    ('J-40987123-6', 'Aventura2026*'),
    ('J-29876543-2', 'Artesania2026*'),
    ('J-50112233-4', 'Hospedaje2026*'),
    ('J-30998877-5', 'Sanitario2026*'),
    ('G-20004512-0', 'Inparques2026*'),
    ('G-20008934-7', 'Corpotur2026*'),
    ('G-20001122-3', 'Alcaldia2026*'),
    ('G-20005566-8', 'Patrimonio2026*'),
    ('G-20007788-9', 'ProtCivil2026*');

-- ============================================================================
-- 2. COMERCIO_ALIADO (5 registros — Subtipo ISA)
-- ============================================================================
INSERT INTO comercio_aliado (
    rif,
    razon_social,
    categoria_comercial,
    aforo_personas,
    numero_permiso_sanitario,
    hora_apertura_com,
    hora_cierre_com,
    cuenta_bancaria_inst
) VALUES
    ('J-31245890-1', 'Posada y Café El Ávila C.A.', 'gastronomico', 65, 'MS-DC-2026-00412', TIME '08:00:00', TIME '21:00:00', '01020552210000123456'),
    ('J-40987123-6', 'Ecoturismo Los Roques y Aventura S.R.L.', 'alquiler_equipos', 30, 'MS-DC-2026-00889', TIME '07:30:00', TIME '18:30:00', '01340946380000654321'),
    ('J-29876543-2', 'Artesanías Tierra de Gracia C.A.', 'artesanal', 40, 'MS-DC-2026-01104', TIME '09:00:00', TIME '19:00:00', '01050080110000789012'),
    ('J-50112233-4', 'Hotel Boutique Colonial Caracas C.A.', 'hospedaje', 90, 'MS-DC-2026-01455', TIME '00:00:00', TIME '23:59:00', '01080234560000345678'),
    ('J-30998877-5', 'Asistencia Médica Ruta Segura C.A.', 'sanitario', 25, 'MS-DC-2026-01920', TIME '06:30:00', TIME '20:00:00', '01140165780000901234');

-- ============================================================================
-- 3. INSTITUCION_ENTE_PUBLICO (5 registros — Subtipo ISA)
-- ============================================================================
INSERT INTO institucion_ente_publico (
    rif,
    denom_oficial,
    nivel_territorial_comp,
    nombre_func_enlace,
    decreto_adscrip_patrim
) VALUES
    ('G-20004512-0', 'Instituto Nacional de Parques (INPARQUES)', 'nacional', 'Ing. Carlos Mendoza', 'Decreto Nro. 4.112 — Gaceta Oficial 41.820'),
    ('G-20008934-7', 'Corporación de Turismo del Distrito Capital', 'estadal', 'Lcda. Mariana Briceño', 'Decreto Estadal Nro. 018-2025'),
    ('G-20001122-3', 'Alcaldía del Municipio Bolivariano Libertador', 'municipal', 'Arq. Roberto Salazar', 'Ordenanza Patrimonial Nro. 042-2024'),
    ('G-20005566-8', 'Instituto del Patrimonio Cultural (IPC)', 'nacional', 'Dra. Elena Villalobos', 'Ley de Protección y Defensa del Patrimonio'),
    ('G-20007788-9', 'Protección Civil y Administración de Desastres D.C.', 'estadal', 'Cmdte. Luis Pérez', 'Resolución Ministerial Nro. 109-2025');

-- ============================================================================
-- 4. EXPERIENCIA_PROMOCIONAL (5 registros)
-- ============================================================================
INSERT INTO experiencia_promocional (
    titulo,
    fecha_activacion,
    fecha_vencimiento,
    descripcion,
    precio_total,
    cupo_maximo,
    porcentaje_descuento,
    codigo_promocional,
    rif_comercio,
    razon_social_comercio,
    id_ruta,
    numero_rtn_guia,
    codigo_licencia_guia
) VALUES
    (
        'Ruta Gastronómica Casco Histórico',
        (CURRENT_DATE - INTERVAL '5 days')::DATE,
        (CURRENT_DATE + INTERVAL '25 days')::DATE,
        'Recorrido guiado por plazas patrimoniales con degustación de platos mantuanos.',
        45.00, 20, 20.00, 'CASCO20',
        'J-31245890-1', 'Posada y Café El Ávila C.A.',
        1, 'DEMO-C-RTN001', 'DEMO-C-LIC001'
    ),
    (
        'Expedición Fotográfica y Alquiler de Equipos',
        (CURRENT_DATE - INTERVAL '4 days')::DATE,
        (CURRENT_DATE + INTERVAL '40 days')::DATE,
        'Préstamo de binoculares y kits de senderismo con acompañamiento certificado.',
        60.00, 10, 15.00, 'ECO15',
        'J-40987123-6', 'Ecoturismo Los Roques y Aventura S.R.L.',
        1, 'DEMO-C-RTN001', 'DEMO-C-LIC001'
    ),
    (
        'Taller de Cerámica y Tejido Tradicional',
        (CURRENT_DATE - INTERVAL '3 days')::DATE,
        (CURRENT_DATE + INTERVAL '30 days')::DATE,
        'Experiencia práctica con maestros artesanos locales e incluye pieza elaborada.',
        30.00, 12, 25.00, 'ARTE25',
        'J-29876543-2', 'Artesanías Tierra de Gracia C.A.',
        1, 'DEMO-C-RTN001', 'DEMO-C-LIC001'
    ),
    (
        'Noche Patrimonial con Desayuno Criollo',
        (CURRENT_DATE - INTERVAL '2 days')::DATE,
        (CURRENT_DATE + INTERVAL '35 days')::DATE,
        'Alojamiento en casona restaurada del centro histórico con desayuno típico.',
        110.00, 8, 30.00, 'HOTEL30',
        'J-50112233-4', 'Hotel Boutique Colonial Caracas C.A.',
        1, 'DEMO-C-RTN001', 'DEMO-C-LIC001'
    ),
    (
        'Chequeo Preventivo y Kit de Hidratación',
        (CURRENT_DATE - INTERVAL '1 day')::DATE,
        (CURRENT_DATE + INTERVAL '20 days')::DATE,
        'Evaluación de signos vitales y kit de hidratación previo a rutas de montaña.',
        20.00, 25, 50.00, NULL,
        'J-30998877-5', 'Asistencia Médica Ruta Segura C.A.',
        1, 'DEMO-C-RTN001', 'DEMO-C-LIC001'
    );

-- ============================================================================
-- 5. EXPERIENCIA_PROMOCIONAL_HITO (5 registros — Relación M:N)
-- ============================================================================
INSERT INTO experiencia_promocional_hito (
    titulo_experiencia,
    fecha_activacion,
    nombre_estado,
    nombre_municipio,
    nombre_parroquia,
    id_hito
) VALUES
    ('Ruta Gastronómica Casco Histórico', (CURRENT_DATE - INTERVAL '5 days')::DATE, 'Distrito Capital', 'Libertador', 'Catedral', 1),
    ('Expedición Fotográfica y Alquiler de Equipos', (CURRENT_DATE - INTERVAL '4 days')::DATE, 'Distrito Capital', 'Libertador', 'Catedral', 1),
    ('Taller de Cerámica y Tejido Tradicional', (CURRENT_DATE - INTERVAL '3 days')::DATE, 'Distrito Capital', 'Libertador', 'Catedral', 1),
    ('Noche Patrimonial con Desayuno Criollo', (CURRENT_DATE - INTERVAL '2 days')::DATE, 'Distrito Capital', 'Libertador', 'Catedral', 1),
    ('Chequeo Preventivo y Kit de Hidratación', (CURRENT_DATE - INTERVAL '1 day')::DATE, 'Distrito Capital', 'Libertador', 'Catedral', 1);
-- ============================================================================
-- 6. REPORTE_INCIDENCIA (6 registros con arco exclusivo de reportante explícito)
-- ============================================================================

-- 6.1 Crítica Activa en Tramo Vial (Reportada por Institución -> nace activa)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'critico', 'activo',
    'Deslizamiento de tierra bloquea el canal derecho de acceso al sector mirador.',
    CURRENT_TIMESTAMP - INTERVAL '8 hours',
    CURRENT_TIMESTAMP + INTERVAL '3 days',
    'Maquinaria pesada en sitio; se extienden labores de despeje por lluvias.',
    1, 1,
    NULL, NULL, NULL, NULL,
    'G-20004512-0',
    NULL, NULL,
    NULL, NULL,
    NULL
);

-- 6.2 Crítica Activa en Hito Turístico (Reportada por Institución -> nace activa)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'critico', 'activo',
    'Desprendimiento parcial de cornisa en fachada norte; perímetro acordonado.',
    CURRENT_TIMESTAMP - INTERVAL '5 hours',
    CURRENT_TIMESTAMP + INTERVAL '4 days',
    NULL,
    NULL, NULL,
    'Distrito Capital', 'Libertador', 'Catedral', 1,
    'G-20005566-8',
    NULL, NULL,
    NULL, NULL,
    NULL
);

-- 6.3 Media Activa en Hito Turístico (Reportada por Visitante y validada por Institución)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'medio', 'activo',
    'Señalética interpretativa deteriorada en la entrada principal del monumento.',
    CURRENT_TIMESTAMP - INTERVAL '1 day',
    CURRENT_TIMESTAMP + INTERVAL '7 days',
    NULL,
    NULL, NULL,
    'Distrito Capital', 'Libertador', 'Catedral', 1,
    NULL,
    'pasaporte', 'DEMO-C-V001',
    NULL, NULL,
    'G-20008934-7'
);

-- 6.4 Baja Activa en Tramo Vial (Reportada por Guía Baquiano y validada por Institución)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'bajo', 'activo',
    'Luminaria intermitente en el tramo peatonal nocturno; transitable con precaución.',
    CURRENT_TIMESTAMP - INTERVAL '12 hours',
    CURRENT_TIMESTAMP + INTERVAL '10 days',
    NULL,
    1, 1,
    NULL, NULL, NULL, NULL,
    NULL,
    NULL, NULL,
    'DEMO-C-RTN001', 'DEMO-C-LIC001',
    'G-20001122-3'
);

-- 6.5 Media Preliminar en Hito Turístico (Reportada por Visitante, pendiente de confirmar)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'medio', 'preliminar',
    'Acumulación de agua pluvial en patio central tras precipitaciones.',
    CURRENT_TIMESTAMP - INTERVAL '2 hours',
    CURRENT_TIMESTAMP + INTERVAL '2 days',
    NULL,
    NULL, NULL,
    'Distrito Capital', 'Libertador', 'Catedral', 1,
    NULL,
    'pasaporte', 'DEMO-C-V001',
    NULL, NULL,
    NULL
);

-- 6.6 Baja Preliminar en Tramo Vial (Reportada por Guía Baquiano, pendiente de confirmar)
INSERT INTO reporte_incidencia (
    nivel_severidad, estado_reporte, narrativa_evento,
    fecha_hora_deteccion, fecha_estimada_solucion, motivo_prorroga,
    id_via, id_tramo,
    nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito,
    rif_inst_reporta,
    tipo_doc_visitante, numero_doc_visitante,
    numero_rtn_guia, codigo_licencia_guia,
    rif_inst_valida
) VALUES (
    'bajo', 'preliminar',
    'Rama caída sobre el borde del sendero sin obstruir el paso peatonal.',
    CURRENT_TIMESTAMP - INTERVAL '1 hour',
    CURRENT_TIMESTAMP + INTERVAL '1 day',
    NULL,
    1, 1,
    NULL, NULL, NULL, NULL,
    NULL,
    NULL, NULL,
    'DEMO-C-RTN001', 'DEMO-C-LIC001',
    NULL
);

COMMIT;