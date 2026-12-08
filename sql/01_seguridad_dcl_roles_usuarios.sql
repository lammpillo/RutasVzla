-- ============================================================================
-- SCRIPT 01: SEGURIDAD A NIVEL DE POSTGRESQL (DCL - ROLES Y PRIVILEGIOS)
-- Proyecto: RutasVzla
-- Orden recomendado de ejecución:
--   1) DROP.sql (opcional, para reiniciar desde cero)
--   2) CREATE y ALTER.sql
--   3) INSERT.sql
--   4) sql/01_seguridad_dcl_roles_usuarios.sql
--   5) sql/02_vistas_y_auditoria.sql
-- ============================================================================

-- 1. LIMPIEZA PREVENTIVA SEGURA (idempotente en pgAdmin y Supabase)
DO $$
DECLARE
    r TEXT;
BEGIN
    FOREACH r IN ARRAY ARRAY['app_rutas_admin', 'app_rutas_lector', 'rol_rutas_admin', 'rol_rutas_operador', 'rol_rutas_lector']
    LOOP
        IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = r) THEN
            EXECUTE format('DROP OWNED BY %I CASCADE', r);
        END IF;
    END LOOP;
END $$;

DROP USER IF EXISTS app_rutas_admin;
DROP USER IF EXISTS app_rutas_lector;
DROP ROLE IF EXISTS rol_rutas_admin;
DROP ROLE IF EXISTS rol_rutas_operador;
DROP ROLE IF EXISTS rol_rutas_lector;

-- 2. CREACIÓN DE ROLES DE NEGOCIO (NOLOGIN: agrupan permisos, no inician sesión)
CREATE ROLE rol_rutas_lector NOLOGIN;
CREATE ROLE rol_rutas_operador NOLOGIN;
CREATE ROLE rol_rutas_admin NOLOGIN;

-- 3. OTORGAMIENTO DE PRIVILEGIOS GRANULARES (DCL - GRANT)

-- A) ROL LECTOR: Solo permiso de lectura (SELECT) sobre catálogos y datos públicos
GRANT USAGE ON SCHEMA public TO rol_rutas_lector;

GRANT SELECT ON 
    estado, municipio, parroquia, categoria, hito, via, tramo, 
    parada_transporte, ruta_turistica, detalle_ruta_parada, 
    actividad_cultural, punto_anclaje, experiencia_promocional, 
    experiencia_promocional_hito
TO rol_rutas_lector;

-- B) ROL OPERADOR: Hereda lectura + operaciones transaccionales (sin DELETE en catálogos)
GRANT rol_rutas_lector TO rol_rutas_operador;

GRANT SELECT ON 
    visitante, guia_baquiano, usuario_juridico, comercio_aliado, 
    institucion_ente_publico, visita_hito, recorrido, credencial_digital, 
    evaluacion_experiencia, reporte_incidencia, adscrito
TO rol_rutas_operador;

GRANT INSERT, UPDATE ON 
    visitante, guia_baquiano, visita_hito, recorrido, 
    credencial_digital, evaluacion_experiencia, reporte_incidencia,
    experiencia_promocional, experiencia_promocional_hito
TO rol_rutas_operador;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO rol_rutas_operador;

-- C) ROL ADMIN DE APLICACIÓN: Hereda operador + CRUD completo en tablas del dominio
GRANT rol_rutas_operador TO rol_rutas_admin;

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO rol_rutas_admin;
GRANT USAGE, SELECT, UPDATE ON ALL SEQUENCES IN SCHEMA public TO rol_rutas_admin;

-- Permiso para ejecutar funciones almacenadas (como canje de credenciales)
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO rol_rutas_operador, rol_rutas_admin;

-- 4. CREACIÓN DE USUARIOS CON LOGIN (Los que usará Spring Boot en lugar de 'postgres')
CREATE USER app_rutas_admin WITH LOGIN PASSWORD 'RutasVzla_Admin_2026!';
CREATE USER app_rutas_lector WITH LOGIN PASSWORD 'RutasVzla_Lector_2026!';

-- 5. ASIGNACIÓN DE ROLES A LOS USUARIOS
GRANT rol_rutas_admin TO app_rutas_admin;
GRANT rol_rutas_lector TO app_rutas_lector;

-- GRANT SELECT, INSERT ON auditoria_bd TO rol_rutas_admin;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO rol_rutas_admin;
-- GRANT SELECT ON vw_visitantes_publico, vw_guias_publico, vw_comercios_publico TO rol_rutas_lector, rol_rutas_admin;