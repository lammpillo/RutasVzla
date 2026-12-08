
-- ============================================================================
-- 1. MÓDULO D (Parte 1: Operaciones que dependen de Módulos A, B, C y UJ)
-- ============================================================================
BEGIN;

DELETE FROM reporte_incidencia;
DELETE FROM experiencia_promocional_hito;
DELETE FROM experiencia_promocional;

COMMIT;

-- Modulo C: Juan Sanchez
-- Limpieza de los datos ficticios de la carga de prueba.
-- Ejecutar antes de eliminar los hitos y las rutas.

BEGIN;

DELETE FROM evaluacion_experiencia
WHERE codigo_resena IN ('DEMO-C-RES-V001', 'DEMO-C-RES-R001')
  AND tipo_doc_autor = 'pasaporte'
  AND numero_doc_autor = 'DEMO-C-V001';

-- El trigger cancela la transaccion si este pase ya fue canjeado.
DELETE FROM credencial_digital
WHERE codigo_verificacion = 'DEMO-C-PASE001'
  AND tipo_doc = 'pasaporte'
  AND numero_doc = 'DEMO-C-V001';

DELETE FROM adscrito AS a
USING recorrido AS r
WHERE a.id_ruta = r.id_ruta
  AND (a.numero_rtn, a.codigo_licencia) = ('DEMO-C-RTN001', 'DEMO-C-LIC001')
  AND (r.numero_rtn_guia, r.codigo_licencia_guia) = (a.numero_rtn, a.codigo_licencia)
  AND r.tipo_doc = 'pasaporte'
  AND r.numero_doc = 'DEMO-C-V001'
  AND r.fecha_inicio_rec = TIMESTAMPTZ '2025-11-15 10:00:00-04';

DELETE FROM recorrido
WHERE tipo_doc = 'pasaporte'
  AND numero_doc = 'DEMO-C-V001'
  AND (numero_rtn_guia, codigo_licencia_guia) = ('DEMO-C-RTN001', 'DEMO-C-LIC001')
  AND fecha_inicio_rec = TIMESTAMPTZ '2025-11-15 10:00:00-04';

DELETE FROM visita_hito
WHERE tipo_doc = 'pasaporte'
  AND numero_doc = 'DEMO-C-V001'
  AND (nombre_estado, nombre_municipio, nombre_parroquia, id_hito)
      = ('Distrito Capital', 'Libertador', 'Catedral', 1)
  AND fecha_hora = TIMESTAMPTZ '2025-11-15 09:30:00-04';

DELETE FROM guia_idioma
WHERE (numero_rtn, codigo_licencia) = ('DEMO-C-RTN001', 'DEMO-C-LIC001')
  AND idioma IN ('Espanol', 'Ingles');

DELETE FROM guia_especialidad
WHERE (numero_rtn, codigo_licencia) = ('DEMO-C-RTN001', 'DEMO-C-LIC001')
  AND especialidad_tematica IN ('Patrimonio historico', 'Circuitos urbanos');

DELETE FROM guia_baquiano
WHERE (numero_rtn, codigo_licencia) = ('DEMO-C-RTN001', 'DEMO-C-LIC001');

DELETE FROM visitante
WHERE (tipo_doc, numero_doc) = ('pasaporte', 'DEMO-C-V001');

COMMIT;

--Modulo D parte2: comercio aliado, institucion ente publico y usuario juridico
DELETE FROM comercio_aliado;
DELETE FROM institucion_ente_publico;
DELETE FROM usuario_juridico;

SELECT setval(pg_get_serial_sequence('reporte_incidencia', 'numero_reporte'), 1, false);

COMMIT;


/*


-- Vaciado completo del modulo C. Solo para una base de pruebas desechable.

BEGIN;

DELETE FROM evaluacion_experiencia;
DELETE FROM credencial_digital;
DELETE FROM adscrito;
DELETE FROM recorrido;
DELETE FROM visita_hito;
DELETE FROM guia_idioma;
DELETE FROM guia_especialidad;
DELETE FROM guia_baquiano;
DELETE FROM visitante;

COMMIT;


*/



--Modulo B: Luis Morales


-- Ejecutar DESPUÉS de eliminar los datos del Módulo C (adscrito, recorrido)
-- y ANTES de eliminar los datos del Módulo A (hito, municipio).

BEGIN;

-- 1. Tablas puente que conectan con HITO, TRAMO y PARADA_TRANSPORTE
DELETE FROM accede_por;
DELETE FROM cercana_a;

-- 2. Entidad débil de RUTA_TURÍSTICA (también referencia a HITO y PARADA_TRANSPORTE)
DELETE FROM detalle_ruta_parada;

-- 3. Entidad fuerte RUTA_TURÍSTICA (referencia a MUNICIPIO)
DELETE FROM ruta_turistica;

-- 4. Relaciones y atributos multivaluados de PARADA_TRANSPORTE
-- (adyacente debe borrarse antes que via por ON DELETE RESTRICT;
--  el trigger diferido R14 se valida al COMMIT cuando parada_transporte ya está vacía)
DELETE FROM adyacente;
DELETE FROM parada_equipamiento;

-- 5. Entidad fuerte PARADA_TRANSPORTE
DELETE FROM parada_transporte;

-- 6. Relaciones y entidades débiles de la red vial (TRAMO y VÍA)
DELETE FROM conecta;
DELETE FROM tramo;
DELETE FROM via_modo_recorrido;

-- 7. Entidad fuerte VÍA
DELETE FROM via;

-- 8. Reiniciar secuencias SERIAL a 1 para futuras pruebas de INSERT
SELECT setval(pg_get_serial_sequence('via', 'id_via'), 1, false);
SELECT setval(pg_get_serial_sequence('ruta_turistica', 'id_ruta'), 1, false);

COMMIT;

-- Modulo A: Darwin Marcano
DELETE FROM punto_anclaje;
DELETE FROM actividad_cultural;
DELETE FROM clasificado_en;
DELETE FROM hito;
DELETE FROM categoria;
DELETE FROM parroquia;
DELETE FROM municipio;
DELETE FROM estado;

