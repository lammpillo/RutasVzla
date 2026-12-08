package com.rutasvzla.controller;

import com.rutasvzla.model.ParadaTransporte;
import com.rutasvzla.repository.ParadaTransporteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/paradas")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ParadaTransporteController {

    private final ParadaTransporteRepository repo;

    public ParadaTransporteController(ParadaTransporteRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<ParadaTransporte> listar() {
        return repo.findAll();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<ParadaTransporte> obtener(@PathVariable String codigo) {
        return repo.findById(codigo).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ParadaTransporte crear(@RequestBody ParadaTransporte parada) {
        return repo.save(parada);
    }

    @PutMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ParadaTransporte> actualizar(@PathVariable String codigo,
            @RequestBody ParadaTransporte datos) {
        if (!repo.existsById(codigo))
            return ResponseEntity.notFound().build();
        datos.setCodigoTerminal(codigo);
        return ResponseEntity.ok(repo.save(datos));
    }

    @DeleteMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable String codigo) {
        if (!repo.existsById(codigo))
            return ResponseEntity.notFound().build();
        repo.deleteById(codigo);
        return ResponseEntity.noContent().build();
    }
}