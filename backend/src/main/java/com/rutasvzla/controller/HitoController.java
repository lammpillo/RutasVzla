package com.rutasvzla.controller;

import com.rutasvzla.model.Hito;
import com.rutasvzla.model.HitoId;
import com.rutasvzla.repository.HitoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/hitos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class HitoController {

    private final HitoRepository repo;

    @GetMapping
    public List<Hito> listar() {
        return repo.findAll();
    }

    @GetMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    public ResponseEntity<Hito> obtener(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito) {
        return repo.findById(new HitoId(estado, municipio, parroquia, idHito))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Hito crear(@RequestBody Hito hito) {
        return repo.save(hito);
    }

    @PutMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<Hito> actualizar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito,
            @RequestBody Hito datos) {
        HitoId id = new HitoId(estado, municipio, parroquia, idHito);
        return repo.findById(id).map(hito -> {
            hito.setNombreHito(datos.getNombreHito());
            hito.setLatitudHito(datos.getLatitudHito());
            hito.setLongitudHito(datos.getLongitudHito());
            hito.setElevacion(datos.getElevacion());
            hito.setLibreAcceso(datos.getLibreAcceso());
            hito.setHoraApertura(datos.getHoraApertura());
            hito.setHoraCierre(datos.getHoraCierre());
            hito.setEstadoOperativo(datos.getEstadoOperativo());
            hito.setCategorias(datos.getCategorias());
            return ResponseEntity.ok(repo.save(hito));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito) {
        HitoId id = new HitoId(estado, municipio, parroquia, idHito);
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}