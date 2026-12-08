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
    public ResponseEntity<?> crear(@RequestBody ActividadCultural actividad) {
        String error = validarActividad(actividad);
        if (error != null) return ResponseEntity.badRequest().body(error);
        actividad.setIdActividad(null);
        actividad.setNombre(actividad.getNombre().trim());
        actividad.setDescripcion(actividad.getDescripcion().trim());
        return ResponseEntity.ok(repo.save(actividad));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @RequestBody ActividadCultural datos) {
        String error = validarActividad(datos);
        if (error != null) return ResponseEntity.badRequest().body(error);

        return repo.findById(id).map(act -> {
            act.setNombre(datos.getNombre().trim());
            act.setDescripcion(datos.getDescripcion().trim());
            act.setFechaInicio(datos.getFechaInicio());
            act.setFechaFin(datos.getFechaFin());
            act.setNombreEstado(datos.getNombreEstado());
            act.setNombreMunicipio(datos.getNombreMunicipio());
            act.setNombreParroquia(datos.getNombreParroquia());
            act.setIdHito(datos.getIdHito());
            return ResponseEntity.ok((Object) repo.save(act));
        }).orElse(ResponseEntity.notFound().build());
    }

    private String validarActividad(ActividadCultural a) {
        if (a == null || a.getNombre() == null || a.getNombre().isBlank()
                || a.getDescripcion() == null || a.getDescripcion().isBlank()) {
            return "El nombre y la descripción de la actividad son obligatorios.";
        }
        if (a.getFechaInicio() == null || a.getFechaFin() == null) {
            return "Las fechas de inicio y fin son obligatorias.";
        }
        if (a.getFechaFin().isBefore(a.getFechaInicio())) {
            return "La fecha de fin debe ser igual o posterior a la fecha de inicio.";
        }
        if (a.getNombreEstado() == null || a.getNombreEstado().isBlank()
                || a.getNombreMunicipio() == null || a.getNombreMunicipio().isBlank()
                || a.getNombreParroquia() == null || a.getNombreParroquia().isBlank()
                || a.getIdHito() == null || a.getIdHito() <= 0) {
            return "Debe seleccionar un hito turístico sede válido.";
        }
        return null;
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}