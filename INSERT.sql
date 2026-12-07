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



-- Modulo D: Marco Di Mare


