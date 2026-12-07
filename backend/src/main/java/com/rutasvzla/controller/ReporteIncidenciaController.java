package com.rutasvzla.controller;

import com.rutasvzla.model.InstitucionEntePublico;
import com.rutasvzla.model.ReporteIncidencia;
import com.rutasvzla.repository.ReporteIncidenciaRepository;
import com.rutasvzla.service.ReporteIncidenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/modulo-d/incidencias")
@CrossOrigin(origins = "*")
public class ReporteIncidenciaController {

    private final ReporteIncidenciaService incidenciaService;
    private final ReporteIncidenciaRepository incidenciaRepo;

    public ReporteIncidenciaController(
            ReporteIncidenciaService incidenciaService,
            ReporteIncidenciaRepository incidenciaRepo) {
        this.incidenciaService = incidenciaService;
        this.incidenciaRepo = incidenciaRepo;
    }

    public record RegistrarIncidenciaRequest(
            String nivelSeveridad,
            OffsetDateTime fechaEstimadaSolucion,
            String narrativaEvento,
            // Objeto afectado (exclusivamente Tramo o Hito)
            Integer idVia,
            Integer idTramo,
            String nombreEstadoHito,
            String nombreMunicipioHito,
            String nombreParroquiaHito,
            Integer idHito,
            // Actor reportante (exclusivamente Visitante, Guía o Institución)
            String tipoDocVisitante,
            String numeroDocVisitante,
            String numeroRtnGuia,
            String codigoLicenciaGuia,
            String rifInstitucionReporta
    ) {}

    public record ConfirmarIncidenciaRequest(String rifInstitucion, String severidadRatificada) {}
    public record ProrrogarIncidenciaRequest(String rifInstitucion, OffsetDateTime nuevaFechaEstimada, String motivoProrroga) {}
    public record CerrarIncidenciaRequest(String rifInstitucion) {}

    // REQ-D-02 CREATE
    @PostMapping
    public ResponseEntity<ReporteIncidencia> registrar(@RequestBody RegistrarIncidenciaRequest req) {
        InstitucionEntePublico instRef = null;
        if (req.rifInstitucionReporta() != null && !req.rifInstitucionReporta().isBlank()) {
            instRef = new InstitucionEntePublico();
            instRef.setRif(req.rifInstitucionReporta());
        }

        ReporteIncidencia incidencia = new ReporteIncidencia();
        incidencia.setNivelSeveridad(req.nivelSeveridad());
        incidencia.setFechaEstimadaSolucion(req.fechaEstimadaSolucion());
        incidencia.setNarrativaEvento(req.narrativaEvento());
        incidencia.setIdVia(req.idVia());
        incidencia.setIdTramo(req.idTramo());
        incidencia.setNombreEstadoHito(req.nombreEstadoHito());
        incidencia.setNombreMunicipioHito(req.nombreMunicipioHito());
        incidencia.setNombreParroquiaHito(req.nombreParroquiaHito());
        incidencia.setIdHito(req.idHito());
        incidencia.setTipoDocVisitante(req.tipoDocVisitante());
        incidencia.setNumeroDocVisitante(req.numeroDocVisitante());
        incidencia.setNumeroRtnGuia(req.numeroRtnGuia());
        incidencia.setCodigoLicenciaGuia(req.codigoLicenciaGuia());
        incidencia.setInstitucionReporta(instRef);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incidenciaService.registrarIncidencia(incidencia));
    }

    // REQ-D-02 READ: Incidencias activas ordenadas por severidad
    @GetMapping("/activas")
    public ResponseEntity<List<ReporteIncidencia>> listarActivas(
            @RequestParam(required = false) String severidad) {
        return ResponseEntity.ok(incidenciaService.consultarIncidenciasActivasPorSeveridad(severidad));
    }

    // REQ-D-02 READ: Reportes preliminares pendientes de validación oficial
    @GetMapping("/preliminares")
    public ResponseEntity<List<ReporteIncidencia>> listarPreliminares() {
        return ResponseEntity.ok(
                incidenciaRepo.findByEstadoReporteOrderByFechaHoraDeteccionAsc("preliminar")
        );
    }

    // REQ-D-02 UPDATE: Confirmación institucional (Restricción 13 + HU-VA-004)
    @PatchMapping("/{numeroReporte}/confirmar")
    public ResponseEntity<ReporteIncidencia> confirmar(
            @PathVariable Integer numeroReporte,
            @RequestBody ConfirmarIncidenciaRequest req) {
        return ResponseEntity.ok(
                incidenciaService.confirmarIncidencia(numeroReporte, req.rifInstitucion(), req.severidadRatificada())
        );
    }

    // Regla 15: Prórroga justificada por autoridad institucional
    @PatchMapping("/{numeroReporte}/prorrogar")
    public ResponseEntity<ReporteIncidencia> prorrogar(
            @PathVariable Integer numeroReporte,
            @RequestBody ProrrogarIncidenciaRequest req) {
        return ResponseEntity.ok(
                incidenciaService.prorrogarIncidencia(
                        numeroReporte, req.rifInstitucion(), req.nuevaFechaEstimada(), req.motivoProrroga()
                )
        );
    }

    // REQ-D-02 DELETE lógico: Cierre formal exclusivo por autoridad institucional (Restricción 14)
    @PatchMapping("/{numeroReporte}/cerrar")
    public ResponseEntity<ReporteIncidencia> cerrar(
            @PathVariable Integer numeroReporte,
            @RequestBody CerrarIncidenciaRequest req) {
        return ResponseEntity.ok(
                incidenciaService.cerrarIncidencia(numeroReporte, req.rifInstitucion())
        );
    }
}