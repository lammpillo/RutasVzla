-- SCRIPT 02: VISTAS DE CONFIDENCIALIDAD Y AUDITORÍA (TRIGGERS)

-- PARTE A: VISTAS SQL
-- Ocultan columnas sensibles como contraseñas, teléfonos de emergencia y cuentas

CREATE OR REPLACE VIEW vw_visitantes_publico AS
SELECT 
    tipo_doc, 
    numero_doc, 
    nombres, 
    apellidos, 
    pais_origen, 
    idioma_nativo
FROM visitante;

CREATE OR REPLACE VIEW vw_guias_publico AS
SELECT 
    numero_rtn, 
    codigo_licencia, 
    acreditacion_oficial, 
    anios_trayectoria, 
    zona_geografica, 
    tarifa_horario_servicio
FROM guia_baquiano;

CREATE OR REPLACE VIEW vw_comercios_publico AS
SELECT 
    rif, 
    razon_social, 
    categoria_comercial, 
    aforo_personas, 
    hora_apertura_com, 
    hora_cierre_com
FROM comercio_aliado;

-- Otorgar lectura de las vistas seguras al rol lector
GRANT SELECT ON vw_visitantes_publico, vw_guias_publico, vw_comercios_publico TO rol_rutas_lector;


-- PARTE B: AUDITORÍA A NIVEL DE BASE DE DATOS (Audit Trail)

CREATE TABLE IF NOT EXISTS auditoria_bd (
    id_auditoria BIGSERIAL PRIMARY KEY,
    fecha_hora TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario_bd NAME NOT NULL DEFAULT CURRENT_USER,
    tabla_afectada TEXT NOT NULL,
    operacion VARCHAR(10) NOT NULL,
    datos_anteriores JSONB,
    datos_nuevos JSONB
);

-- Blindar la bitácora: nadie puede modificar ni borrar registros de auditoría
REVOKE UPDATE, DELETE, TRUNCATE ON auditoria_bd FROM PUBLIC, rol_rutas_admin, rol_rutas_operador, rol_rutas_lector;
GRANT INSERT, SELECT ON auditoria_bd TO rol_rutas_admin, rol_rutas_operador;
GRANT USAGE, SELECT ON SEQUENCE auditoria_bd_id_auditoria_seq TO rol_rutas_admin, rol_rutas_operador;

-- Función Trigger genérica de auditoría
CREATE OR REPLACE FUNCTION fn_registrar_auditoria() RETURNS TRIGGER AS $$
BEGIN
    IF (TG_OP = 'DELETE') THEN
        INSERT INTO auditoria_bd (tabla_afectada, operacion, datos_anteriores)
        VALUES (TG_TABLE_NAME, TG_OP, row_to_json(OLD)::jsonb);
        RETURN OLD;
    ELSIF (TG_OP = 'UPDATE') THEN
        INSERT INTO auditoria_bd (tabla_afectada, operacion, datos_anteriores, datos_nuevos)
        VALUES (TG_TABLE_NAME, TG_OP, row_to_json(OLD)::jsonb, row_to_json(NEW)::jsonb);
        RETURN NEW;
    ELSIF (TG_OP = 'INSERT') THEN
        INSERT INTO auditoria_bd (tabla_afectada, operacion, datos_nuevos)
        VALUES (TG_TABLE_NAME, TG_OP, row_to_json(NEW)::jsonb);
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Limpieza preventiva de triggers por si se re-ejecuta
DROP TRIGGER IF EXISTS trg_audit_credencial ON credencial_digital;
DROP TRIGGER IF EXISTS trg_audit_incidencia ON reporte_incidencia;
DROP TRIGGER IF EXISTS trg_audit_experiencia ON experiencia_promocional;

-- Asociar triggers a tablas críticas del sistema
CREATE TRIGGER trg_audit_credencial
AFTER INSERT OR UPDATE OR DELETE ON credencial_digital
FOR EACH ROW EXECUTE FUNCTION fn_registrar_auditoria();

CREATE TRIGGER trg_audit_incidencia
AFTER INSERT OR UPDATE OR DELETE ON reporte_incidencia
FOR EACH ROW EXECUTE FUNCTION fn_registrar_auditoria();

CREATE TRIGGER trg_audit_experiencia
AFTER INSERT OR UPDATE OR DELETE ON experiencia_promocional
FOR EACH ROW EXECUTE FUNCTION fn_registrar_auditoria();