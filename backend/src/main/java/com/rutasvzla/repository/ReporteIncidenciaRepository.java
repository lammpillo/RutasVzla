package com.rutasvzla.repository;

import com.rutasvzla.model.ReporteIncidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface ReporteIncidenciaRepository extends JpaRepository<ReporteIncidencia, Integer> {

    // REQ-D-02 READ y Reporte Jaspersoft de incidencias activas por severidad
    @Query("""
        SELECT r FROM ReporteIncidencia r
        WHERE r.estadoReporte = 'activo'
          AND r.fechaEstimadaSolucion > :ahora
          AND (:severidad IS NULL OR r.nivelSeveridad = :severidad)
        ORDER BY
            CASE r.nivelSeveridad
                WHEN 'critico' THEN 1
                WHEN 'medio' THEN 2
                WHEN 'bajo' THEN 3
                ELSE 4
            END ASC,
            r.fechaHoraDeteccion DESC
    """)
    List<ReporteIncidencia> findActivasVigentesPorSeveridad(
        @Param("severidad") String severidad,
        @Param("ahora") OffsetDateTime ahora
    );

    List<ReporteIncidencia> findByEstadoReporteOrderByFechaHoraDeteccionAsc(String estadoReporte);

    // Validaciones referenciales directas sobre tablas de Módulos A, B y C
    @Query(value = "SELECT EXISTS(SELECT 1 FROM tramo WHERE id_via = :idVia AND id_tramo = :idTramo)", nativeQuery = true)
    boolean existsTramo(@Param("idVia") Integer idVia, @Param("idTramo") Integer idTramo);

    @Query(value = """
        SELECT EXISTS(
            SELECT 1 FROM hito
            WHERE nombre_estado = :estado
              AND nombre_municipio = :municipio
              AND nombre_parroquia = :parroquia
              AND id_hito = :idHito
        )
    """, nativeQuery = true)
    boolean existsHito(
        @Param("estado") String nombreEstado,
        @Param("municipio") String nombreMunicipio,
        @Param("parroquia") String nombreParroquia,
        @Param("idHito") Integer idHito
    );

    @Query(value = """
        SELECT EXISTS(
            SELECT 1 FROM visitante
            WHERE tipo_doc = :tipoDoc AND numero_doc = :numeroDoc
        )
    """, nativeQuery = true)
    boolean existsVisitante(@Param("tipoDoc") String tipoDoc, @Param("numeroDoc") String numeroDoc);

    @Query(value = """
        SELECT EXISTS(
            SELECT 1 FROM guia_baquiano
            WHERE numero_rtn = :rtn AND codigo_licencia = :licencia
        )
    """, nativeQuery = true)
    boolean existsGuiaBaquiano(@Param("rtn") String numeroRtn, @Param("licencia") String codigoLicencia);

    // HU-VA-004: Localiza guías con recorridos activos en rutas que pasan por un Hito afectado
    @Query(value = """
        SELECT DISTINCT CONCAT(rec.numero_rtn_guia, '-', rec.codigo_licencia_guia)
        FROM recorrido rec
        JOIN detalle_ruta_parada drp ON rec.id_ruta = drp.id_ruta
        WHERE rec.completado = FALSE
          AND rec.numero_rtn_guia IS NOT NULL
          AND drp.nombre_estado = :estado
          AND drp.nombre_municipio = :municipio
          AND drp.nombre_parroquia = :parroquia
          AND drp.id_hito = :idHito
    """, nativeQuery = true)
    List<String> findGuiasActivosPorHito(
        @Param("estado") String nombreEstado,
        @Param("municipio") String nombreMunicipio,
        @Param("parroquia") String nombreParroquia,
        @Param("idHito") Integer idHito
    );

    // HU-VA-004: Localiza guías con recorridos activos en rutas que atraviesan un Tramo afectado
    @Query(value = """
        SELECT DISTINCT CONCAT(rec.numero_rtn_guia, '-', rec.codigo_licencia_guia)
        FROM recorrido rec
        JOIN detalle_ruta_parada drp ON rec.id_ruta = drp.id_ruta
        JOIN accede_por ap
            ON drp.nombre_estado = ap.nombre_estado
           AND drp.nombre_municipio = ap.nombre_municipio
           AND drp.nombre_parroquia = ap.nombre_parroquia
           AND drp.id_hito = ap.id_hito
        WHERE rec.completado = FALSE
          AND rec.numero_rtn_guia IS NOT NULL
          AND ap.id_via = :idVia
          AND ap.id_tramo = :idTramo
    """, nativeQuery = true)
    List<String> findGuiasActivosPorTramo(
        @Param("idVia") Integer idVia,
        @Param("idTramo") Integer idTramo
    );
}