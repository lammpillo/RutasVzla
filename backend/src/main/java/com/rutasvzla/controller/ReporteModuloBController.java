package com.rutasvzla.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ReporteModuloBController {

    @PersistenceContext
    private EntityManager entityManager;

    // DTOs para Reporte 1: Actividad de Rutas y Recorridos
    public record KpisActividadDTO(
            int rutasAnalizadas,
            long totalVisitantes,
            String rutaMasTransitada,
            String rutaMenosTransitada) {
    }

    public record ItemActividadDTO(
            int ranking,
            int idRuta,
            String codigoRuta,
            String nombreRuta,
            String tipoRuta,
            String ubicacion,
            long totalVisitantes,
            long recorridosCompletados,
            int porcentajeBarra,
            String nivelAfluencia,
            String badgeClase) {
    }

    public record ReporteActividadResponse(
            KpisActividadDTO kpis,
            List<ItemActividadDTO> items) {
    }

    // DTOs para Reporte 2: Calificación Promedio por Ruta
    public record KpisCalificacionDTO(
            long totalResenas,
            int rutasBajoUmbral,
            String promedioSeguridad,
            String promedioEstrellas) {
    }

    public record ItemCalificacionDTO(
            int ranking,
            String codigoRuta,
            String nombreRuta,
            String tipoRuta,
            String nivelDificultad,
            long totalResenas,
            String promEstrellas,
            String estrellasVisual,
            String promSeguridad,
            String estadoSatisfaccion,
            String badgeClase) {
    }

    public record ReporteCalificacionResponse(
            KpisCalificacionDTO kpis,
            List<ItemCalificacionDTO> items) {
    }

    // 1. Endpoint: Reporte de Actividad de Rutas y Recorridos
    @GetMapping("/actividad-rutas")
    public ReporteActividadResponse reporteActividadRutas(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            @RequestParam(required = false) String nombreRuta) {

        StringBuilder joinCond = new StringBuilder(" ON r.id_ruta = rec.id_ruta ");
        Map<String, Object> params = new HashMap<>();

        if (fechaInicio != null && !fechaInicio.isBlank()) {
            joinCond.append(" AND DATE(rec.fecha_inicio_rec) >= :fechaInicio ");
            params.put("fechaInicio", LocalDate.parse(fechaInicio));
        }
        if (fechaFin != null && !fechaFin.isBlank()) {
            joinCond.append(" AND DATE(rec.fecha_inicio_rec) <= :fechaFin ");
            params.put("fechaFin", LocalDate.parse(fechaFin));
        }

        StringBuilder sql = new StringBuilder("""
                SELECT
                    r.id_ruta,
                    r.nombre_ruta,
                    r.tipo_ruta,
                    r.nombre_estado_origen,
                    r.nombre_municipio_origen,
                    COUNT(rec.numero_doc) AS total_visitantes,
                    COUNT(CASE WHEN rec.completado = TRUE THEN 1 END) AS recorridos_completados
                FROM ruta_turistica r
                LEFT JOIN recorrido rec
                """).append(joinCond).append(" WHERE 1=1 ");

        if (nombreRuta != null && !nombreRuta.isBlank()) {
            sql.append(" AND LOWER(r.nombre_ruta) LIKE LOWER(:nombreRuta) ");
            params.put("nombreRuta", "%" + nombreRuta.trim() + "%");
        }

        sql.append("""
                GROUP BY r.id_ruta, r.nombre_ruta, r.tipo_ruta, r.nombre_estado_origen, r.nombre_municipio_origen
                ORDER BY total_visitantes DESC, r.nombre_ruta ASC
                """);

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);

        List<?> rows = query.getResultList();
        long maxVisitantes = 0;
        long totalVisitantesGlobal = 0;

        for (Object row : rows) {
            Object[] r = (Object[]) row;
            long vis = ((Number) r[5]).longValue();
            if (vis > maxVisitantes)
                maxVisitantes = vis;
            totalVisitantesGlobal += vis;
        }

        List<ItemActividadDTO> items = new ArrayList<>();
        int posicion = 1;
        for (Object row : rows) {
            Object[] r = (Object[]) row;
            int idRuta = ((Number) r[0]).intValue();
            String nombre = (String) r[1];
            String tipo = ((String) r[2]).toUpperCase();
            String ubicacion = r[3] + " / " + r[4];
            long vis = ((Number) r[5]).longValue();
            long comp = ((Number) r[6]).longValue();
            int porcentajeBarra = (maxVisitantes > 0) ? (int) Math.round((vis * 100.0) / maxVisitantes) : 0;

            String nivelAfluencia;
            String badgeClase;
            if (vis == 0) {
                nivelAfluencia = "SIN AFLUENCIA";
                badgeClase = "badge-rojo";
            } else if (vis == maxVisitantes) {
                nivelAfluencia = "MÁS TRANSITADA";
                badgeClase = "badge-azul";
            } else {
                nivelAfluencia = "ACTIVA";
                badgeClase = "badge-ambar";
            }

            items.add(new ItemActividadDTO(
                    posicion++,
                    idRuta,
                    String.format("RUT-%03d", idRuta),
                    nombre,
                    tipo,
                    ubicacion,
                    vis,
                    comp,
                    porcentajeBarra,
                    nivelAfluencia,
                    badgeClase));
        }

        String rutaMasTransitada = items.isEmpty() ? "N/A" : items.get(0).nombreRuta();
        String rutaMenosTransitada = items.isEmpty() ? "N/A" : items.get(items.size() - 1).nombreRuta();

        KpisActividadDTO kpis = new KpisActividadDTO(
                items.size(),
                totalVisitantesGlobal,
                rutaMasTransitada,
                rutaMenosTransitada);

        return new ReporteActividadResponse(kpis, items);
    }

    // 2. Endpoint: Reporte de Calificación Promedio por Ruta
    @GetMapping("/calificacion-rutas")
    public ReporteCalificacionResponse reporteCalificacionRutas(
            @RequestParam(required = false) String tipoRuta,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {

        StringBuilder joinCond = new StringBuilder(" ON r.id_ruta = ev.id_ruta_rec ");
        Map<String, Object> params = new HashMap<>();

        if (fechaInicio != null && !fechaInicio.isBlank()) {
            joinCond.append(" AND DATE(ev.fecha_emision) >= :fechaInicio ");
            params.put("fechaInicio", LocalDate.parse(fechaInicio));
        }
        if (fechaFin != null && !fechaFin.isBlank()) {
            joinCond.append(" AND DATE(ev.fecha_emision) <= :fechaFin ");
            params.put("fechaFin", LocalDate.parse(fechaFin));
        }

        StringBuilder sql = new StringBuilder("""
                SELECT
                    r.id_ruta,
                    r.nombre_ruta,
                    r.tipo_ruta,
                    r.nivel_dificultad,
                    COUNT(ev.codigo_resena) AS total_resenas,
                    COALESCE(ROUND(AVG(ev.calificacion_estrellas), 2), 0) AS prom_estrellas,
                    COALESCE(ROUND(AVG(ev.indice_seg_percibida), 2), 0) AS prom_seguridad
                FROM ruta_turistica r
                LEFT JOIN evaluacion_experiencia ev
                """).append(joinCond).append(" WHERE 1=1 ");

        if (tipoRuta != null && !tipoRuta.isBlank() && !tipoRuta.equalsIgnoreCase("TODAS")) {
            sql.append(" AND r.tipo_ruta = :tipoRuta ");
            params.put("tipoRuta", tipoRuta.toLowerCase());
        }

        sql.append("""
                GROUP BY r.id_ruta, r.nombre_ruta, r.tipo_ruta, r.nivel_dificultad
                ORDER BY prom_estrellas DESC, prom_seguridad DESC, total_resenas DESC
                """);

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);

        List<?> rows = query.getResultList();
        List<ItemCalificacionDTO> items = new ArrayList<>();

        long totalResenasGlobal = 0;
        double sumaEstrellas = 0;
        double sumaSeguridad = 0;
        int rutasConResenas = 0;
        int rutasAlertaBaja = 0;

        int pos = 1;
        for (Object row : rows) {
            Object[] r = (Object[]) row;
            int idRuta = ((Number) r[0]).intValue();
            String nombre = (String) r[1];
            String tipo = ((String) r[2]).toUpperCase();
            String dificultad = (String) r[3];
            long resenas = ((Number) r[4]).longValue();
            double estrellas = ((Number) r[5]).doubleValue();
            double seguridad = ((Number) r[6]).doubleValue();

            totalResenasGlobal += resenas;
            if (resenas > 0) {
                sumaEstrellas += estrellas;
                sumaSeguridad += seguridad;
                rutasConResenas++;
                if (estrellas < 3.0)
                    rutasAlertaBaja++;
            }

            String estadoSatisfaccion;
            String badgeClase;
            if (resenas == 0) {
                estadoSatisfaccion = "SIN RESEÑAS";
                badgeClase = "badge-gris";
            } else if (estrellas >= 4.0) {
                estadoSatisfaccion = "EXCELENTE";
                badgeClase = "badge-azul";
            } else if (estrellas >= 3.0) {
                estadoSatisfaccion = "ACEPTABLE";
                badgeClase = "badge-ambar";
            } else {
                estadoSatisfaccion = "CRÍTICA (<3★)";
                badgeClase = "badge-rojo";
            }

            int estrellasEnteras = (int) Math.round(estrellas);
            String estrellasVisual = resenas == 0
                    ? "☆☆☆☆☆"
                    : "★".repeat(estrellasEnteras) + "☆".repeat(Math.max(0, 5 - estrellasEnteras));

            items.add(new ItemCalificacionDTO(
                    pos++,
                    String.format("RUT-%03d", idRuta),
                    nombre,
                    tipo,
                    dificultad,
                    resenas,
                    String.format(Locale.US, "%.2f", estrellas),
                    estrellasVisual,
                    String.format(Locale.US, "%.2f", seguridad),
                    estadoSatisfaccion,
                    badgeClase));
        }

        double promGeneralEstrellas = rutasConResenas > 0
                ? BigDecimal.valueOf(sumaEstrellas / rutasConResenas).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;
        double promGeneralSeguridad = rutasConResenas > 0
                ? BigDecimal.valueOf(sumaSeguridad / rutasConResenas).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;

        KpisCalificacionDTO kpis = new KpisCalificacionDTO(
                totalResenasGlobal,
                rutasAlertaBaja,
                String.format(Locale.US, "%.2f / 5.0", promGeneralSeguridad),
                String.format(Locale.US, "%.2f ★", promGeneralEstrellas));

        return new ReporteCalificacionResponse(kpis, items);
    }
}