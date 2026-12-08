package com.rutasvzla.controller;

import com.rutasvzla.model.PuntoAnclaje;
import com.rutasvzla.model.PuntoAnclajeId;
import com.rutasvzla.repository.PuntoAnclajeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/anclajes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class PuntoAnclajeController {

    private final PuntoAnclajeRepository repo;

    @GetMapping
    public List<PuntoAnclaje> listar() {
        return repo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crear(@RequestBody PuntoAnclaje anclaje) {
        if (anclaje == null || anclaje.getId() == null
                || anclaje.getId().getNombreEstado() == null || anclaje.getId().getNombreEstado().isBlank()
                || anclaje.getId().getNombreMunicipio() == null || anclaje.getId().getNombreMunicipio().isBlank()
                || anclaje.getId().getNombreParroquia() == null || anclaje.getId().getNombreParroquia().isBlank()
                || anclaje.getId().getIdHito() == null || anclaje.getId().getIdHito() <= 0
                || anclaje.getId().getIdAnclaje() == null || anclaje.getId().getIdAnclaje() <= 0) {
            return ResponseEntity.badRequest().body("El hito asociado y un ID de anclaje positivo (> 0) son obligatorios.");
        }
        if (repo.existsById(anclaje.getId())) {
            return ResponseEntity.status(409).body("Ya existe un punto de anclaje #" + anclaje.getId().getIdAnclaje() + " para ese hito.");
        }
        String error = validarAnclaje(anclaje);
        if (error != null) return ResponseEntity.badRequest().body(error);
        return ResponseEntity.ok(repo.save(anclaje));
    }

    @PutMapping("/{estado}/{municipio}/{parroquia}/{idHito}/{idAnclaje}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito,
            @PathVariable Integer idAnclaje, @RequestBody PuntoAnclaje datos) {
        String error = validarAnclaje(datos);
        if (error != null) return ResponseEntity.badRequest().body(error);

        PuntoAnclajeId id = new PuntoAnclajeId(estado, municipio, parroquia, idHito, idAnclaje);
        return repo.findById(id).map(pa -> {
            pa.setLatitudAnclaje(datos.getLatitudAnclaje());
            pa.setLongitudAnclaje(datos.getLongitudAnclaje());
            pa.setAltitudSuelo(datos.getAltitudSuelo());
            pa.setAzimut(datos.getAzimut());
            pa.setInclinacion(datos.getInclinacion());
            pa.setRadioEfectividad(datos.getRadioEfectividad());
            pa.setRotacion(datos.getRotacion());
            pa.setEscalaVisualizacion(datos.getEscalaVisualizacion());
            return ResponseEntity.ok((Object) repo.save(pa));
        }).orElse(ResponseEntity.notFound().build());
    }

    private String validarAnclaje(PuntoAnclaje a) {
        if (a == null) return "Datos del punto de anclaje obligatorios.";
        var c360 = new java.math.BigDecimal("360");
        var c90 = new java.math.BigDecimal("90");
        var cm90 = new java.math.BigDecimal("-90");
        var c180 = new java.math.BigDecimal("180");
        var cm180 = new java.math.BigDecimal("-180");
        var c0 = java.math.BigDecimal.ZERO;

        if (a.getLatitudAnclaje() == null || a.getLatitudAnclaje().compareTo(cm90) < 0 || a.getLatitudAnclaje().compareTo(c90) > 0) {
            return "La latitud debe estar entre -90 y 90.";
        }
        if (a.getLongitudAnclaje() == null || a.getLongitudAnclaje().compareTo(cm180) < 0 || a.getLongitudAnclaje().compareTo(c180) > 0) {
            return "La longitud debe estar entre -180 y 180.";
        }
        if (a.getAltitudSuelo() == null) {
            return "La altitud del suelo es obligatoria.";
        }
        if (a.getAzimut() == null || a.getAzimut().compareTo(c0) < 0 || a.getAzimut().compareTo(c360) >= 0) {
            return "El azimut debe estar entre 0 y 359.99 grados.";
        }
        if (a.getInclinacion() == null || a.getInclinacion().compareTo(cm90) < 0 || a.getInclinacion().compareTo(c90) > 0) {
            return "La inclinación debe estar entre -90 y 90 grados.";
        }
        if (a.getRotacion() == null || a.getRotacion().compareTo(c0) < 0 || a.getRotacion().compareTo(c360) >= 0) {
            return "La rotación debe estar entre 0 y 359.99 grados.";
        }
        if (a.getRadioEfectividad() == null || a.getRadioEfectividad().compareTo(c0) <= 0) {
            return "El radio de efectividad debe ser mayor a 0.";
        }
        if (a.getEscalaVisualizacion() == null || a.getEscalaVisualizacion().compareTo(c0) <= 0) {
            return "La escala de visualización debe ser mayor a 0.";
        }
        return null;
    }

    @DeleteMapping("/{estado}/{municipio}/{parroquia}/{idHito}/{idAnclaje}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito,
            @PathVariable Integer idAnclaje) {
        PuntoAnclajeId id = new PuntoAnclajeId(estado, municipio, parroquia, idHito, idAnclaje);
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}