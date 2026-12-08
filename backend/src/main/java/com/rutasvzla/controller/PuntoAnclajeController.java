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
    public PuntoAnclaje crear(@RequestBody PuntoAnclaje anclaje) {
        return repo.save(anclaje);
    }

    @PutMapping("/{estado}/{municipio}/{parroquia}/{idHito}/{idAnclaje}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PuntoAnclaje> actualizar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito,
            @PathVariable Integer idAnclaje, @RequestBody PuntoAnclaje datos) {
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
            return ResponseEntity.ok(repo.save(pa));
        }).orElse(ResponseEntity.notFound().build());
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