package com.rutasvzla.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
public class ReporteModuloDController {

    private static final ZoneId ZONA_VENEZUELA = ZoneId.of("America/Caracas");
    private static final Set<String> SEVERIDADES = Set.of("critico", "medio", "bajo");
    private static final DateTimeFormatter FMT_EMISION =
            DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a", Locale.US);

    private final EntityManager entityManager;

    public ReporteModuloDController(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public record ReporteMetaDTO(
            String codigo,
            String enteSolicitante,
            String fechaEmision,
            String alcance,
            String usuarioGenerador,
            String filtroAplicado
    ) {}

    // =========================================================================
    // REPORTE 1: RENDIMIENTO DE EXPERIENCIAS PROMOCIONALES (HU-RPT-004)
    // =========================================================================
    public record PromocionHitoItemDTO(
            String titulo,
            String codigoPromocional,
            String hitoAsociado,
            String vigencia,
            int cupoMaximo,
            int cuposCanjeados,
            String precioOferta,
            String porcentajeAgotamiento,
            String badgeClase
    ) {}

    public record ComercioPromocionGrupoDTO(
            String rifComercio,
            String razonSocial,
            int totalPromociones,
            int totalCuposOfertados,
            int totalCuposCanjeados,
            String porcentajeCanjeComercio,
            List<PromocionHitoItemDTO> promociones
    ) {}

    public record KpisPromocionesDTO(
            int totalPromociones,
            int totalCuposOfertados,
            int totalCuposCanjeados,
            String porcentajeGlobalCanje
    ) {}

    public record ReporteRendimientoResponse(
            ReporteMetaDTO meta,
            KpisPromocionesDTO kpis,
            List<ComercioPromocionGrupoDTO> comercios
    ) {}

    @GetMapping("/rendimiento-promociones")
    public ReporteRendimientoResponse reporteRendimientoPromociones(
            @RequestParam(required = false) String rifComercio) {

        StringBuilder sql = new StringBuilder("""
            SELECT
                c.rif,
                c.razon_social,
                e.titulo,
                COALESCE(e.codigo_promocional, 'SIN-CODIGO'),
                h.nombre_hito || ' (' || h.nombre_parroquia || ', ' || h.nombre_estado || ')',
                TO_CHAR(e.fecha_activacion, 'DD/MM/YYYY') || ' al ' || TO_CHAR(e.fecha_vencimiento, 'DD/MM/YYYY'),
                e.cupo_maximo,
                COALESCE(SUM(cd.cantidad_benef), 0),
                ROUND(e.precio_total * (1 - (e.porcentaje_descuento / 100.0)), 2)
            FROM experiencia_promocional e
            JOIN comercio_aliado c
                ON e.rif_comercio = c.rif
               AND e.razon_social_comercio = c.razon_social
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
               AND (cd.fecha_hora_canje AT TIME ZONE 'America/Caracas')::DATE
                   BETWEEN e.fecha_activacion AND e.fecha_vencimiento
            WHERE 1=1
        """);

        Map<String, Object> params = new HashMap<>();
        boolean tieneFiltro = rifComercio != null && !rifComercio.isBlank();
        if (tieneFiltro) {
            sql.append(" AND c.rif = :rifComercio ");
            params.put("rifComercio", rifComercio.trim());
        }

        sql.append("""
            GROUP BY c.rif, c.razon_social, e.titulo, e.fecha_activacion, e.fecha_vencimiento,
                     e.codigo_promocional, h.nombre_hito, h.nombre_parroquia, h.nombre_estado,
                     e.cupo_maximo, e.precio_total, e.porcentaje_descuento
            ORDER BY c.razon_social ASC, e.titulo ASC
        """);

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);
        List<?> rows = query.getResultList();

        Map<String, List<PromocionHitoItemDTO>> agrupado = new LinkedHashMap<>();
        int totalPromGlobal = 0;
        int cuposOfertadosGlobal = 0;
        int cuposCanjeadosGlobal = 0;

        for (Object row : rows) {
            Object[] r = (Object[]) row;
            String rif = (String) r[0];
            String razonSocial = (String) r[1];
            String titulo = (String) r[2];
            String codigo = (String) r[3];
            String hito = (String) r[4];
            String vigencia = (String) r[5];
            int cupoMax = ((Number) r[6]).intValue();
            int canjeados = ((Number) r[7]).intValue();
            double precioOferta = ((Number) r[8]).doubleValue();

            double pctAgot = cupoMax > 0 ? (canjeados * 100.0) / cupoMax : 0.0;
            String badge = pctAgot >= 100.0 ? "badge-rojo" : (pctAgot >= 50.0 ? "badge-ambar" : "badge-azul");

            totalPromGlobal++;
            cuposOfertadosGlobal += cupoMax;
            cuposCanjeadosGlobal += canjeados;

            String clave = rif + "||" + razonSocial;
            agrupado.computeIfAbsent(clave, k -> new ArrayList<>())
                    .add(new PromocionHitoItemDTO(
                            titulo,
                            codigo,
                            hito,
                            vigencia,
                            cupoMax,
                            canjeados,
                            String.format(Locale.US, "%.2f", precioOferta),
                            String.format(Locale.US, "%.2f%%", pctAgot),
                            badge
                    ));
        }

        List<ComercioPromocionGrupoDTO> grupos = new ArrayList<>();
        for (var entry : agrupado.entrySet()) {
            String[] partes = entry.getKey().split("\\|\\|");
            List<PromocionHitoItemDTO> lista = entry.getValue();
            int totalCom = lista.size();
            int ofertadosCom = lista.stream().mapToInt(PromocionHitoItemDTO::cupoMaximo).sum();
            int canjeadosCom = lista.stream().mapToInt(PromocionHitoItemDTO::cuposCanjeados).sum();
            double pctCom = ofertadosCom > 0 ? (canjeadosCom * 100.0) / ofertadosCom : 0.0;

            grupos.add(new ComercioPromocionGrupoDTO(
                    partes[0],
                    partes[1],
                    totalCom,
                    ofertadosCom,
                    canjeadosCom,
                    String.format(Locale.US, "%.2f%%", pctCom),
                    lista
            ));
        }

        double pctGlobal = cuposOfertadosGlobal > 0 ? (cuposCanjeadosGlobal * 100.0) / cuposOfertadosGlobal : 0.0;
        KpisPromocionesDTO kpis = new KpisPromocionesDTO(
                totalPromGlobal,
                cuposOfertadosGlobal,
                cuposCanjeadosGlobal,
                String.format(Locale.US, "%.2f%%", pctGlobal)
        );

        String fechaEmisionVenezuela = ZonedDateTime.now(ZONA_VENEZUELA).format(FMT_EMISION);
        ReporteMetaDTO meta = new ReporteMetaDTO(
                "RPT-MOD-D-01",
                tieneFiltro ? "Comercio Aliado (" + rifComercio.trim() + ")" : "Ministerio del Poder Popular para el Turismo / Red de Comercios",
                fechaEmisionVenezuela,
                "Módulo D — Experiencias Promocionales (HU-RPT-004)",
                "Sistema Rutas VZLA",
                tieneFiltro ? "RIF Comercio Aliado = " + rifComercio.trim() : "Todos los Comercios Aliados registrados"
        );

        return new ReporteRendimientoResponse(meta, kpis, grupos);
    }

    // =========================================================================
    // REPORTE 2: INCIDENCIAS ACTIVAS POR NIVEL DE SEVERIDAD (REQ-D-02)
    // =========================================================================
    public record IncidenciaItemDTO(
            int numeroReporte,
            String tipoAfectacion,
            String ubicacionAfectada,
            String narrativaEvento,
            String fechaDeteccion,
            String fechaEstimadaSolucion,
            String motivoProrroga,
            String badgeClase
    ) {}

    public record SeveridadGrupoDTO(
            String severidad,
            int totalSeveridad,
            String porcentajeDelTotal,
            List<IncidenciaItemDTO> incidencias
    ) {}

    public record KpisIncidenciasDTO(
            int totalActivas,
            int totalCriticas,
            int totalMedias,
            int totalBajas
    ) {}

    public record ReporteIncidenciasResponse(
            ReporteMetaDTO meta,
            KpisIncidenciasDTO kpis,
            List<SeveridadGrupoDTO> grupos
    ) {}

    @GetMapping("/incidencias-activas")
    public ReporteIncidenciasResponse reporteIncidenciasActivas(
            @RequestParam(required = false) String severidad) {

        String sevNormalizada = (severidad != null && !severidad.isBlank())
                ? severidad.trim().toLowerCase()
                : null;

        if (sevNormalizada != null && !SEVERIDADES.contains(sevNormalizada)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel de severidad inválido.");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT
                r.numero_reporte,
                r.nivel_severidad,
                CASE WHEN r.id_hito IS NOT NULL THEN 'HITO TURÍSTICO' ELSE 'TRAMO VIAL' END,
                CASE
                    WHEN r.id_hito IS NOT NULL THEN
                        'Hito #' || r.id_hito || ' — ' || COALESCE(h.nombre_hito, '') ||
                        ' (' || r.nombre_parroquia_hito || ', ' || r.nombre_estado_hito || ')'
                    ELSE
                        'Vía #' || r.id_via || ' (' || COALESCE(v.nombre_via, '') || ') — Tramo #' || r.id_tramo
                END,
                r.narrativa_evento,
                TO_CHAR(r.fecha_hora_deteccion AT TIME ZONE 'America/Caracas', 'DD/MM/YYYY HH12:MI AM'),
                TO_CHAR(r.fecha_estimada_solucion AT TIME ZONE 'America/Caracas', 'DD/MM/YYYY HH12:MI AM'),
                COALESCE(r.motivo_prorroga, 'Sin prórroga')
            FROM reporte_incidencia r
            LEFT JOIN hito h
                ON r.nombre_estado_hito = h.nombre_estado
               AND r.nombre_municipio_hito = h.nombre_municipio
               AND r.nombre_parroquia_hito = h.nombre_parroquia
               AND r.id_hito = h.id_hito
            LEFT JOIN via v
                ON r.id_via = v.id_via
            WHERE r.estado_reporte = 'activo'
              AND r.fecha_estimada_solucion > CURRENT_TIMESTAMP
        """);

        Map<String, Object> params = new HashMap<>();
        if (sevNormalizada != null) {
            sql.append(" AND r.nivel_severidad = :severidad ");
            params.put("severidad", sevNormalizada);
        }

        sql.append("""
            ORDER BY
                CASE r.nivel_severidad
                    WHEN 'critico' THEN 1
                    WHEN 'medio' THEN 2
                    WHEN 'bajo' THEN 3
                    ELSE 4
                END ASC,
                r.fecha_hora_deteccion DESC
        """);

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);
        List<?> rows = query.getResultList();

        Map<String, List<IncidenciaItemDTO>> agrupado = new LinkedHashMap<>();
        int totalActivas = 0;
        int totalCriticas = 0;
        int totalMedias = 0;
        int totalBajas = 0;

        for (Object row : rows) {
            Object[] r = (Object[]) row;
            int numRep = ((Number) r[0]).intValue();
            String sev = (String) r[1];
            String tipoAfec = (String) r[2];
            String ubicacion = (String) r[3];
            String narrativa = (String) r[4];
            String fechaDet = (String) r[5];
            String fechaEst = (String) r[6];
            String prorroga = (String) r[7];

            totalActivas++;
            if ("critico".equalsIgnoreCase(sev)) totalCriticas++;
            else if ("medio".equalsIgnoreCase(sev)) totalMedias++;
            else if ("bajo".equalsIgnoreCase(sev)) totalBajas++;

            String badge = switch (sev.toLowerCase()) {
                case "critico" -> "badge-rojo";
                case "medio" -> "badge-ambar";
                default -> "badge-azul";
            };

            String sevKey = sev.toUpperCase();
            agrupado.computeIfAbsent(sevKey, k -> new ArrayList<>())
                    .add(new IncidenciaItemDTO(
                            numRep, tipoAfec, ubicacion, narrativa, fechaDet, fechaEst, prorroga, badge
                    ));
        }

        List<SeveridadGrupoDTO> grupos = new ArrayList<>();
        for (var entry : agrupado.entrySet()) {
            List<IncidenciaItemDTO> lista = entry.getValue();
            int cant = lista.size();
            double pct = totalActivas > 0 ? (cant * 100.0) / totalActivas : 0.0;

            grupos.add(new SeveridadGrupoDTO(
                    entry.getKey(),
                    cant,
                    String.format(Locale.US, "%.2f%%", pct),
                    lista
            ));
        }

        KpisIncidenciasDTO kpis = new KpisIncidenciasDTO(totalActivas, totalCriticas, totalMedias, totalBajas);

        String fechaEmisionVenezuela = ZonedDateTime.now(ZONA_VENEZUELA).format(FMT_EMISION);
        ReporteMetaDTO meta = new ReporteMetaDTO(
                "RPT-MOD-D-02",
                "Instituciones Públicas y Entes de Control Territorial",
                fechaEmisionVenezuela,
                "Módulo D — Gestión de Incidencias y Alertas (REQ-D-02)",
                "Sistema Rutas VZLA",
                sevNormalizada != null
                        ? "Nivel de Severidad = " + sevNormalizada.toUpperCase()
                        : "Todas las severidades activas vigentes"
        );

        return new ReporteIncidenciasResponse(meta, kpis, grupos);
    }
}