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
    public ResponseEntity<?> crear(@RequestBody Categoria categoria) {
        if (categoria == null || categoria.getNombreCategoria() == null || categoria.getNombreCategoria().isBlank()
                || categoria.getDescripcion() == null || categoria.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().body("El nombre y la descripción de la categoría son obligatorios.");
        }
        String nombre = categoria.getNombreCategoria().trim();
        if (repo.existsById(nombre)) {
            return ResponseEntity.status(409).body("La categoría '" + nombre + "' ya existe.");
        }
        categoria.setNombreCategoria(nombre);
        categoria.setDescripcion(categoria.getDescripcion().trim());
        return ResponseEntity.ok(repo.save(categoria));
    }

    @PutMapping("/{nombre}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizar(@PathVariable String nombre, @RequestBody Categoria datos) {
        if (datos == null || datos.getDescripcion() == null || datos.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().body("La descripción de la categoría es obligatoria.");
        }
        return repo.findById(nombre).map(cat -> {
            cat.setDescripcion(datos.getDescripcion().trim());
            return ResponseEntity.ok((Object) repo.save(cat));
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