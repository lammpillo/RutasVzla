package com.rutasvzla.controller;

import com.rutasvzla.model.ExperienciaPromocional;
import com.rutasvzla.model.ExperienciaPromocionalHito;
import com.rutasvzla.model.ExperienciaPromocionalHitoId;
import com.rutasvzla.model.ExperienciaPromocionalId;
import com.rutasvzla.service.ExperienciaPromocionalHitoService;
import com.rutasvzla.service.ExperienciaPromocionalService;
import com.rutasvzla.service.ExperienciaPromocionalService.CatalogoOfertaDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/modulo-d/experiencias")
@CrossOrigin(origins = "*")
public class ExperienciaPromocionalController {

    private final ExperienciaPromocionalService experienciaService;
    private final ExperienciaPromocionalHitoService expHitoService;

    public ExperienciaPromocionalController(
            ExperienciaPromocionalService experienciaService,
            ExperienciaPromocionalHitoService expHitoService) {
        this.experienciaService = experienciaService;
        this.expHitoService = expHitoService;
    }

    public record HitoRefDTO(
            String nombreEstado,
            String nombreMunicipio,
            String nombreParroquia,
            Integer idHito
    ) {}

    public record CrearExperienciaRequest(
            String titulo,
            LocalDate fechaActivacion,
            LocalDate fechaVencimiento,
            String descripcion,
            BigDecimal precioTotal,
            Integer cupoMaximo,
            BigDecimal porcentajeDescuento,
            String codigoPromocional,
            String rifComercio,
            Integer idRuta,
            String numeroRtnGuia,
            String codigoLicenciaGuia,
            List<HitoRefDTO> hitos
    ) {}

    public record ActualizarExperienciaRequest(
            String descripcion,
            BigDecimal porcentajeDescuento,
            BigDecimal precioTotal,
            Integer cupoMaximo,
            LocalDate fechaVencimiento,
            String codigoPromocional,
            String rifSolicitante,
            boolean esAdmin
    ) {}

    public record GestionHitoRequest(
            String nombreEstado,
            String nombreMunicipio,
            String nombreParroquia,
            Integer idHito,
            String rifSolicitante,
            boolean esAdmin
    ) {}

    // HU-PROM-001: CREATE
    @PostMapping
    public ResponseEntity<ExperienciaPromocional> crear(@RequestBody CrearExperienciaRequest req) {
        ExperienciaPromocional exp = new ExperienciaPromocional();
        exp.setId(new ExperienciaPromocionalId(req.titulo(), req.fechaActivacion()));
        exp.setFechaVencimiento(req.fechaVencimiento());
        exp.setDescripcion(req.descripcion());
        exp.setPrecioTotal(req.precioTotal());
        exp.setCupoMaximo(req.cupoMaximo());
        exp.setPorcentajeDescuento(req.porcentajeDescuento());
        exp.setCodigoPromocional(req.codigoPromocional());
        exp.setIdRuta(req.idRuta());
        exp.setNumeroRtnGuia(req.numeroRtnGuia());
        exp.setCodigoLicenciaGuia(req.codigoLicenciaGuia());

        List<ExperienciaPromocionalHitoId> hitosIds = (req.hitos() == null)
                ? List.of()
                : req.hitos().stream()
                    .map(h -> new ExperienciaPromocionalHitoId(
                            req.titulo(), req.fechaActivacion(),
                            h.nombreEstado(), h.nombreMunicipio(), h.nombreParroquia(), h.idHito()
                    ))
                    .toList();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(experienciaService.crearExperiencia(exp, req.rifComercio(), hitosIds));
    }

    // HU-PROM-002: READ catálogo vigente
    @GetMapping("/catalogo")
    public ResponseEntity<List<CatalogoOfertaDTO>> consultarCatalogo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(experienciaService.consultarCatalogoVigente(fecha));
    }

    // HU-PROM-003: UPDATE
    @PutMapping("/{titulo}/{fechaActivacion}")
    public ResponseEntity<ExperienciaPromocional> actualizar(
            @PathVariable String titulo,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaActivacion,
            @RequestBody ActualizarExperienciaRequest req) {

        ExperienciaPromocional cambios = new ExperienciaPromocional();
        cambios.setDescripcion(req.descripcion());
        cambios.setPorcentajeDescuento(req.porcentajeDescuento());
        cambios.setPrecioTotal(req.precioTotal());
        cambios.setCupoMaximo(req.cupoMaximo());
        cambios.setFechaVencimiento(req.fechaVencimiento());
        cambios.setCodigoPromocional(req.codigoPromocional());

        ExperienciaPromocionalId id = new ExperienciaPromocionalId(titulo, fechaActivacion);
        return ResponseEntity.ok(
                experienciaService.actualizarExperiencia(id, cambios, req.rifSolicitante(), req.esAdmin())
        );
    }

    // HU-PROM-004: DELETE lógico (Solo Administrador)
    @DeleteMapping("/{titulo}/{fechaActivacion}")
    public ResponseEntity<Void> desactivar(
            @PathVariable String titulo,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaActivacion,
            @RequestParam(defaultValue = "false") boolean esAdmin) {

        experienciaService.desactivarExperiencia(new ExperienciaPromocionalId(titulo, fechaActivacion), esAdmin);
        return ResponseEntity.noContent().build();
    }

    // --- GESTIÓN DE HITOS ASOCIADOS A LA EXPERIENCIA (TABLA PUENTE M:N) ---
    @GetMapping("/{titulo}/{fechaActivacion}/hitos")
    public ResponseEntity<List<ExperienciaPromocionalHitoId>> listarHitos(
            @PathVariable String titulo,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaActivacion) {
        return ResponseEntity.ok(
                expHitoService.listarHitosDeExperiencia(new ExperienciaPromocionalId(titulo, fechaActivacion))
        );
    }

    @PostMapping("/{titulo}/{fechaActivacion}/hitos")
    public ResponseEntity<ExperienciaPromocionalHito> asociarHito(
            @PathVariable String titulo,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaActivacion,
            @RequestBody GestionHitoRequest req) {
        ExperienciaPromocionalHitoId hitoId = new ExperienciaPromocionalHitoId(
                titulo, fechaActivacion,
                req.nombreEstado(), req.nombreMunicipio(), req.nombreParroquia(), req.idHito()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expHitoService.asociarHito(hitoId, req.rifSolicitante(), req.esAdmin()));
    }

    @DeleteMapping("/{titulo}/{fechaActivacion}/hitos")
    public ResponseEntity<Void> desvincularHito(
            @PathVariable String titulo,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaActivacion,
            @RequestBody GestionHitoRequest req) {
        ExperienciaPromocionalHitoId hitoId = new ExperienciaPromocionalHitoId(
                titulo, fechaActivacion,
                req.nombreEstado(), req.nombreMunicipio(), req.nombreParroquia(), req.idHito()
        );
        expHitoService.desvincularHito(hitoId, req.rifSolicitante(), req.esAdmin());
        return ResponseEntity.noContent().build();
    }
}