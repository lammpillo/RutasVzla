package com.rutasvzla.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ReporteModuloAController {

    @PersistenceContext
    private EntityManager entityManager;

    public record HitoItemDTO(int idHito, String nombreHito, String parroquia,
                              String estadoOperativo, String badgeClase, String fechaUltimoCambio) {}

    public record MunicipioGrupoDTO(String estado, String municipio, int totalMunicipio,
                                    int enRestauracion, String porcentajeRestauracion,
                                    List<HitoItemDTO> hitos) {}

    public record KpisHitosDTO(int totalHitos, int totalRestauracion, String porcentajeGlobalRestauracion) {}

    public record ReporteHitosResponse(KpisHitosDTO kpis, List<MunicipioGrupoDTO> municipios) {}

    @GetMapping("/hitos-estado-operativo")
    public ReporteHitosResponse reporteHitosPorEstado(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String municipio) {

        StringBuilder sql = new StringBuilder("""
            SELECT h.nombre_estado, h.nombre_municipio, h.nombre_parroquia,
                   h.id_hito, h.nombre_hito, h.estado_operativo,
                   TO_CHAR(h.fecha_cambio_estado AT TIME ZONE 'America/Caracas', 'DD/MM/YYYY HH12:MI AM')
            FROM hito h
            WHERE 1=1
        """);

        Map<String, Object> params = new HashMap<>();
        if (estado != null && !estado.isBlank()) {
            sql.append(" AND h.nombre_estado = :estado ");
            params.put("estado", estado);
        }
        if (municipio != null && !municipio.isBlank()) {
            sql.append(" AND h.nombre_municipio = :municipio ");
            params.put("municipio", municipio);
        }
        sql.append(" ORDER BY h.nombre_estado ASC, h.nombre_municipio ASC, h.id_hito ASC ");

        Query query = entityManager.createNativeQuery(sql.toString());
        params.forEach(query::setParameter);
        List<?> rows = query.getResultList();

        // Agrupar por Estado + Municipio
        Map<String, List<HitoItemDTO>> agrupado = new LinkedHashMap<>();
        int totalGlobal = 0;
        int restGlobal = 0;

        for (Object row : rows) {
            Object[] r = (Object[]) row;
            String est = (String) r[0];
            String mun = (String) r[1];
            String par = (String) r[2];
            int idHito = ((Number) r[3]).intValue();
            String nombre = (String) r[4];
            String op = (String) r[5];
            String fechaCambio = r[6] != null ? (String) r[6] : "N/D";

            totalGlobal++;
            if ("en_restauracion".equalsIgnoreCase(op)) restGlobal++;

            String badge = switch (op) {
                case "operativo" -> "badge-azul";
                case "en_restauracion" -> "badge-ambar";
                default -> "badge-rojo";
            };

            String clave = est + "||" + mun;
            agrupado.computeIfAbsent(clave, k -> new ArrayList<>())
                    .add(new HitoItemDTO(idHito, nombre, par, op.toUpperCase(), badge, fechaCambio));
        }

        List<MunicipioGrupoDTO> grupos = new ArrayList<>();
        for (var entry : agrupado.entrySet()) {
            String[] partes = entry.getKey().split("\\|\\|");
            List<HitoItemDTO> lista = entry.getValue();
            int totalMun = lista.size();
            int restMun = (int) lista.stream().filter(h -> "EN_RESTAURACION".equals(h.estadoOperativo())).count();
            double pct = totalMun > 0 ? (restMun * 100.0) / totalMun : 0.0;

            grupos.add(new MunicipioGrupoDTO(
                    partes[0], partes[1], totalMun, restMun,
                    String.format(Locale.US, "%.2f", pct), lista
            ));
        }

        double pctGlobal = totalGlobal > 0 ? (restGlobal * 100.0) / totalGlobal : 0.0;
        KpisHitosDTO kpis = new KpisHitosDTO(totalGlobal, restGlobal, String.format(Locale.US, "%.2f%%", pctGlobal));

        return new ReporteHitosResponse(kpis, grupos);
    }
}