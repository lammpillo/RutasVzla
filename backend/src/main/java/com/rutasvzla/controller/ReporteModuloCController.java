package com.rutasvzla.controller;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ReporteModuloCController {

    private static final ZoneId ZONA_VENEZUELA = ZoneId.of("America/Caracas");
    private static final Set<String> ESTADOS = Set.of("emitido", "canjeado", "cancelado", "vencido");
    private final EntityManager entityManager;

    public ReporteModuloCController(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public record CredencialesPorMesDTO(String mes, String estado, long cantidadCredenciales,
                                        BigDecimal totalAbonado, long beneficiosConsumidos) {}

    public record ReporteCredencialesResponse(List<CredencialesPorMesDTO> filas,
                                              BigDecimal tasaPromedioCanjePorVisitante) {}

    @GetMapping("/uso-credenciales")
    public ReporteCredencialesResponse reporteUsoCredenciales(
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) String estado) {

        if (estado != null && !ESTADOS.contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de pase inválido.");
        }

        YearMonth periodo = null;
        if (mes != null) {
            try {
                periodo = YearMonth.parse(mes);
                if (periodo.getYear() < 1 || periodo.getYear() > 9999) {
                    throw new DateTimeParseException("Año fuera de rango", mes, 0);
                }
            } catch (DateTimeParseException error) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El mes debe tener formato AAAA-MM.");
            }
        }

        String filtroMes = periodo == null ? "" : """
                WHERE fecha_hora_program >= :inicio AND fecha_hora_program < :fin
                """;
        String filtroEstado = estado == null ? "" : "WHERE estado_pase = :estado";

        // El filtro de estado afecta el detalle. La tasa usa todos los estados del período.
        String sql = """
                WITH credenciales AS (
                    SELECT to_char(fecha_hora_program AT TIME ZONE 'America/Caracas', 'YYYY-MM') AS mes,
                           estado_pase, monto_abonado, cantidad_benef, tipo_doc, numero_doc
                    FROM credencial_digital
                    %s
                ), tasas_visitante AS (
                    SELECT sum(cantidad_benef) FILTER (WHERE estado_pase = 'canjeado')
                           AS beneficios_consumidos,
                           sum(cantidad_benef) AS beneficios_asignados
                    FROM credenciales
                    GROUP BY tipo_doc, numero_doc
                )
                SELECT mes, estado_pase, count(*), sum(monto_abonado),
                       coalesce(sum(cantidad_benef) FILTER (WHERE estado_pase = 'canjeado'), 0),
                       (SELECT coalesce(round(avg(100.0 * coalesce(beneficios_consumidos, 0)
                                                / beneficios_asignados), 2), 0)
                        FROM tasas_visitante)
                FROM credenciales
                %s
                GROUP BY mes, estado_pase
                ORDER BY mes DESC, estado_pase
                """.formatted(filtroMes, filtroEstado);

        var consulta = entityManager.createNativeQuery(sql, Object[].class);
        if (periodo != null) {
            consulta.setParameter("inicio", periodo.atDay(1).atStartOfDay(ZONA_VENEZUELA).toOffsetDateTime());
            consulta.setParameter("fin", periodo.plusMonths(1).atDay(1).atStartOfDay(ZONA_VENEZUELA).toOffsetDateTime());
        }
        if (estado != null) {
            consulta.setParameter("estado", estado);
        }

        List<?> resultados = consulta.getResultList();
        List<CredencialesPorMesDTO> filas = resultados.stream()
                .map(Object[].class::cast)
                .map(fila -> new CredencialesPorMesDTO(
                        (String) fila[0], (String) fila[1], ((Number) fila[2]).longValue(),
                        (BigDecimal) fila[3], ((Number) fila[4]).longValue()))
                .toList();

        return new ReporteCredencialesResponse(filas,
                resultados.isEmpty() ? null : (BigDecimal) ((Object[]) resultados.getFirst())[5]);
    }
}
