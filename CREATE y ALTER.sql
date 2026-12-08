-- Modulo A: Darwin Marcano

-- 1. ESTADO (Entidad fuerte)
CREATE TABLE estado (
    nombre_estado VARCHAR(100) NOT NULL,

    CONSTRAINT pk_estado PRIMARY KEY (nombre_estado)
);

-- 2. MUNICIPIO (Entidad débil de ESTADO - Relación identificadora EN)
CREATE TABLE municipio (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,

    CONSTRAINT pk_municipio PRIMARY KEY (nombre_estado, nombre_municipio),
    CONSTRAINT fk_municipio_estado FOREIGN KEY (nombre_estado)
        REFERENCES estado (nombre_estado)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 3. PARROQUIA (Entidad débil de MUNICIPIO - Relación identificadora CONTIENE)
CREATE TABLE parroquia (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,

    CONSTRAINT pk_parroquia PRIMARY KEY (nombre_estado, nombre_municipio, nombre_parroquia),
    CONSTRAINT fk_parroquia_municipio FOREIGN KEY (nombre_estado, nombre_municipio)
        REFERENCES municipio (nombre_estado, nombre_municipio)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 4. CATEGORÍA (Entidad fuerte)
CREATE TABLE categoria (
    nombre_categoria VARCHAR(80) NOT NULL,
    descripcion TEXT NOT NULL,

    CONSTRAINT pk_categoria PRIMARY KEY (nombre_categoria)
);

-- 5. HITO (Entidad débil de PARROQUIA - Relación identificadora UBICADO_EN)
CREATE TABLE hito (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,
    nombre_hito VARCHAR(150) NOT NULL,
    latitud_hito DECIMAL(9, 6) NOT NULL,
    longitud_hito DECIMAL(9, 6) NOT NULL,
    elevacion DECIMAL(8, 2) NOT NULL,
    libre_acceso BOOLEAN NOT NULL DEFAULT TRUE,
    hora_apertura TIME NULL,
    hora_cierre TIME NULL,
    estado_operativo VARCHAR(30) NOT NULL DEFAULT 'operativo',

    CONSTRAINT pk_hito PRIMARY KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito),
    CONSTRAINT fk_hito_parroquia FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia)
        REFERENCES parroquia (nombre_estado, nombre_municipio, nombre_parroquia)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Restricción de nombre único por parroquia
    CONSTRAINT uq_hito_nombre_parroquia UNIQUE (
        nombre_estado, nombre_municipio, nombre_parroquia, nombre_hito
    ),
    CONSTRAINT ck_hito_id_positivo CHECK (id_hito > 0),
    -- Coordenadas válidas
    CONSTRAINT ck_hito_coordenadas CHECK (
        latitud_hito BETWEEN -90 AND 90 AND
        longitud_hito BETWEEN -180 AND 180
    ),
    -- Regla de horario según libre_acceso
    CONSTRAINT ck_hito_horario_libre_acceso CHECK (
        (libre_acceso = TRUE AND hora_apertura IS NULL AND hora_cierre IS NULL)
        OR
        (libre_acceso = FALSE AND hora_apertura IS NOT NULL AND hora_cierre IS NOT NULL AND hora_apertura < hora_cierre)
    ),
    CONSTRAINT ck_hito_estado_operativo CHECK (
        estado_operativo IN ('operativo', 'en_restauracion', 'cerrado_temporalmente', 'inactivo')
    )
);

-- 6. CLASIFICADO_EN (Relación muchos a muchos obligatoria entre HITO y CATEGORÍA)
CREATE TABLE clasificado_en (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,
    nombre_categoria VARCHAR(80) NOT NULL,

    CONSTRAINT pk_clasificado_en PRIMARY KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito, nombre_categoria
    ),
    CONSTRAINT fk_clasificado_hito FOREIGN KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito
    )
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_clasificado_categoria FOREIGN KEY (nombre_categoria)
        REFERENCES categoria (nombre_categoria)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 7. ACTIVIDAD_CULTURAL (Entidad fuerte con FK obligatoria hacia HITO - Relación PROGRAMA 1:N)
CREATE TABLE actividad_cultural (
    id_actividad SERIAL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,

    CONSTRAINT pk_actividad_cultural PRIMARY KEY (id_actividad),
    CONSTRAINT fk_actividad_hito FOREIGN KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito
    )
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_actividad_fechas CHECK (fecha_inicio <= fecha_fin)
);

-- 8. PUNTO_ANCLAJE (Entidad débil de HITO)
CREATE TABLE punto_anclaje (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,
    id_anclaje INT NOT NULL,
    latitud_anclaje DECIMAL(9, 6) NOT NULL,
    longitud_anclaje DECIMAL(9, 6) NOT NULL,
    altitud_suelo DECIMAL(8, 2) NOT NULL,
    azimut DECIMAL(5, 2) NOT NULL,
    inclinacion DECIMAL(5, 2) NOT NULL,
    radio_efectividad DECIMAL(8, 2) NOT NULL,
    rotacion DECIMAL(5, 2) NOT NULL,
    escala_visualizacion DECIMAL(6, 3) NOT NULL DEFAULT 1.000,

    CONSTRAINT pk_punto_anclaje PRIMARY KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito, id_anclaje
    ),
    CONSTRAINT fk_anclaje_hito FOREIGN KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito
    )
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_anclaje_id_positivo CHECK (id_anclaje > 0),
    CONSTRAINT ck_anclaje_coordenadas CHECK (
        latitud_anclaje BETWEEN -90 AND 90 AND
        longitud_anclaje BETWEEN -180 AND 180
    ),
    CONSTRAINT ck_anclaje_orientacion CHECK (
        azimut >= 0 AND azimut < 360 AND
        inclinacion BETWEEN -90 AND 90 AND
        rotacion >= 0 AND rotacion < 360
    ),
    CONSTRAINT ck_anclaje_metricas CHECK (
        radio_efectividad > 0 AND
        escala_visualizacion > 0
    )
);

-- TRIGGER DIFERIDO PARA GARANTIZAR PARTICIPACION TOTAL
CREATE OR REPLACE FUNCTION fn_validar_hito_tiene_categoria() RETURNS TRIGGER AS $$
DECLARE
    v_est VARCHAR(100);
    v_mun VARCHAR(100);
    v_par VARCHAR(100);
    v_hito INT;
BEGIN
    v_est := COALESCE(NEW.nombre_estado, OLD.nombre_estado);
    v_mun := COALESCE(NEW.nombre_municipio, OLD.nombre_municipio);
    v_par := COALESCE(NEW.nombre_parroquia, OLD.nombre_parroquia);
    v_hito := COALESCE(NEW.id_hito, OLD.id_hito);

    IF EXISTS (
        SELECT 1 FROM hito
        WHERE nombre_estado = v_est
          AND nombre_municipio = v_mun
          AND nombre_parroquia = v_par
          AND id_hito = v_hito
    ) AND NOT EXISTS (
        SELECT 1 FROM clasificado_en
        WHERE nombre_estado = v_est
          AND nombre_municipio = v_mun
          AND nombre_parroquia = v_par
          AND id_hito = v_hito
    ) THEN
        RAISE EXCEPTION 'El hito % (%, %, %) debe tener al menos una categoría asignada en CLASIFICADO_EN.',
            v_hito, v_par, v_mun, v_est;
    END IF;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_hito_participacion_categoria_ins ON hito;
CREATE CONSTRAINT TRIGGER trg_hito_participacion_categoria_ins
AFTER INSERT ON hito
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_hito_tiene_categoria();

DROP TRIGGER IF EXISTS trg_hito_participacion_categoria_del ON clasificado_en;
CREATE CONSTRAINT TRIGGER trg_hito_participacion_categoria_del
AFTER DELETE ON clasificado_en
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_hito_tiene_categoria();

ALTER TABLE hito 
ADD COLUMN IF NOT EXISTS fecha_cambio_estado TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

CREATE OR REPLACE FUNCTION fn_actualizar_fecha_estado_hito()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.estado_operativo IS DISTINCT FROM NEW.estado_operativo THEN
        NEW.fecha_cambio_estado := CURRENT_TIMESTAMP;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_fecha_estado_hito ON hito;
CREATE TRIGGER trg_fecha_estado_hito
BEFORE UPDATE ON hito
FOR EACH ROW
EXECUTE FUNCTION fn_actualizar_fecha_estado_hito();

--Modulo B: Luis Morales

-- ============================================================================
-- MÓDULO: RUTAS TURÍSTICAS, PARADAS DE TRANSPORTE Y RED VIAL (PostgreSQL)
-- ============================================================================

-- 1. VÍA (Entidad fuerte)
CREATE TABLE via (
    id_via SERIAL,
    nombre_via VARCHAR(150) NOT NULL,
    tipo_infraestructura VARCHAR(80) NOT NULL,
    tipo_desnivel VARCHAR(30) NOT NULL,
    condicion_terreno VARCHAR(80) NOT NULL,
    estado_via VARCHAR(30) NOT NULL DEFAULT 'habilitada',

    CONSTRAINT pk_via PRIMARY KEY (id_via),
    CONSTRAINT ck_via_infraestructura CHECK (
        tipo_infraestructura IN ('calle', 'avenida', 'bulevare', 'camineria', 'sendero', 'puente')
    ),
    CONSTRAINT ck_via_desnivel CHECK (
        tipo_desnivel IN ('escalinata', 'puente', 'rampa', 'ninguno')
    ),
    CONSTRAINT ck_via_terreno CHECK (
        condicion_terreno IN ('plano', 'ondulado', 'montanoso', 'escarpado')
    ),
    CONSTRAINT ck_via_estado CHECK (
        estado_via IN ('habilitada', 'cierre_parcial', 'cierre_total')
    )
);

-- 2. VÍA_MODO_RECORRIDO (Atributo multivaluado de VÍA)
CREATE TABLE via_modo_recorrido (
    id_via INT NOT NULL,
    modo_recorrido VARCHAR(60) NOT NULL,

    CONSTRAINT pk_via_modo_recorrido PRIMARY KEY (id_via, modo_recorrido),
    CONSTRAINT fk_via_modo_via FOREIGN KEY (id_via)
        REFERENCES via (id_via)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_via_modo_dom CHECK (
        modo_recorrido IN ('a pie', 'bicicleta', 'transporte publico', 'vehiculo')
    )
);

-- 3. TRAMO (Entidad débil de VÍA - Relación identificadora POSEE)
CREATE TABLE tramo (
    id_via INT NOT NULL,
    id_tramo INT NOT NULL,
    latitud_inicio DECIMAL(9, 6) NOT NULL,
    longitud_inicio DECIMAL(9, 6) NOT NULL,
    elevacion_inicio DECIMAL(8, 2) NOT NULL,
    latitud_final DECIMAL(9, 6) NOT NULL,
    longitud_final DECIMAL(9, 6) NOT NULL,
    elevacion_final DECIMAL(8, 2) NOT NULL,
    longitud_metros DECIMAL(10, 2) NOT NULL,

    CONSTRAINT pk_tramo PRIMARY KEY (id_via, id_tramo),
    CONSTRAINT fk_tramo_via FOREIGN KEY (id_via)
        REFERENCES via (id_via)
        ON UPDATE CASCADE ON DELETE CASCADE,
    -- R25: Rango válido de coordenadas
    CONSTRAINT ck_tramo_coord_inicio CHECK (
        latitud_inicio BETWEEN -90 AND 90 AND
        longitud_inicio BETWEEN -180 AND 180
    ),
    CONSTRAINT ck_tramo_coord_final CHECK (
        latitud_final BETWEEN -90 AND 90 AND
        longitud_final BETWEEN -180 AND 180
    ),
    -- R26: Longitud positiva
    CONSTRAINT ck_tramo_longitud CHECK (longitud_metros > 0)
);

-- 4. CONECTA (Relación M:N recursiva sobre TRAMO)
CREATE TABLE conecta (
    id_via_origen INT NOT NULL,
    id_tramo_origen INT NOT NULL,
    id_via_destino INT NOT NULL,
    id_tramo_destino INT NOT NULL,

    CONSTRAINT pk_conecta PRIMARY KEY (
        id_via_origen, id_tramo_origen, id_via_destino, id_tramo_destino
    ),
    CONSTRAINT fk_conecta_origen FOREIGN KEY (id_via_origen, id_tramo_origen)
        REFERENCES tramo (id_via, id_tramo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_conecta_destino FOREIGN KEY (id_via_destino, id_tramo_destino)
        REFERENCES tramo (id_via, id_tramo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    -- R24: Un tramo no se conecta consigo mismo
    CONSTRAINT ck_conecta_no_autoreferencia CHECK (
        NOT (id_via_origen = id_via_destino AND id_tramo_origen = id_tramo_destino)
    )
);

-- 5. PARADA_TRANSPORTE (Entidad fuerte)
CREATE TABLE parada_transporte (
    codigo_terminal VARCHAR(30) NOT NULL,
    nombre_descriptivo VARCHAR(150) NOT NULL,
    modalidad_transporte VARCHAR(60) NOT NULL,
    tarifa_basica DECIMAL(10, 2) NOT NULL,
    capacidad_aforo INT NOT NULL,
    frecuencia_paso_min INT NOT NULL,
    hora_apertura TIME NOT NULL,
    hora_cierre TIME NOT NULL,
    latitud_parada DECIMAL(9, 6) NOT NULL,
    longitud_parada DECIMAL(9, 6) NOT NULL,
    elevacion_parada DECIMAL(8, 2) NOT NULL,
    nivel_accesibilidad VARCHAR(50) NOT NULL,
    estado_disponibilidad VARCHAR(30) NOT NULL DEFAULT 'activa',

    CONSTRAINT pk_parada_transporte PRIMARY KEY (codigo_terminal),
    CONSTRAINT ck_parada_modalidad CHECK (
        modalidad_transporte IN ('metro', 'autobus', 'barco', 'teleferico')
    ),
    CONSTRAINT ck_parada_accesibilidad CHECK (
        nivel_accesibilidad IN ('baja', 'media', 'alta')
    ),
    -- R17: Dominio de estado_disponibilidad
    CONSTRAINT ck_parada_estado CHECK (
        estado_disponibilidad IN ('activa', 'en_mantenimiento', 'fuera_de_servicio')
    ),
    -- R21: Tarifa >= 0, frecuencia > 0, aforo > 0
    CONSTRAINT ck_parada_metricas CHECK (
        tarifa_basica >= 0 AND
        frecuencia_paso_min > 0 AND
        capacidad_aforo > 0
    ),
    -- R22: Hora de apertura anterior a hora de cierre
    CONSTRAINT ck_parada_horario CHECK (hora_apertura < hora_cierre),
    -- R25: Coordenadas válidas
    CONSTRAINT ck_parada_coordenadas CHECK (
        latitud_parada BETWEEN -90 AND 90 AND
        longitud_parada BETWEEN -180 AND 180
    )
);

-- 6. PARADA_EQUIPAMIENTO (Atributo multivaluado de PARADA_TRANSPORTE)
CREATE TABLE parada_equipamiento (
    codigo_terminal VARCHAR(30) NOT NULL,
    equipamiento VARCHAR(50) NOT NULL,

    CONSTRAINT pk_parada_equipamiento PRIMARY KEY (codigo_terminal, equipamiento),
    CONSTRAINT fk_equipamiento_parada FOREIGN KEY (codigo_terminal)
        REFERENCES parada_transporte (codigo_terminal)
        ON UPDATE CASCADE ON DELETE CASCADE,
    -- R20: Dominio de equipamiento
    CONSTRAINT ck_parada_equipamiento_dom CHECK (
        equipamiento IN (
            'techo',
            'iluminación_nocturna',
            'punto_venta_taquilla',
            'vigilancia',
            'estacionamiento_transferencia',
            'módulo_bicicletas'
        )
    )
);

-- 7. ADYACENTE (Relación M:N entre PARADA_TRANSPORTE y VÍA)
CREATE TABLE adyacente (
    codigo_terminal VARCHAR(30) NOT NULL,
    id_via INT NOT NULL,

    CONSTRAINT pk_adyacente PRIMARY KEY (codigo_terminal, id_via),
    CONSTRAINT fk_adyacente_parada FOREIGN KEY (codigo_terminal)
        REFERENCES parada_transporte (codigo_terminal)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_adyacente_via FOREIGN KEY (id_via)
        REFERENCES via (id_via)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 8. RUTA_TURÍSTICA (Entidad fuerte con FK a MUNICIPIO)
CREATE TABLE ruta_turistica (
    id_ruta SERIAL,
    nombre_ruta VARCHAR(150) NOT NULL,
    tipo_ruta VARCHAR(20) NOT NULL,
    nombre_estado_origen VARCHAR(100) NOT NULL,
    nombre_municipio_origen VARCHAR(100) NOT NULL,
    nivel_dificultad VARCHAR(40) NOT NULL,
    mejor_horario_inicio TIME NOT NULL,
    duracion_estimada INT NOT NULL, -- Expresada en minutos

    CONSTRAINT pk_ruta_turistica PRIMARY KEY (id_ruta),
    -- R11: Nombre único por municipio y estado de origen
    CONSTRAINT uq_ruta_nombre_origen UNIQUE (
        nombre_ruta, nombre_estado_origen, nombre_municipio_origen
    ),
    -- R12: Dominio de tipo_ruta
    CONSTRAINT ck_ruta_tipo CHECK (tipo_ruta IN ('fija', 'dinamica')),
    CONSTRAINT ck_ruta_dificultad CHECK (
        nivel_dificultad IN ('facil', 'medio', 'dificil')
    ),
    CONSTRAINT ck_ruta_duracion CHECK (duracion_estimada > 0)
);

-- 9. DETALLE_RUTA_PARADA (Entidad débil de RUTA_TURÍSTICA)
CREATE TABLE detalle_ruta_parada (
    id_ruta INT NOT NULL,
    numero_secuencia INT NOT NULL,
    id_hito INT NOT NULL,
    codigo_terminal VARCHAR(30) NULL,

    CONSTRAINT pk_detalle_ruta_parada PRIMARY KEY (id_ruta, numero_secuencia),
    CONSTRAINT fk_detalle_ruta FOREIGN KEY (id_ruta)
        REFERENCES ruta_turistica (id_ruta)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_parada FOREIGN KEY (codigo_terminal)
        REFERENCES parada_transporte (codigo_terminal)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_detalle_secuencia CHECK (numero_secuencia > 0)
);

-- 10. CERCANA_A (Relación M:N entre HITO y PARADA_TRANSPORTE)
CREATE TABLE cercana_a (
    id_hito INT NOT NULL,
    codigo_terminal VARCHAR(30) NOT NULL,

    CONSTRAINT pk_cercana_a PRIMARY KEY (id_hito, codigo_terminal),
    CONSTRAINT fk_cercana_parada FOREIGN KEY (codigo_terminal)
        REFERENCES parada_transporte (codigo_terminal)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- 11. ACCEDE_POR (Relación M:N entre HITO y TRAMO)
CREATE TABLE accede_por (
    id_hito INT NOT NULL,
    id_via INT NOT NULL,
    id_tramo INT NOT NULL,

    CONSTRAINT pk_accede_por PRIMARY KEY (id_hito, id_via, id_tramo),
    CONSTRAINT fk_accede_tramo FOREIGN KEY (id_via, id_tramo)
        REFERENCES tramo (id_via, id_tramo)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- ============================================================================
-- TRIGGERS DIFERIDOS (R14, R15, R16 y Participación Total de Ruta)
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_validar_via_tiene_tramo() RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM via WHERE id_via = NEW.id_via) AND
       NOT EXISTS (SELECT 1 FROM tramo WHERE id_via = NEW.id_via) THEN
        RAISE EXCEPTION 'R15: La vía % debe tener al menos un tramo asociado.', NEW.id_via;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_r15_via_tramo
AFTER INSERT ON via
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_via_tiene_tramo();

CREATE OR REPLACE FUNCTION fn_validar_parada_vias() RETURNS TRIGGER AS $$
DECLARE
    v_cod VARCHAR(30);
    v_estado VARCHAR(30);
BEGIN
    v_cod := COALESCE(NEW.codigo_terminal, OLD.codigo_terminal);
    SELECT estado_disponibilidad INTO v_estado
    FROM parada_transporte WHERE codigo_terminal = v_cod;

    IF FOUND THEN
        IF NOT EXISTS (SELECT 1 FROM adyacente WHERE codigo_terminal = v_cod) THEN
            RAISE EXCEPTION 'R14: La parada % debe estar asociada a al menos una vía.', v_cod;
        END IF;

        IF v_estado = 'activa' AND NOT EXISTS (
            SELECT 1
            FROM adyacente a
            JOIN via v ON v.id_via = a.id_via
            WHERE a.codigo_terminal = v_cod AND v.estado_via <> 'cierre_total'
        ) THEN
            RAISE EXCEPTION 'R16: La parada activa % requiere al menos una vía sin cierre total.', v_cod;
        END IF;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_r14_r16_parada
AFTER INSERT OR UPDATE OF estado_disponibilidad ON parada_transporte
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_parada_vias();

CREATE CONSTRAINT TRIGGER trg_r14_r16_adyacente
AFTER DELETE ON adyacente
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_parada_vias();

CREATE OR REPLACE FUNCTION fn_validar_ruta_tiene_detalle() RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM ruta_turistica WHERE id_ruta = NEW.id_ruta) AND
       NOT EXISTS (SELECT 1 FROM detalle_ruta_parada WHERE id_ruta = NEW.id_ruta) THEN
        RAISE EXCEPTION 'La ruta turística % debe tener al menos una parada/hito en detalle.', NEW.id_ruta;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_ruta_participacion_total
AFTER INSERT ON ruta_turistica
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_ruta_tiene_detalle();

-- INTEGRACIÓN MÓDULO B -> MÓDULO A (Claves Foráneas)

-- 1. Enlace RUTA_TURISTICA -> MUNICIPIO
ALTER TABLE ruta_turistica
    ADD CONSTRAINT fk_ruta_municipio_origen
    FOREIGN KEY (nombre_estado_origen, nombre_municipio_origen)
    REFERENCES municipio (nombre_estado, nombre_municipio)
    ON UPDATE CASCADE ON DELETE RESTRICT;

-- 2. Enlace DETALLE_RUTA_PARADA -> HITO
ALTER TABLE detalle_ruta_parada
    ADD COLUMN nombre_estado VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_municipio VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_parroquia VARCHAR(100) NOT NULL,
    ADD CONSTRAINT fk_detalle_hito
        FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- 3. Enlace CERCANA_A -> HITO
ALTER TABLE cercana_a
    DROP CONSTRAINT pk_cercana_a,
    ADD COLUMN nombre_estado VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_municipio VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_parroquia VARCHAR(100) NOT NULL,
    ADD CONSTRAINT pk_cercana_a PRIMARY KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito, codigo_terminal
    ),
    ADD CONSTRAINT fk_cercana_hito
        FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE CASCADE;

-- 4. Enlace ACCEDE_POR -> HITO
ALTER TABLE accede_por
    DROP CONSTRAINT pk_accede_por,
    ADD COLUMN nombre_estado VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_municipio VARCHAR(100) NOT NULL,
    ADD COLUMN nombre_parroquia VARCHAR(100) NOT NULL,
    ADD CONSTRAINT pk_accede_por PRIMARY KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito, id_via, id_tramo
    ),
    ADD CONSTRAINT fk_accede_hito
        FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE CASCADE;





-- Modulo C: Juan Sánchez


-- VISITANTES, GUÍAS, RECORRIDOS, CREDENCIALES DIGITALES Y RESEÑAS

-- 1. VISITANTE
CREATE TABLE visitante (
    tipo_doc TEXT NOT NULL,
    numero_doc TEXT NOT NULL,
    nombres TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    contrasena_visitante TEXT NOT NULL,
    pais_origen TEXT,
    idioma_nativo TEXT,
    grupo_sanguineo TEXT,
    necesidad_accesibilidad TEXT,
    telefono_emergencia TEXT,

    CONSTRAINT pk_visitante PRIMARY KEY (tipo_doc, numero_doc),
    CONSTRAINT ck_visitante_tipo_doc CHECK (tipo_doc IN ('cédula', 'pasaporte'))
);

-- 2. GUÍA_BAQUIANO
CREATE TABLE guia_baquiano (
    numero_rtn TEXT NOT NULL,
    codigo_licencia TEXT NOT NULL,
    contrasena_guia TEXT NOT NULL,
    acreditacion_oficial TEXT,
    anios_trayectoria INT,
    zona_geografica TEXT,
    tarifa_horario_servicio DECIMAL(12, 2),

    CONSTRAINT pk_guia_baquiano PRIMARY KEY (numero_rtn, codigo_licencia),
    CONSTRAINT ck_guia_trayectoria CHECK (anios_trayectoria >= 0),
    CONSTRAINT ck_guia_tarifa CHECK (tarifa_horario_servicio > 0)
);

-- 3. GUÍA_IDIOMA
CREATE TABLE guia_idioma (
    numero_rtn TEXT NOT NULL,
    codigo_licencia TEXT NOT NULL,
    idioma TEXT NOT NULL,

    CONSTRAINT pk_guia_idioma PRIMARY KEY (numero_rtn, codigo_licencia, idioma)
);

-- 4. GUÍA_ESPECIALIDAD
CREATE TABLE guia_especialidad (
    numero_rtn TEXT NOT NULL,
    codigo_licencia TEXT NOT NULL,
    especialidad_tematica TEXT NOT NULL,

    CONSTRAINT pk_guia_especialidad
        PRIMARY KEY (numero_rtn, codigo_licencia, especialidad_tematica)
);

-- 5. ADSCRITO
CREATE TABLE adscrito (
    numero_rtn TEXT NOT NULL,
    codigo_licencia TEXT NOT NULL,
    id_ruta INT NOT NULL,

    CONSTRAINT pk_adscrito PRIMARY KEY (numero_rtn, codigo_licencia, id_ruta)
);

-- 6. VISITA_HITO
CREATE TABLE visita_hito (
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,
    tipo_doc TEXT NOT NULL,
    numero_doc TEXT NOT NULL,
    fecha_hora TIMESTAMPTZ NOT NULL,

    CONSTRAINT pk_visita_hito PRIMARY KEY (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
        tipo_doc, numero_doc, fecha_hora
    )
);

-- 7. RECORRIDO
CREATE TABLE recorrido (
    id_ruta INT NOT NULL,
    tipo_doc TEXT NOT NULL,
    numero_doc TEXT NOT NULL,
    fecha_inicio_rec TIMESTAMPTZ NOT NULL,
    numero_rtn_guia TEXT,
    codigo_licencia_guia TEXT,
    fecha_fin_rec TIMESTAMPTZ,
    completado BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_recorrido
        PRIMARY KEY (id_ruta, tipo_doc, numero_doc, fecha_inicio_rec),
    CONSTRAINT ck_recorrido_fechas CHECK (
        fecha_fin_rec IS NULL OR fecha_fin_rec > fecha_inicio_rec
    ),
    CONSTRAINT ck_recorrido_completado CHECK (
        NOT completado OR fecha_fin_rec IS NOT NULL
    )
);

-- 8. CREDENCIAL_DIGITAL
CREATE TABLE credencial_digital (
    codigo_verificacion TEXT NOT NULL,
    estado_pase TEXT NOT NULL DEFAULT 'emitido',
    fecha_hora_program TIMESTAMPTZ NOT NULL,
    monto_abonado DECIMAL(12, 2) NOT NULL,
    cantidad_benef INT NOT NULL,
    fecha_hora_canje TIMESTAMPTZ,
    tipo_doc TEXT NOT NULL,
    numero_doc TEXT NOT NULL,
    nombre_estado VARCHAR(100) NOT NULL,
    nombre_municipio VARCHAR(100) NOT NULL,
    nombre_parroquia VARCHAR(100) NOT NULL,
    id_hito INT NOT NULL,
    rif_comercio_valida TEXT,
    razon_social_comercio_valida TEXT,
    numero_rtn_guia_valida TEXT,
    codigo_licencia_guia_valida TEXT,

    CONSTRAINT pk_credencial_digital PRIMARY KEY (codigo_verificacion),
    CONSTRAINT ck_credencial_estado CHECK (
        estado_pase IN ('emitido', 'canjeado', 'cancelado', 'vencido')
    ),
    CONSTRAINT ck_credencial_monto CHECK (monto_abonado >= 0),
    CONSTRAINT ck_credencial_beneficiarios CHECK (cantidad_benef >= 1),
    CONSTRAINT ck_credencial_fecha_canje CHECK (
        (estado_pase = 'canjeado') = (fecha_hora_canje IS NOT NULL)
    ),
    CONSTRAINT ck_credencial_comercio_completo CHECK (
        (rif_comercio_valida IS NULL) = (razon_social_comercio_valida IS NULL)
    ),
    CONSTRAINT ck_credencial_guia_completo CHECK (
        (numero_rtn_guia_valida IS NULL) = (codigo_licencia_guia_valida IS NULL)
    ),
    CONSTRAINT ck_credencial_validador_al_canjear CHECK (
        estado_pase <> 'canjeado'
        OR ((rif_comercio_valida IS NOT NULL) <> (numero_rtn_guia_valida IS NOT NULL))
    )
);

-- 9. EVALUACIÓN_EXPERIENCIA
CREATE TABLE evaluacion_experiencia (
    codigo_resena TEXT NOT NULL,
    tipo_doc_autor TEXT NOT NULL,
    numero_doc_autor TEXT NOT NULL,
    nombre_estado_visita VARCHAR(100),
    nombre_municipio_visita VARCHAR(100),
    nombre_parroquia_visita VARCHAR(100),
    id_hito_visita INT,
    tipo_doc_visita TEXT,
    numero_doc_visita TEXT,
    fecha_hora_visita TIMESTAMPTZ,
    id_ruta_rec INT,
    fecha_inicio_rec TIMESTAMPTZ,
    calificacion_estrellas SMALLINT NOT NULL,
    indice_seg_percibida SMALLINT NOT NULL,
    fecha_emision TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    opinion_textual TEXT NOT NULL,
    verif_recorrido_efectivo BOOLEAN NOT NULL,

    CONSTRAINT pk_evaluacion_experiencia PRIMARY KEY (codigo_resena),

    -- Una visita o un recorrido admite como máximo una reseña.
    CONSTRAINT uq_evaluacion_visita UNIQUE (
        nombre_estado_visita, nombre_municipio_visita, nombre_parroquia_visita,
        id_hito_visita, tipo_doc_visita, numero_doc_visita, fecha_hora_visita
    ),
    CONSTRAINT uq_evaluacion_recorrido UNIQUE (
        id_ruta_rec, tipo_doc_autor, numero_doc_autor, fecha_inicio_rec
    ),
    CONSTRAINT ck_evaluacion_estrellas CHECK (calificacion_estrellas BETWEEN 1 AND 5),
    CONSTRAINT ck_evaluacion_seguridad CHECK (indice_seg_percibida BETWEEN 1 AND 5),
    CONSTRAINT ck_evaluacion_verificada CHECK (verif_recorrido_efectivo),

    -- Cada reseña referencia exactamente una visita o un recorrido.
    CONSTRAINT ck_evaluacion_visita_o_recorrido CHECK (
        (
            nombre_estado_visita IS NOT NULL
            AND nombre_municipio_visita IS NOT NULL
            AND nombre_parroquia_visita IS NOT NULL
            AND id_hito_visita IS NOT NULL
            AND tipo_doc_visita IS NOT NULL
            AND numero_doc_visita IS NOT NULL
            AND fecha_hora_visita IS NOT NULL
            AND id_ruta_rec IS NULL
            AND fecha_inicio_rec IS NULL
        )
        OR
        (
            nombre_estado_visita IS NULL
            AND nombre_municipio_visita IS NULL
            AND nombre_parroquia_visita IS NULL
            AND id_hito_visita IS NULL
            AND tipo_doc_visita IS NULL
            AND numero_doc_visita IS NULL
            AND fecha_hora_visita IS NULL
            AND id_ruta_rec IS NOT NULL
            AND fecha_inicio_rec IS NOT NULL
        )
    )
);

-- CLAVES FORÁNEAS

ALTER TABLE guia_idioma
    ADD CONSTRAINT fk_guia_idioma_guia
    FOREIGN KEY (numero_rtn, codigo_licencia)
    REFERENCES guia_baquiano (numero_rtn, codigo_licencia);

ALTER TABLE guia_especialidad
    ADD CONSTRAINT fk_guia_especialidad_guia
    FOREIGN KEY (numero_rtn, codigo_licencia)
    REFERENCES guia_baquiano (numero_rtn, codigo_licencia);

ALTER TABLE adscrito
    ADD CONSTRAINT fk_adscrito_guia
    FOREIGN KEY (numero_rtn, codigo_licencia)
    REFERENCES guia_baquiano (numero_rtn, codigo_licencia);

ALTER TABLE adscrito
    ADD CONSTRAINT fk_adscrito_ruta
    FOREIGN KEY (id_ruta)
    REFERENCES ruta_turistica (id_ruta);

ALTER TABLE visita_hito
    ADD CONSTRAINT fk_visita_hito_visitante
    FOREIGN KEY (tipo_doc, numero_doc)
    REFERENCES visitante (tipo_doc, numero_doc);

ALTER TABLE visita_hito
    ADD CONSTRAINT fk_visita_hito_hito
    FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
    REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito);

ALTER TABLE recorrido
    ADD CONSTRAINT fk_recorrido_ruta
    FOREIGN KEY (id_ruta)
    REFERENCES ruta_turistica (id_ruta);

ALTER TABLE recorrido
    ADD CONSTRAINT fk_recorrido_guia
    FOREIGN KEY (numero_rtn_guia, codigo_licencia_guia)
    REFERENCES guia_baquiano (numero_rtn, codigo_licencia)
    MATCH FULL;

ALTER TABLE recorrido
    ADD CONSTRAINT fk_recorrido_visitante
    FOREIGN KEY (tipo_doc, numero_doc)
    REFERENCES visitante (tipo_doc, numero_doc);

ALTER TABLE credencial_digital
    ADD CONSTRAINT fk_credencial_visitante
    FOREIGN KEY (tipo_doc, numero_doc)
    REFERENCES visitante (tipo_doc, numero_doc);

ALTER TABLE credencial_digital
    ADD CONSTRAINT fk_credencial_hito
    FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
    REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito);

ALTER TABLE credencial_digital
    ADD CONSTRAINT fk_credencial_guia_validador
    FOREIGN KEY (numero_rtn_guia_valida, codigo_licencia_guia_valida)
    REFERENCES guia_baquiano (numero_rtn, codigo_licencia)
    MATCH FULL;

ALTER TABLE evaluacion_experiencia
    ADD CONSTRAINT fk_evaluacion_visita
    FOREIGN KEY (
        nombre_estado_visita, nombre_municipio_visita, nombre_parroquia_visita,
        id_hito_visita, tipo_doc_visita, numero_doc_visita, fecha_hora_visita
    )
    REFERENCES visita_hito (
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
        tipo_doc, numero_doc, fecha_hora
    )
    MATCH FULL;

ALTER TABLE evaluacion_experiencia
    ADD CONSTRAINT fk_evaluacion_recorrido
    FOREIGN KEY (id_ruta_rec, tipo_doc_autor, numero_doc_autor, fecha_inicio_rec)
    REFERENCES recorrido (id_ruta, tipo_doc, numero_doc, fecha_inicio_rec);

ALTER TABLE evaluacion_experiencia
    ADD CONSTRAINT fk_evaluacion_autor
    FOREIGN KEY (tipo_doc_autor, numero_doc_autor)
    REFERENCES visitante (tipo_doc, numero_doc);

ALTER TABLE evaluacion_experiencia
    ADD CONSTRAINT ck_evaluacion_autor_visita CHECK (
        id_hito_visita IS NULL
        OR (tipo_doc_autor = tipo_doc_visita AND numero_doc_autor = numero_doc_visita)
    );

-- VERIFICACIÓN DE VISITA O RECORRIDO ANTES DE PUBLICAR UNA RESEÑA

CREATE OR REPLACE FUNCTION fn_validar_evaluacion_experiencia()
RETURNS TRIGGER AS $$
DECLARE
    v_ahora TIMESTAMPTZ := clock_timestamp();
BEGIN
    IF NEW.id_hito_visita IS NOT NULL THEN
        PERFORM 1
        FROM visita_hito
        WHERE nombre_estado = NEW.nombre_estado_visita
          AND nombre_municipio = NEW.nombre_municipio_visita
          AND nombre_parroquia = NEW.nombre_parroquia_visita
          AND id_hito = NEW.id_hito_visita
          AND tipo_doc = NEW.tipo_doc_autor
          AND numero_doc = NEW.numero_doc_autor
          AND fecha_hora = NEW.fecha_hora_visita
          AND fecha_hora <= v_ahora
        FOR SHARE;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'La reseña requiere una visita ya realizada por su autor.';
        END IF;
    ELSE
        PERFORM 1
        FROM recorrido
        WHERE id_ruta = NEW.id_ruta_rec
          AND tipo_doc = NEW.tipo_doc_autor
          AND numero_doc = NEW.numero_doc_autor
          AND fecha_inicio_rec = NEW.fecha_inicio_rec
          AND completado
          AND fecha_fin_rec <= v_ahora
        FOR SHARE;

        IF NOT FOUND THEN
            RAISE EXCEPTION 'La reseña requiere un recorrido completado por su autor.';
        END IF;
    END IF;

    NEW.verif_recorrido_efectivo := TRUE;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_validar_evaluacion_experiencia
BEFORE INSERT OR UPDATE ON evaluacion_experiencia
FOR EACH ROW EXECUTE FUNCTION fn_validar_evaluacion_experiencia();

-- CANJE ÚNICO DE CREDENCIAL DIGITAL

CREATE OR REPLACE FUNCTION fn_controlar_canje_credencial()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'DELETE' THEN
        IF OLD.estado_pase = 'canjeado' THEN
            RAISE EXCEPTION 'Una credencial canjeada debe conservarse.';
        END IF;
        RETURN OLD;
    END IF;

    IF TG_OP = 'INSERT' THEN
        IF NEW.estado_pase = 'canjeado' THEN
            RAISE EXCEPTION 'La credencial debe emitirse antes de canjearse.';
        END IF;
        RETURN NEW;
    END IF;

    IF OLD.estado_pase = 'canjeado' THEN
        RAISE EXCEPTION 'Una credencial canjeada no puede modificarse.';
    END IF;

    IF NEW.estado_pase = 'canjeado' THEN
        IF OLD.estado_pase <> 'emitido' THEN
            RAISE EXCEPTION 'Solo se puede canjear una credencial emitida.';
        END IF;

        IF NOT EXISTS (
            SELECT 1
            FROM pg_catalog.pg_trigger
            WHERE tgrelid = TG_RELID
              AND tgname = 'trg_validar_horario_credencial'
              AND tgenabled IN ('O', 'A')
        ) THEN
            RAISE EXCEPTION 'El canje requiere integrar la validación de horario de HITO.';
        END IF;

        NEW.fecha_hora_canje := clock_timestamp();
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_controlar_canje_credencial
BEFORE INSERT OR UPDATE OR DELETE ON credencial_digital
FOR EACH ROW EXECUTE FUNCTION fn_controlar_canje_credencial();

CREATE OR REPLACE FUNCTION fn_canjear_credencial(
    p_codigo_verificacion TEXT,
    p_rif_comercio TEXT,
    p_razon_social_comercio TEXT,
    p_numero_rtn_guia TEXT,
    p_codigo_licencia_guia TEXT
)
RETURNS TIMESTAMPTZ AS $$
DECLARE
    v_fecha_hora_canje TIMESTAMPTZ;
BEGIN
    UPDATE credencial_digital
    SET estado_pase = 'canjeado',
        rif_comercio_valida = p_rif_comercio,
        razon_social_comercio_valida = p_razon_social_comercio,
        numero_rtn_guia_valida = p_numero_rtn_guia,
        codigo_licencia_guia_valida = p_codigo_licencia_guia
    WHERE codigo_verificacion = p_codigo_verificacion
      AND estado_pase = 'emitido'
    RETURNING fecha_hora_canje INTO v_fecha_hora_canje;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'La credencial no existe o ya no está emitida.';
    END IF;

    RETURN v_fecha_hora_canje;
END;
$$ LANGUAGE plpgsql;

-- VALIDACIÓN DE HORARIO DEL HITO

CREATE OR REPLACE FUNCTION fn_validar_horario_credencial()
RETURNS TRIGGER AS $$
DECLARE
    v_libre_acceso BOOLEAN;
    v_apertura TIME;
    v_cierre TIME;
    v_programada TIMESTAMP;
    v_canje TIMESTAMP;
    v_validar_programacion BOOLEAN := TRUE;
BEGIN
    IF TG_OP = 'UPDATE' THEN
        v_validar_programacion :=
            ROW(NEW.nombre_estado, NEW.nombre_municipio, NEW.nombre_parroquia, NEW.id_hito)
            IS DISTINCT FROM
            ROW(OLD.nombre_estado, OLD.nombre_municipio, OLD.nombre_parroquia, OLD.id_hito)
            OR NEW.fecha_hora_program IS DISTINCT FROM OLD.fecha_hora_program;

        IF NOT v_validar_programacion AND NEW.estado_pase <> 'canjeado' THEN
            RETURN NEW;
        END IF;
    END IF;

    SELECT libre_acceso, hora_apertura, hora_cierre
    INTO v_libre_acceso, v_apertura, v_cierre
    FROM hito
    WHERE nombre_estado = NEW.nombre_estado
      AND nombre_municipio = NEW.nombre_municipio
      AND nombre_parroquia = NEW.nombre_parroquia
      AND id_hito = NEW.id_hito
    FOR SHARE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El hito de la credencial no existe.';
    END IF;

    v_programada := NEW.fecha_hora_program AT TIME ZONE 'America/Caracas';

    IF v_validar_programacion AND v_libre_acceso IS DISTINCT FROM TRUE AND (
        v_apertura IS NULL
        OR v_cierre IS NULL
        OR v_programada::TIME < v_apertura
        OR v_programada::TIME >= v_cierre
    ) THEN
        RAISE EXCEPTION 'La visita programada está fuera del horario del hito.';
    END IF;

    IF NEW.estado_pase = 'canjeado' THEN
        v_canje := NEW.fecha_hora_canje AT TIME ZONE 'America/Caracas';

        IF v_canje::DATE <> v_programada::DATE THEN
            RAISE EXCEPTION 'El canje debe ocurrir en la fecha programada.';
        END IF;

        IF v_libre_acceso IS DISTINCT FROM TRUE AND (
            v_apertura IS NULL
            OR v_cierre IS NULL
            OR v_canje::TIME < v_apertura
            OR v_canje::TIME >= v_cierre
        ) THEN
            RAISE EXCEPTION 'El canje está fuera del horario del hito.';
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- PostgreSQL ejecuta estos triggers en orden alfabético.
CREATE TRIGGER trg_validar_horario_credencial
BEFORE INSERT OR UPDATE ON credencial_digital
FOR EACH ROW EXECUTE FUNCTION fn_validar_horario_credencial();


-- MÓDULO D: Marco Di Mare
-- COMERCIOS ALIADOS, INSTITUCIONES PÚBLICAS, EXPERIENCIAS PROMOCIONALES


-- ----------------------------------------------------------------------------
-- 1. SUPERTIPO: USUARIO_JURIDICO (Jerarquía ISA Total y Disjunta - Rest. 30)
-- ----------------------------------------------------------------------------
CREATE TABLE usuario_juridico (
    rif             TEXT NOT NULL,
    contrasenia_uj  TEXT NOT NULL,

    CONSTRAINT pk_usuario_juridico PRIMARY KEY (rif),
    CONSTRAINT ck_uj_rif_formato CHECK (
        rif ~ '^[JVEGPC]-[0-9]{8}-[0-9]$'
    )
);

-- ----------------------------------------------------------------------------
-- 2. SUBTIPO A: COMERCIO_ALIADO (Hereda rif de USUARIO_JURIDICO)
-- ----------------------------------------------------------------------------
CREATE TABLE comercio_aliado (
    rif                      TEXT         NOT NULL,
    razon_social             TEXT         NOT NULL,
    categoria_comercial      VARCHAR(80)  NOT NULL,
    aforo_personas           INT          NOT NULL,
    numero_permiso_sanitario VARCHAR(50)  NOT NULL,
    hora_apertura_com        TIME         NOT NULL,
    hora_cierre_com          TIME         NOT NULL,
    cuenta_bancaria_inst     CHAR(20)     NOT NULL,

    CONSTRAINT pk_comercio_aliado PRIMARY KEY (rif),
    CONSTRAINT uq_comercio_razon_social UNIQUE (razon_social),
    -- Clave candidata compuesta requerida por las FK de experiencia_promocional y credencial_digital
    CONSTRAINT uq_comercio_rif_razon UNIQUE (rif, razon_social),
    CONSTRAINT fk_comercio_usuario_juridico FOREIGN KEY (rif)
        REFERENCES usuario_juridico (rif)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_comercio_categoria CHECK (
        categoria_comercial IN (
            'gastronomico', 'sanitario', 'alquiler_equipos',
            'artesanal', 'hospedaje', 'otro'
        )
    ),
    CONSTRAINT ck_comercio_aforo CHECK (aforo_personas > 0),
    -- Restricción 28: Atributos simples de apertura y cierre
    CONSTRAINT ck_comercio_horario CHECK (hora_apertura_com < hora_cierre_com),
    CONSTRAINT ck_comercio_cuenta_bancaria CHECK (
        cuenta_bancaria_inst ~ '^[0-9]{20}$'
    )
);

-- ----------------------------------------------------------------------------
-- 3. SUBTIPO B: INSTITUCION_ENTE_PUBLICO (Hereda rif de USUARIO_JURIDICO)
-- ----------------------------------------------------------------------------
CREATE TABLE institucion_ente_publico (
    rif                     TEXT         NOT NULL,
    denom_oficial           TEXT         NOT NULL,
    nivel_territorial_comp  VARCHAR(30)  NOT NULL,
    nombre_func_enlace      VARCHAR(150) NOT NULL,
    decreto_adscrip_patrim  VARCHAR(150) NOT NULL,

    CONSTRAINT pk_institucion_ente_publico PRIMARY KEY (rif),
    CONSTRAINT uq_institucion_denom_oficial UNIQUE (denom_oficial),
    -- Clave candidata compuesta requerida por las FK de reporte_incidencia
    CONSTRAINT uq_institucion_rif_denom UNIQUE (rif, denom_oficial),
    CONSTRAINT fk_institucion_usuario_juridico FOREIGN KEY (rif)
        REFERENCES usuario_juridico (rif)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_institucion_rif_formato CHECK (
        rif ~ '^[GJ]-[0-9]{8}-[0-9]$'
    ),
    CONSTRAINT ck_institucion_nivel_territorial CHECK (
        nivel_territorial_comp IN ('nacional', 'estadal', 'municipal', 'parroquial')
    )
);

-- ----------------------------------------------------------------------------
-- 4. EXPERIENCIA_PROMOCIONAL (Vinculada a Módulo B, Módulo C y Comercio Aliado)
-- ----------------------------------------------------------------------------
CREATE TABLE experiencia_promocional (
    titulo                    TEXT           NOT NULL,
    fecha_activacion          DATE           NOT NULL,
    fecha_vencimiento         DATE           NOT NULL,
    descripcion               TEXT           NOT NULL,
    precio_total              NUMERIC(12, 2) NOT NULL,
    cupo_maximo               INT            NOT NULL,
    porcentaje_descuento      NUMERIC(5, 2)  NOT NULL,
    codigo_promocional        VARCHAR(40)    NULL,
    estado                    VARCHAR(20)    NOT NULL DEFAULT 'activa',
    fecha_ultima_modificacion TIMESTAMPTZ    NULL,

    -- Claves foráneas
    rif_comercio              TEXT           NOT NULL,
    razon_social_comercio     TEXT           NOT NULL,
    id_ruta                   INT            NOT NULL,
    numero_rtn_guia           TEXT           NOT NULL,
    codigo_licencia_guia      TEXT           NOT NULL,

    CONSTRAINT pk_experiencia_promocional PRIMARY KEY (titulo, fecha_activacion),
    CONSTRAINT uq_experiencia_codigo_promocional UNIQUE (codigo_promocional),
    CONSTRAINT ck_experiencia_fechas CHECK (fecha_vencimiento > fecha_activacion),
    CONSTRAINT ck_experiencia_precio CHECK (precio_total >= 0),
    CONSTRAINT ck_experiencia_cupo CHECK (cupo_maximo >= 1),
    CONSTRAINT ck_experiencia_descuento CHECK (
        porcentaje_descuento >= 0 AND porcentaje_descuento <= 100
    ),
    CONSTRAINT ck_experiencia_estado CHECK (estado IN ('activa', 'inactiva')),

    CONSTRAINT fk_exp_comercio_aliado FOREIGN KEY (rif_comercio, razon_social_comercio)
        REFERENCES comercio_aliado (rif, razon_social)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_exp_ruta_turistica FOREIGN KEY (id_ruta)
        REFERENCES ruta_turistica (id_ruta)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_exp_guia_baquiano FOREIGN KEY (numero_rtn_guia, codigo_licencia_guia)
        REFERENCES guia_baquiano (numero_rtn, codigo_licencia)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------------
-- 5. EXPERIENCIA_PROMOCIONAL_HITO (Tabla puente M:N con HITO del Módulo A)
-- ----------------------------------------------------------------------------
CREATE TABLE experiencia_promocional_hito (
    titulo_experiencia  TEXT         NOT NULL,
    fecha_activacion    DATE         NOT NULL,
    nombre_estado       VARCHAR(100) NOT NULL,
    nombre_municipio    VARCHAR(100) NOT NULL,
    nombre_parroquia    VARCHAR(100) NOT NULL,
    id_hito             INT          NOT NULL,

    CONSTRAINT pk_experiencia_promocional_hito PRIMARY KEY (
        titulo_experiencia, fecha_activacion,
        nombre_estado, nombre_municipio, nombre_parroquia, id_hito
    ),
    CONSTRAINT fk_eph_experiencia FOREIGN KEY (titulo_experiencia, fecha_activacion)
        REFERENCES experiencia_promocional (titulo, fecha_activacion)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_eph_hito FOREIGN KEY (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------------
-- 6. REPORTE_INCIDENCIA (Integrado con Módulos A, B, C e Institución Pública)
-- ----------------------------------------------------------------------------
CREATE TABLE reporte_incidencia (
    numero_reporte          SERIAL,
    nivel_severidad         VARCHAR(20)  NOT NULL,
    fecha_hora_deteccion    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_estimada_solucion TIMESTAMPTZ  NOT NULL,
    narrativa_evento        TEXT         NOT NULL,
    estado_reporte          VARCHAR(20)  NOT NULL DEFAULT 'preliminar',
    motivo_prorroga         TEXT         NULL,
    fecha_hora_validacion   TIMESTAMPTZ  NULL,
    fecha_cierre            TIMESTAMPTZ  NULL,

    -- Objeto afectado (exclusivamente un TRAMO del Módulo B o un HITO del Módulo A)
    id_via                  INT          NULL,
    id_tramo                INT          NULL,
    nombre_estado_hito      VARCHAR(100) NULL,
    nombre_municipio_hito   VARCHAR(100) NULL,
    nombre_parroquia_hito   VARCHAR(100) NULL,
    id_hito                 INT          NULL,

    -- Actor reportante (exclusivamente VISITANTE, GUIA_BAQUIANO o INSTITUCION_ENTE_PUBLICO)
    tipo_doc_visitante      TEXT         NULL,
    numero_doc_visitante    TEXT         NULL,
    numero_rtn_guia         TEXT         NULL,
    codigo_licencia_guia    TEXT         NULL,
    rif_inst_reporta        TEXT         NULL,
    denom_inst_reporta      TEXT         NULL,

    -- Autoridad institucional que valida/confirma y cierra el reporte (Restricciones 13 y 14)
    rif_inst_valida         TEXT         NULL,
    denom_inst_valida       TEXT         NULL,

    CONSTRAINT pk_reporte_incidencia PRIMARY KEY (numero_reporte),
    CONSTRAINT ck_incidencia_severidad CHECK (
        nivel_severidad IN ('bajo', 'medio', 'critico')
    ),
    CONSTRAINT ck_incidencia_estado CHECK (
        estado_reporte IN ('preliminar', 'activo', 'resuelto')
    ),
    CONSTRAINT ck_incidencia_fechas CHECK (
        fecha_estimada_solucion > fecha_hora_deteccion
    ),
    -- Restricción 27: Orden cronológico detección <= validación <= cierre
    CONSTRAINT ck_incidencia_orden_temporal CHECK (
        (fecha_hora_validacion IS NULL OR fecha_hora_validacion >= fecha_hora_deteccion)
        AND
        (fecha_cierre IS NULL OR (
            fecha_hora_validacion IS NOT NULL
            AND fecha_cierre >= fecha_hora_validacion
            AND fecha_cierre >= fecha_hora_deteccion
        ))
    ),
    CONSTRAINT ck_incidencia_cierre CHECK (
        (estado_reporte = 'resuelto' AND fecha_cierre IS NOT NULL)
        OR
        (estado_reporte <> 'resuelto' AND fecha_cierre IS NULL)
    ),
    CONSTRAINT ck_incidencia_hito_o_tramo CHECK (
        (
            id_via IS NOT NULL AND id_tramo IS NOT NULL
            AND nombre_estado_hito IS NULL AND nombre_municipio_hito IS NULL
            AND nombre_parroquia_hito IS NULL AND id_hito IS NULL
        )
        OR
        (
            id_via IS NULL AND id_tramo IS NULL
            AND nombre_estado_hito IS NOT NULL AND nombre_municipio_hito IS NOT NULL
            AND nombre_parroquia_hito IS NOT NULL AND id_hito IS NOT NULL
        )
    ),
    CONSTRAINT ck_incidencia_un_solo_reportante CHECK (
        (
            (tipo_doc_visitante IS NOT NULL AND numero_doc_visitante IS NOT NULL)::INT +
            (numero_rtn_guia IS NOT NULL AND codigo_licencia_guia IS NOT NULL)::INT +
            (rif_inst_reporta IS NOT NULL AND denom_inst_reporta IS NOT NULL)::INT
        ) = 1
        AND (tipo_doc_visitante IS NULL) = (numero_doc_visitante IS NULL)
        AND (numero_rtn_guia IS NULL) = (codigo_licencia_guia IS NULL)
        AND (rif_inst_reporta IS NULL) = (denom_inst_reporta IS NULL)
    ),
    CONSTRAINT ck_incidencia_validador_completo CHECK (
        (rif_inst_valida IS NULL) = (denom_inst_valida IS NULL)
    ),
    CONSTRAINT ck_incidencia_requiere_validacion CHECK (
        estado_reporte = 'preliminar'
        OR (rif_inst_valida IS NOT NULL AND fecha_hora_validacion IS NOT NULL)
    ),

    -- Claves foráneas hacia Módulos A, B, C y D
    CONSTRAINT fk_incidencia_tramo FOREIGN KEY (id_via, id_tramo)
        REFERENCES tramo (id_via, id_tramo)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_hito FOREIGN KEY (
        nombre_estado_hito, nombre_municipio_hito, nombre_parroquia_hito, id_hito
    )
        REFERENCES hito (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_visitante FOREIGN KEY (tipo_doc_visitante, numero_doc_visitante)
        REFERENCES visitante (tipo_doc, numero_doc)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_guia FOREIGN KEY (numero_rtn_guia, codigo_licencia_guia)
        REFERENCES guia_baquiano (numero_rtn, codigo_licencia)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_inst_reporta FOREIGN KEY (rif_inst_reporta, denom_inst_reporta)
        REFERENCES institucion_ente_publico (rif, denom_oficial)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_inst_valida FOREIGN KEY (rif_inst_valida, denom_inst_valida)
        REFERENCES institucion_ente_publico (rif, denom_oficial)
        MATCH FULL ON UPDATE CASCADE ON DELETE RESTRICT
);

-- ----------------------------------------------------------------------------
-- 7. INTEGRACIÓN CON MÓDULO C (FK pendiente en CREDENCIAL_DIGITAL)
-- ----------------------------------------------------------------------------
ALTER TABLE credencial_digital
    ADD CONSTRAINT fk_credencial_comercio_validador
        FOREIGN KEY (rif_comercio_valida, razon_social_comercio_valida)
        REFERENCES comercio_aliado (rif, razon_social)
        MATCH FULL
        ON UPDATE CASCADE
        ON DELETE RESTRICT;

-- ============================================================================
-- 8. FUNCIONES Y TRIGGERS DE INTEGRIDAD DEL MÓDULO D
-- ============================================================================

-- 8.1 Partición Disjunta de USUARIO_JURIDICO (Restricción 30)
CREATE OR REPLACE FUNCTION fn_validar_disjuntividad_uj()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_TABLE_NAME = 'comercio_aliado' THEN
        IF EXISTS (SELECT 1 FROM institucion_ente_publico WHERE rif = NEW.rif) THEN
            RAISE EXCEPTION 'Restricción 30: El RIF % ya está registrado como Institución Pública.', NEW.rif;
        END IF;
    ELSIF TG_TABLE_NAME = 'institucion_ente_publico' THEN
        IF EXISTS (SELECT 1 FROM comercio_aliado WHERE rif = NEW.rif) THEN
            RAISE EXCEPTION 'Restricción 30: El RIF % ya está registrado como Comercio Aliado.', NEW.rif;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_uj_disjunto_comercio
BEFORE INSERT OR UPDATE OF rif ON comercio_aliado
FOR EACH ROW EXECUTE FUNCTION fn_validar_disjuntividad_uj();

CREATE TRIGGER trg_uj_disjunto_institucion
BEFORE INSERT OR UPDATE OF rif ON institucion_ente_publico
FOR EACH ROW EXECUTE FUNCTION fn_validar_disjuntividad_uj();

-- 8.2 Participación Total Diferida de USUARIO_JURIDICO (Restricción 30)
CREATE OR REPLACE FUNCTION fn_validar_totalidad_uj()
RETURNS TRIGGER AS $$
DECLARE
    v_rif TEXT;
BEGIN
    v_rif := COALESCE(NEW.rif, OLD.rif);

    IF EXISTS (SELECT 1 FROM usuario_juridico WHERE rif = v_rif)
       AND NOT EXISTS (SELECT 1 FROM comercio_aliado WHERE rif = v_rif)
       AND NOT EXISTS (SELECT 1 FROM institucion_ente_publico WHERE rif = v_rif) THEN
        RAISE EXCEPTION 'Restricción 30: Todo Usuario Jurídico (%) debe especializarse como Comercio Aliado o Institución Pública.', v_rif;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_uj_totalidad_ins
AFTER INSERT ON usuario_juridico
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_totalidad_uj();

CREATE CONSTRAINT TRIGGER trg_uj_totalidad_del_comercio
AFTER DELETE ON comercio_aliado
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_totalidad_uj();

CREATE CONSTRAINT TRIGGER trg_uj_totalidad_del_institucion
AFTER DELETE ON institucion_ente_publico
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_totalidad_uj();

-- 8.3 Participación Total Mínima de EXPERIENCIA_PROMOCIONAL en HITO (mín = 1)
CREATE OR REPLACE FUNCTION fn_validar_experiencia_min_hitos()
RETURNS TRIGGER AS $$
DECLARE
    v_titulo TEXT;
    v_fecha  DATE;
BEGIN
    v_titulo := COALESCE(NEW.titulo_experiencia, OLD.titulo_experiencia);
    v_fecha  := COALESCE(NEW.fecha_activacion, OLD.fecha_activacion);

    IF EXISTS (
        SELECT 1 FROM experiencia_promocional
        WHERE titulo = v_titulo AND fecha_activacion = v_fecha
    ) AND NOT EXISTS (
        SELECT 1 FROM experiencia_promocional_hito
        WHERE titulo_experiencia = v_titulo AND fecha_activacion = v_fecha
    ) THEN
        RAISE EXCEPTION 'Toda experiencia promocional (%, %) debe incluir al menos un hito.', v_titulo, v_fecha;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_experiencia_min_hitos_ins
AFTER INSERT ON experiencia_promocional
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_experiencia_min_hitos();

CREATE CONSTRAINT TRIGGER trg_experiencia_min_hitos_del
AFTER DELETE ON experiencia_promocional_hito
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_experiencia_min_hitos();

-- 8.4 Inmutabilidad del código promocional original (HU-PROM-003)
CREATE OR REPLACE FUNCTION fn_proteger_codigo_promocional()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.codigo_promocional IS DISTINCT FROM NEW.codigo_promocional THEN
        RAISE EXCEPTION 'HU-PROM-003: No se permite modificar el código promocional original de una experiencia.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_proteger_codigo_promocional
BEFORE UPDATE OF codigo_promocional ON experiencia_promocional
FOR EACH ROW EXECUTE FUNCTION fn_proteger_codigo_promocional();

-- 8.5 Activación inmediata de reportes emitidos por Instituciones Públicas (Restricción 25)
CREATE OR REPLACE FUNCTION fn_validar_incidencia_institucional()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.rif_inst_reporta IS NOT NULL THEN
        NEW.estado_reporte        := 'activo';
        NEW.rif_inst_valida       := NEW.rif_inst_reporta;
        NEW.denom_inst_valida     := NEW.denom_inst_reporta;
        NEW.fecha_hora_validacion := NEW.fecha_hora_deteccion;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_incidencia_institucional
BEFORE INSERT ON reporte_incidencia
FOR EACH ROW EXECUTE FUNCTION fn_validar_incidencia_institucional();

-- 8.6 Prohibición de retorno a estado preliminar (Restricción 26)
CREATE OR REPLACE FUNCTION fn_proteger_inmutabilidad_incidencia()
RETURNS TRIGGER AS $$
BEGIN
    IF OLD.estado_reporte <> 'preliminar' AND NEW.estado_reporte = 'preliminar' THEN
        RAISE EXCEPTION 'Restricción 26: Un reporte confirmado o resuelto no puede volver a estado preliminar.';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_proteger_incidencia
BEFORE UPDATE ON reporte_incidencia
FOR EACH ROW EXECUTE FUNCTION fn_proteger_inmutabilidad_incidencia();

-- 8.7 Cierre automático de incidencias activas cuya fecha estimada venció sin prórroga (Regla 15)
CREATE OR REPLACE FUNCTION fn_cerrar_incidencias_vencidas()
RETURNS INT AS $$
DECLARE
    v_cerradas INT;
BEGIN
    UPDATE reporte_incidencia
    SET estado_reporte = 'resuelto',
        fecha_cierre   = CURRENT_TIMESTAMP
    WHERE estado_reporte = 'activo'
      AND fecha_estimada_solucion <= CURRENT_TIMESTAMP;

    GET DIAGNOSTICS v_cerradas = ROW_COUNT;
    RETURN v_cerradas;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- 9. ROLES Y PRIVILEGIOS DE SEGURIDAD SOBRE EL MÓDULO D
-- ============================================================================
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rol_visitante') THEN
        CREATE ROLE rol_visitante NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rol_guia_baquiano') THEN
        CREATE ROLE rol_guia_baquiano NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rol_comercio_aliado') THEN
        CREATE ROLE rol_comercio_aliado NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rol_institucion_publica') THEN
        CREATE ROLE rol_institucion_publica NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'rol_admin_sistema') THEN
        CREATE ROLE rol_admin_sistema NOLOGIN;
    END IF;
END $$;

-- Visitantes y Guías: consultan catálogo e incidencias y emiten reportes preliminares
GRANT SELECT ON usuario_juridico, comercio_aliado, institucion_ente_publico,
                experiencia_promocional, experiencia_promocional_hito, reporte_incidencia
TO rol_visitante, rol_guia_baquiano;

GRANT INSERT ON reporte_incidencia TO rol_visitante, rol_guia_baquiano;
GRANT USAGE, SELECT ON SEQUENCE reporte_incidencia_numero_reporte_seq TO rol_visitante, rol_guia_baquiano;

-- Comercios Aliados: gestionan su perfil ISA y sus experiencias promocionales
GRANT SELECT, INSERT, UPDATE ON usuario_juridico, comercio_aliado TO rol_comercio_aliado;
GRANT SELECT ON institucion_ente_publico, reporte_incidencia TO rol_comercio_aliado;
GRANT SELECT, INSERT, UPDATE ON experiencia_promocional TO rol_comercio_aliado;
GRANT SELECT, INSERT, DELETE ON experiencia_promocional_hito TO rol_comercio_aliado;

-- Instituciones / Entes Públicos: gestionan su perfil ISA y validan, prorrogan y cierran incidencias
GRANT SELECT, INSERT, UPDATE ON usuario_juridico, institucion_ente_publico TO rol_institucion_publica;
GRANT SELECT ON comercio_aliado, experiencia_promocional, experiencia_promocional_hito TO rol_institucion_publica;
GRANT SELECT, INSERT, UPDATE ON reporte_incidencia TO rol_institucion_publica;
GRANT USAGE, SELECT ON SEQUENCE reporte_incidencia_numero_reporte_seq TO rol_institucion_publica;

-- Administrador del Sistema: control total sobre el Módulo D
GRANT ALL PRIVILEGES ON usuario_juridico, comercio_aliado, institucion_ente_publico,
                       experiencia_promocional, experiencia_promocional_hito, reporte_incidencia
TO rol_admin_sistema;
GRANT ALL PRIVILEGES ON SEQUENCE reporte_incidencia_numero_reporte_seq TO rol_admin_sistema;

COMMIT;