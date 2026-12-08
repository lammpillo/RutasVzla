package com.rutasvzla.controller;

import com.rutasvzla.model.Tramo;
import com.rutasvzla.model.Via;
import com.rutasvzla.repository.ViaRepository;
import com.rutasvzla.service.ModuloTurismoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vias")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ViaController {

    private final ViaRepository repo;
    private final ModuloTurismoService service;

    public record CrearViaRequest(Via via, Tramo tramoInicial) {
    }

    public ViaController(ViaRepository repo, ModuloTurismoService service) {
        this.repo = repo;
        this.service = service;
    }

    @GetMapping
    public List<Via> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Via> obtener(@PathVariable Integer id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Via crear(@RequestBody CrearViaRequest req) {
        return service.crearViaConTramoInicial(req.via(), req.tramoInicial());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Via> actualizar(@PathVariable Integer id, @RequestBody Via datos) {
        if (!repo.existsById(id))
            return ResponseEntity.notFound().build();
        datos.setIdVia(id);
        return ResponseEntity.ok(repo.save(datos));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!repo.existsById(id))
            return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}