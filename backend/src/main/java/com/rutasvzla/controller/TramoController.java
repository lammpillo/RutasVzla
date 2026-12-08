package com.rutasvzla.controller;

import com.rutasvzla.model.Tramo;
import com.rutasvzla.model.TramoId;
import com.rutasvzla.repository.TramoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tramos")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class TramoController {

    private final TramoRepository repo;

    public TramoController(TramoRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Tramo> listarTodos() {
        return repo.findAll();
    }

    @GetMapping("/via/{idVia}")
    public List<Tramo> listarPorVia(@PathVariable Integer idVia) {
        return repo.findByIdIdViaOrderByIdIdTramoAsc(idVia);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Tramo crear(@RequestBody Tramo tramo) {
        return repo.save(tramo);
    }

    @PutMapping("/{idVia}/{idTramo}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Tramo> actualizar(@PathVariable Integer idVia,
            @PathVariable Integer idTramo,
            @RequestBody Tramo datos) {
        TramoId pk = new TramoId(idVia, idTramo);
        if (!repo.existsById(pk))
            return ResponseEntity.notFound().build();
        datos.setId(pk);
        return ResponseEntity.ok(repo.save(datos));
    }

    @DeleteMapping("/{idVia}/{idTramo}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer idVia, @PathVariable Integer idTramo) {
        TramoId pk = new TramoId(idVia, idTramo);
        if (!repo.existsById(pk))
            return ResponseEntity.notFound().build();
        repo.deleteById(pk);
        return ResponseEntity.noContent().build();
    }
}
