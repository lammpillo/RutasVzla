package com.rutasvzla.controller;

import com.rutasvzla.model.ActividadCultural;
import com.rutasvzla.repository.ActividadCulturalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ActividadCulturalController {

    private final ActividadCulturalRepository repo;

    @GetMapping
    public List<ActividadCultural> listar() {
        return repo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ActividadCultural crear(@RequestBody ActividadCultural actividad) {
        return repo.save(actividad);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ActividadCultural> actualizar(@PathVariable Integer id, @RequestBody ActividadCultural datos) {
        return repo.findById(id).map(act -> {
            act.setNombre(datos.getNombre());
            act.setDescripcion(datos.getDescripcion());
            act.setFechaInicio(datos.getFechaInicio());
            act.setFechaFin(datos.getFechaFin());
            act.setNombreEstado(datos.getNombreEstado());
            act.setNombreMunicipio(datos.getNombreMunicipio());
            act.setNombreParroquia(datos.getNombreParroquia());
            act.setIdHito(datos.getIdHito());
            return ResponseEntity.ok(repo.save(act));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}