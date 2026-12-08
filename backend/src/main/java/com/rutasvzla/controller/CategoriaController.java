package com.rutasvzla.controller;

import com.rutasvzla.model.Categoria;
import com.rutasvzla.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class CategoriaController {

    private final CategoriaRepository repo;

    @GetMapping
    public List<Categoria> listar() {
        return repo.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Categoria crear(@RequestBody Categoria categoria) {
        return repo.save(categoria);
    }

    @PutMapping("/{nombre}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> actualizar(@PathVariable String nombre, @RequestBody Categoria datos) {
        return repo.findById(nombre).map(cat -> {
            cat.setDescripcion(datos.getDescripcion());
            return ResponseEntity.ok(repo.save(cat));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{nombre}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable String nombre) {
        if (!repo.existsById(nombre)) return ResponseEntity.notFound().build();
        repo.deleteById(nombre);
        return ResponseEntity.noContent().build();
    }
}