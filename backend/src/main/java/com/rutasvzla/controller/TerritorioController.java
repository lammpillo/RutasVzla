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
    public Estado crearEstado(@RequestBody Estado estado) {
        return estadoRepo.save(estado);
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
    public Municipio crearMunicipio(@RequestBody Municipio municipio) {
        return municipioRepo.save(municipio);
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
    public Parroquia crearParroquia(@RequestBody Parroquia parroquia) {
        return parroquiaRepo.save(parroquia);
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