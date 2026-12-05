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

-- 8. PUNTO_ANCLAJE (Entidad débil de HITO para Visor AR - HU-VA-001)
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

CREATE CONSTRAINT TRIGGER trg_hito_participacion_categoria_ins
AFTER INSERT ON hito
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_hito_tiene_categoria();

CREATE CONSTRAINT TRIGGER trg_hito_participacion_categoria_del
AFTER DELETE ON clasificado_en
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION fn_validar_hito_tiene_categoria();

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



-- Modulo D: Marco Di Mare


