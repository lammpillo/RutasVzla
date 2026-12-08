-- ============================================================================
-- DROP.SQL - Eliminación total del esquema RutasVzla
-- ----------------------------------------------------------------------------
-- Elimina en orden inverso a las dependencias: primero las tablas, luego las
-- funciones/triggers (los triggers caen con sus tablas) y finalmente los roles.
-- Usar CASCADE para no depender del orden exacto de las claves foráneas.
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. TABLAS (orden inverso al de creación, por seguridad)
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS reporte_incidencia CASCADE;
DROP TABLE IF EXISTS experiencia_promocional_hito CASCADE;
DROP TABLE IF EXISTS experiencia_promocional CASCADE;
DROP TABLE IF EXISTS institucion_ente_publico CASCADE;
DROP TABLE IF EXISTS comercio_aliado CASCADE;
DROP TABLE IF EXISTS usuario_juridico CASCADE;

DROP TABLE IF EXISTS evaluacion_experiencia CASCADE;
DROP TABLE IF EXISTS credencial_digital CASCADE;
DROP TABLE IF EXISTS recorrido CASCADE;
DROP TABLE IF EXISTS visita_hito CASCADE;
DROP TABLE IF EXISTS adscrito CASCADE;
DROP TABLE IF EXISTS guia_especialidad CASCADE;
DROP TABLE IF EXISTS guia_idioma CASCADE;
DROP TABLE IF EXISTS guia_baquiano CASCADE;
DROP TABLE IF EXISTS visitante CASCADE;

DROP TABLE IF EXISTS accede_por CASCADE;
DROP TABLE IF EXISTS cercana_a CASCADE;
DROP TABLE IF EXISTS detalle_ruta_parada CASCADE;
DROP TABLE IF EXISTS ruta_turistica CASCADE;
DROP TABLE IF EXISTS adyacente CASCADE;
DROP TABLE IF EXISTS parada_equipamiento CASCADE;
DROP TABLE IF EXISTS parada_transporte CASCADE;
DROP TABLE IF EXISTS conecta CASCADE;
DROP TABLE IF EXISTS tramo CASCADE;
DROP TABLE IF EXISTS via_modo_recorrido CASCADE;
DROP TABLE IF EXISTS via CASCADE;

DROP TABLE IF EXISTS punto_anclaje CASCADE;
DROP TABLE IF EXISTS actividad_cultural CASCADE;
DROP TABLE IF EXISTS clasificado_en CASCADE;
DROP TABLE IF EXISTS hito CASCADE;
DROP TABLE IF EXISTS categoria CASCADE;
DROP TABLE IF EXISTS parroquia CASCADE;
DROP TABLE IF EXISTS municipio CASCADE;
DROP TABLE IF EXISTS estado CASCADE;

-- ----------------------------------------------------------------------------
-- 2. FUNCIONES (se eliminan explícitamente por si quedaron sin dependencias)
-- ----------------------------------------------------------------------------
DROP FUNCTION IF EXISTS fn_cerrar_incidencias_vencidas() CASCADE;
DROP FUNCTION IF EXISTS fn_proteger_inmutabilidad_incidencia() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_incidencia_institucional() CASCADE;
DROP FUNCTION IF EXISTS fn_proteger_codigo_promocional() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_experiencia_min_hitos() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_totalidad_uj() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_disjuntividad_uj() CASCADE;

DROP FUNCTION IF EXISTS fn_validar_horario_credencial() CASCADE;
DROP FUNCTION IF EXISTS fn_canjear_credencial(text, text, text, text, text) CASCADE;
DROP FUNCTION IF EXISTS fn_controlar_canje_credencial() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_evaluacion_experiencia() CASCADE;

DROP FUNCTION IF EXISTS fn_validar_ruta_tiene_detalle() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_parada_vias() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_via_tiene_tramo() CASCADE;

DROP FUNCTION IF EXISTS fn_actualizar_fecha_estado_hito() CASCADE;
DROP FUNCTION IF EXISTS fn_validar_hito_tiene_categoria() CASCADE;

-- ----------------------------------------------------------------------------
-- 3. USUARIOS Y ROLES (los usuarios primero: tienen los roles asignados)
--    Nombres reales definidos en sql/01_seguridad_dcl_roles_usuarios.sql
-- ----------------------------------------------------------------------------
DROP USER IF EXISTS app_rutas_admin;
DROP USER IF EXISTS app_rutas_lector;

DROP ROLE IF EXISTS rol_rutas_admin;
DROP ROLE IF EXISTS rol_rutas_operador;
DROP ROLE IF EXISTS rol_rutas_lector;

COMMIT;
