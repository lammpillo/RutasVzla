package com.rutasvzla.service;

import com.rutasvzla.model.InstitucionEntePublico;
import com.rutasvzla.model.ReporteIncidencia;
import com.rutasvzla.repository.InstitucionEntePublicoRepository;
import com.rutasvzla.repository.ReporteIncidenciaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReporteIncidenciaService {

    private final ReporteIncidenciaRepository incidenciaRepo;
    private final InstitucionEntePublicoRepository institucionRepo;

    private static final Set<String> SEVERIDADES = Set.of("bajo", "medio", "critico");

    // REQ-D-02 CREATE
    @Transactional
    public ReporteIncidencia registrarIncidencia(ReporteIncidencia reporte) {
        if (!SEVERIDADES.contains(reporte.getNivelSeveridad())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel de severidad inválido.");
        }

        boolean afectaTramo = reporte.getIdVia() != null && reporte.getIdTramo() != null;
        boolean afectaHito = reporte.getIdHito() != null
            && reporte.getNombreEstadoHito() != null
            && reporte.getNombreMunicipioHito() != null
            && reporte.getNombreParroquiaHito() != null;

        if (afectaTramo == afectaHito) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La incidencia debe asociarse exclusivamente a un hito o a un tramo de vía.");
        }

        if (afectaTramo && !incidenciaRepo.existsTramo(reporte.getIdVia(), reporte.getIdTramo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El tramo vial indicado no existe.");
        }
        if (afectaHito && !incidenciaRepo.existsHito(
                reporte.getNombreEstadoHito(), reporte.getNombreMunicipioHito(),
                reporte.getNombreParroquiaHito(), reporte.getIdHito())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El hito turístico indicado no existe.");
        }

        boolean porVisitante = reporte.getTipoDocVisitante() != null && reporte.getNumeroDocVisitante() != null;
        boolean porGuia = reporte.getNumeroRtnGuia() != null && reporte.getCodigoLicenciaGuia() != null;
        boolean porInstitucion = reporte.getInstitucionReporta() != null
            && reporte.getInstitucionReporta().getRif() != null;

        int cantReportantes = (porVisitante ? 1 : 0) + (porGuia ? 1 : 0) + (porInstitucion ? 1 : 0);
        if (cantReportantes != 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Debe especificarse exactamente un actor reportante (visitante, guía o institución).");
        }

        if (porVisitante && !incidenciaRepo.existsVisitante(
                reporte.getTipoDocVisitante(), reporte.getNumeroDocVisitante())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El visitante reportante no está registrado.");
        }
        if (porGuia && !incidenciaRepo.existsGuiaBaquiano(
                reporte.getNumeroRtnGuia(), reporte.getCodigoLicenciaGuia())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El guía baquiano reportante no está registrado.");
        }

        OffsetDateTime ahora = OffsetDateTime.now();
        reporte.setFechaHoraDeteccion(ahora);

        if (!reporte.getFechaEstimadaSolucion().isAfter(ahora)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La fecha estimada de resolución debe ser posterior a la detección.");
        }

        if (porInstitucion) {
            String rifInst = reporte.getInstitucionReporta().getRif();
            InstitucionEntePublico inst = institucionRepo.findById(rifInst)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Institución pública no encontrada."));
            reporte.setInstitucionReporta(inst);
            reporte.setInstitucionValida(inst);
            reporte.setEstadoReporte("activo");
            reporte.setFechaHoraValidacion(ahora);
        } else {
            reporte.setEstadoReporte("preliminar");
            reporte.setInstitucionReporta(null);
            reporte.setInstitucionValida(null);
            reporte.setFechaHoraValidacion(null);
        }

        ReporteIncidencia guardado = incidenciaRepo.save(reporte);
        notificarGuiasPorIncidenciaConfirmada(guardado);
        return guardado;
    }

    // REQ-D-02 READ y Reporte de incidencias activas por severidad
    @Transactional(readOnly = true)
    public List<ReporteIncidencia> consultarIncidenciasActivasPorSeveridad(String severidad) {
        if (severidad != null && !severidad.isBlank() && !SEVERIDADES.contains(severidad)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filtro de severidad inválido.");
        }
        String filtro = (severidad == null || severidad.isBlank()) ? null : severidad;
        return incidenciaRepo.findActivasVigentesPorSeveridad(filtro, OffsetDateTime.now());
    }

    // REQ-D-02 UPDATE: Confirmación institucional (Restricciones 13 y 27)
    @Transactional
    public ReporteIncidencia confirmarIncidencia(
            Integer numeroReporte,
            String rifInstitucion,
            String severidadRatificada) {

        if (!SEVERIDADES.contains(severidadRatificada)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel de severidad inválido.");
        }

        ReporteIncidencia inc = incidenciaRepo.findById(numeroReporte)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reporte no encontrado."));

        if (!"preliminar".equals(inc.getEstadoReporte())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Solo pueden confirmarse reportes en estado preliminar.");
        }

        InstitucionEntePublico autoridad = institucionRepo.findById(rifInstitucion)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autoridad institucional no encontrada."));

        OffsetDateTime ahora = OffsetDateTime.now();
        if (ahora.isBefore(inc.getFechaHoraDeteccion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La fecha de validación no puede ser anterior a la detección.");
        }

        inc.setEstadoReporte("activo");
        inc.setNivelSeveridad(severidadRatificada);
        inc.setInstitucionValida(autoridad);
        inc.setFechaHoraValidacion(ahora);

        ReporteIncidencia confirmada = incidenciaRepo.save(inc);
        notificarGuiasPorIncidenciaConfirmada(confirmada);
        return confirmada;
    }

    // Regla 15: Prórroga justificada por autoridad institucional
    @Transactional
    public ReporteIncidencia prorrogarIncidencia(
            Integer numeroReporte,
            String rifInstitucion,
            OffsetDateTime nuevaFechaEstimada,
            String motivoProrroga) {

        if (motivoProrroga == null || motivoProrroga.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Toda prórroga requiere una justificación documentada.");
        }

        ReporteIncidencia inc = incidenciaRepo.findById(numeroReporte)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reporte no encontrado."));

        if (!"activo".equals(inc.getEstadoReporte())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden prorrogar incidencias activas.");
        }
        if (!nuevaFechaEstimada.isAfter(inc.getFechaEstimadaSolucion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La nueva fecha estimada debe ser posterior a la fecha vigente.");
        }

        InstitucionEntePublico autoridad = institucionRepo.findById(rifInstitucion)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autoridad institucional no encontrada."));

        inc.setFechaEstimadaSolucion(nuevaFechaEstimada);
        inc.setMotivoProrroga(motivoProrroga);
        inc.setInstitucionValida(autoridad);
        return incidenciaRepo.save(inc);
    }

    // REQ-D-02 DELETE lógico: Cierre formal exclusivo por autoridad institucional (Restricciones 14 y 27)
    @Transactional
    public ReporteIncidencia cerrarIncidencia(Integer numeroReporte, String rifInstitucion) {
        ReporteIncidencia inc = incidenciaRepo.findById(numeroReporte)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reporte no encontrado."));

        if ("resuelto".equals(inc.getEstadoReporte())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La incidencia ya se encuentra resuelta.");
        }

        InstitucionEntePublico autoridad = institucionRepo.findById(rifInstitucion)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autoridad institucional no encontrada."));

        OffsetDateTime ahora = OffsetDateTime.now();
        if (inc.getFechaHoraValidacion() == null) {
            inc.setFechaHoraValidacion(ahora);
        }
        if (ahora.isBefore(inc.getFechaHoraValidacion()) || ahora.isBefore(inc.getFechaHoraDeteccion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La fecha de cierre no puede preceder a la detección o validación del reporte.");
        }

        inc.setEstadoReporte("resuelto");
        inc.setInstitucionValida(autoridad);
        inc.setFechaCierre(ahora);
        return incidenciaRepo.save(inc);
    }

    /**
     * HU-VA-004: Sistema de Monitoreo de Alertas integrado directamente en ReporteIncidenciaService.
     * Localiza guías con recorridos en curso sobre rutas que incluyan el hito o tramo afectado
     * cuando una autoridad institucional confirma una incidencia crítica.
     */
    public List<String> notificarGuiasPorIncidenciaConfirmada(ReporteIncidencia incidencia) {
        if (!"activo".equals(incidencia.getEstadoReporte())
                || incidencia.getInstitucionValida() == null
                || !"critico".equalsIgnoreCase(incidencia.getNivelSeveridad())) {
            return List.of();
        }

        List<String> guiasActivos = (incidencia.getIdHito() != null)
            ? incidenciaRepo.findGuiasActivosPorHito(
                incidencia.getNombreEstadoHito(),
                incidencia.getNombreMunicipioHito(),
                incidencia.getNombreParroquiaHito(),
                incidencia.getIdHito())
            : incidenciaRepo.findGuiasActivosPorTramo(
                incidencia.getIdVia(),
                incidencia.getIdTramo());

        for (String guiaId : guiasActivos) {
            log.info("[ALERTA HU-VA-004] Notificando al Guía {} por incidencia crítica #{}: {}",
                guiaId, incidencia.getNumeroReporte(), incidencia.getNarrativaEvento());
        }
        return guiasActivos;
    }
}