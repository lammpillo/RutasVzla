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


