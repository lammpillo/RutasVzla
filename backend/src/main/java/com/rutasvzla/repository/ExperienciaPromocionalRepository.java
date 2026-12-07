package com.rutasvzla.repository;

import com.rutasvzla.model.ExperienciaPromocional;
import com.rutasvzla.model.ExperienciaPromocionalId;
import com.rutasvzla.service.ExperienciaPromocionalService.ReporteRendimientoPromocionDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExperienciaPromocionalRepository extends JpaRepository<ExperienciaPromocional, ExperienciaPromocionalId> {

    boolean existsByCodigoPromocional(String codigoPromocional);

    Optional<ExperienciaPromocional> findByCodigoPromocional(String codigoPromocional);

    // HU-PROM-002: Catálogo de promociones activas y vigentes en la fecha consultada
    @Query("""
        SELECT e FROM ExperienciaPromocional e
        WHERE e.estado = 'activa'
          AND :fecha BETWEEN e.id.fechaActivacion AND e.fechaVencimiento
        ORDER BY e.fechaVencimiento ASC
    """)
    List<ExperienciaPromocional> findVigentesEnFecha(@Param("fecha") LocalDate fecha);

    // HU-PROM-002: Filtrado por hito específico
    @Query("""
        SELECT DISTINCT e FROM ExperienciaPromocional e
        JOIN e.hitosIncluidos h
        WHERE e.estado = 'activa'
          AND :fecha BETWEEN e.id.fechaActivacion AND e.fechaVencimiento
          AND h.id.nombreEstado = :estado
          AND h.id.nombreMunicipio = :municipio
          AND h.id.nombreParroquia = :parroquia
          AND h.id.idHito = :idHito
    """)
    List<ExperienciaPromocional> findVigentesPorHito(
        @Param("fecha") LocalDate fecha,
        @Param("estado") String nombreEstado,
        @Param("municipio") String nombreMunicipio,
        @Param("parroquia") String nombreParroquia,
        @Param("idHito") Integer idHito
    );

    // Consulta directa sobre credencial_digital (Módulo C) para calcular cupos canjeados
    @Query(value = """
        SELECT COALESCE(SUM(cd.cantidad_benef), 0)::INT
        FROM credencial_digital cd
        JOIN experiencia_promocional e
            ON cd.rif_comercio_valida = e.rif_comercio
           AND cd.razon_social_comercio_valida = e.razon_social_comercio
        JOIN experiencia_promocional_hito eph
            ON e.titulo = eph.titulo_experiencia
           AND e.fecha_activacion = eph.fecha_activacion
           AND cd.nombre_estado = eph.nombre_estado
           AND cd.nombre_municipio = eph.nombre_municipio
           AND cd.nombre_parroquia = eph.nombre_parroquia
           AND cd.id_hito = eph.id_hito
        WHERE e.titulo = :titulo
          AND e.fecha_activacion = :fechaActivacion
          AND cd.estado_pase = 'canjeado'
    """, nativeQuery = true)
    int contarCuposCanjeadosPorExperiencia(
        @Param("titulo") String titulo,
        @Param("fechaActivacion") LocalDate fechaActivacion
    );

    // Validaciones referenciales directas sobre tablas de Módulos A, B y C
    @Query(value = "SELECT EXISTS(SELECT 1 FROM ruta_turistica WHERE id_ruta = :idRuta)", nativeQuery = true)
    boolean existsRutaTuristica(@Param("idRuta") Integer idRuta);

    @Query(value = """
        SELECT EXISTS(
            SELECT 1 FROM guia_baquiano
            WHERE numero_rtn = :rtn AND codigo_licencia = :licencia
        )
    """, nativeQuery = true)
    boolean existsGuiaBaquiano(@Param("rtn") String numeroRtn, @Param("licencia") String codigoLicencia);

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

    // HU-RPT-004 (Módulo D): Reporte de rendimiento comercial para Jaspersoft
    @Query(value = """
        SELECT
            e.titulo AS tituloPromocion,
            h.nombre_hito AS hitoAsociado,
            e.cupo_maximo AS cupoMaximo,
            COALESCE(SUM(cd.cantidad_benef), 0)::INT AS cuposCanjeados,
            ROUND(e.precio_total * (1 - (e.porcentaje_descuento / 100.0)), 2) AS precioOferta,
            ROUND((COALESCE(SUM(cd.cantidad_benef), 0)::DECIMAL / e.cupo_maximo) * 100, 2) AS porcentajeAgotamiento
        FROM experiencia_promocional e
        JOIN experiencia_promocional_hito eph
            ON e.titulo = eph.titulo_experiencia
           AND e.fecha_activacion = eph.fecha_activacion
        JOIN hito h
            ON eph.nombre_estado = h.nombre_estado
           AND eph.nombre_municipio = h.nombre_municipio
           AND eph.nombre_parroquia = h.nombre_parroquia
           AND eph.id_hito = h.id_hito
        LEFT JOIN credencial_digital cd
            ON cd.nombre_estado = h.nombre_estado
           AND cd.nombre_municipio = h.nombre_municipio
           AND cd.nombre_parroquia = h.nombre_parroquia
           AND cd.id_hito = h.id_hito
           AND cd.rif_comercio_valida = e.rif_comercio
           AND cd.razon_social_comercio_valida = e.razon_social_comercio
           AND cd.estado_pase = 'canjeado'
        WHERE e.rif_comercio = :rif
        GROUP BY e.titulo, e.fecha_activacion, h.nombre_hito, e.cupo_maximo, e.precio_total, e.porcentaje_descuento
        ORDER BY porcentajeAgotamiento DESC
    """, nativeQuery = true)
    List<ReporteRendimientoPromocionDTO> obtenerMetricasRendimientoPorComercio(@Param("rif") String rifComercio);
}