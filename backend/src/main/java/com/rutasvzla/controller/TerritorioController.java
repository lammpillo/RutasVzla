package com.rutasvzla.controller;

import com.rutasvzla.model.*;
import com.rutasvzla.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class TerritorioController {

    private final EstadoRepository estadoRepo;
    private final MunicipioRepository municipioRepo;
    private final ParroquiaRepository parroquiaRepo;

    // --- ESTADOS ---
    @GetMapping("/estados")
    public List<Estado> listarEstados() {
        return estadoRepo.findAll();
    }

    @PostMapping("/estados")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearEstado(@RequestBody Estado estado) {
        if (estado == null || estado.getNombreEstado() == null || estado.getNombreEstado().isBlank()) {
            return ResponseEntity.badRequest().body("El nombre del estado es obligatorio.");
        }
        String nombre = estado.getNombreEstado().trim();
        if (estadoRepo.existsById(nombre)) {
            return ResponseEntity.status(409).body("El estado '" + nombre + "' ya existe.");
        }
        estado.setNombreEstado(nombre);
        return ResponseEntity.ok(estadoRepo.save(estado));
    }

    @DeleteMapping("/estados/{nombreEstado}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarEstado(@PathVariable String nombreEstado) {
        if (!estadoRepo.existsById(nombreEstado)) return ResponseEntity.notFound().build();
        estadoRepo.deleteById(nombreEstado);
        return ResponseEntity.noContent().build();
    }

    // --- MUNICIPIOS ---
    @GetMapping("/municipios")
    public List<Municipio> listarMunicipios(@RequestParam(required = false) String estado) {
        if (estado != null && !estado.isBlank()) {
            return municipioRepo.findByIdNombreEstadoOrderByIdNombreMunicipioAsc(estado);
        }
        return municipioRepo.findAll();
    }

    @PostMapping("/municipios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearMunicipio(@RequestBody Municipio municipio) {
        if (municipio == null || municipio.getId() == null
                || municipio.getId().getNombreEstado() == null || municipio.getId().getNombreEstado().isBlank()
                || municipio.getId().getNombreMunicipio() == null || municipio.getId().getNombreMunicipio().isBlank()) {
            return ResponseEntity.badRequest().body("El estado y el nombre del municipio son obligatorios.");
        }
        String nombreEstado = municipio.getId().getNombreEstado().trim();
        String nombreMunicipio = municipio.getId().getNombreMunicipio().trim();
        if (!estadoRepo.existsById(nombreEstado)) {
            return ResponseEntity.badRequest().body("El estado '" + nombreEstado + "' no existe.");
        }
        MunicipioId id = new MunicipioId(nombreEstado, nombreMunicipio);
        if (municipioRepo.existsById(id)) {
            return ResponseEntity.status(409).body("El municipio '" + nombreMunicipio + "' ya existe en '" + nombreEstado + "'.");
        }
        municipio.setId(id);
        return ResponseEntity.ok(municipioRepo.save(municipio));
    }

    @DeleteMapping("/municipios/{estado}/{municipio}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarMunicipio(@PathVariable String estado, @PathVariable String municipio) {
        MunicipioId id = new MunicipioId(estado, municipio);
        if (!municipioRepo.existsById(id)) return ResponseEntity.notFound().build();
        municipioRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- PARROQUIAS ---
    @GetMapping("/parroquias")
    public List<Parroquia> listarParroquias(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String municipio) {
        if (estado != null && municipio != null) {
            return parroquiaRepo.findByIdNombreEstadoAndIdNombreMunicipioOrderByIdNombreParroquiaAsc(estado, municipio);
        }
        return parroquiaRepo.findAll();
    }

    @PostMapping("/parroquias")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crearParroquia(@RequestBody Parroquia parroquia) {
        if (parroquia == null || parroquia.getId() == null
                || parroquia.getId().getNombreEstado() == null || parroquia.getId().getNombreEstado().isBlank()
                || parroquia.getId().getNombreMunicipio() == null || parroquia.getId().getNombreMunicipio().isBlank()
                || parroquia.getId().getNombreParroquia() == null || parroquia.getId().getNombreParroquia().isBlank()) {
            return ResponseEntity.badRequest().body("El estado, municipio y nombre de la parroquia son obligatorios.");
        }
        String nombreEstado = parroquia.getId().getNombreEstado().trim();
        String nombreMunicipio = parroquia.getId().getNombreMunicipio().trim();
        String nombreParroquia = parroquia.getId().getNombreParroquia().trim();
        if (!municipioRepo.existsById(new MunicipioId(nombreEstado, nombreMunicipio))) {
            return ResponseEntity.badRequest().body("El municipio '" + nombreMunicipio + "' no existe en el estado '" + nombreEstado + "'.");
        }
        ParroquiaId id = new ParroquiaId(nombreEstado, nombreMunicipio, nombreParroquia);
        if (parroquiaRepo.existsById(id)) {
            return ResponseEntity.status(409).body("La parroquia '" + nombreParroquia + "' ya existe en '" + nombreMunicipio + "'.");
        }
        parroquia.setId(id);
        return ResponseEntity.ok(parroquiaRepo.save(parroquia));
    }

    @DeleteMapping("/parroquias/{estado}/{municipio}/{parroquia}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarParroquia(
            @PathVariable String estado, @PathVariable String municipio, @PathVariable String parroquia) {
        ParroquiaId id = new ParroquiaId(estado, municipio, parroquia);
        if (!parroquiaRepo.existsById(id)) return ResponseEntity.notFound().build();
        parroquiaRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}