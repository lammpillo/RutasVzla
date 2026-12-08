package com.rutasvzla.controller;

import com.rutasvzla.model.DetalleRutaParada;
import com.rutasvzla.model.RutaTuristica;
import com.rutasvzla.repository.RutaTuristicaRepository;
import com.rutasvzla.service.ModuloTurismoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rutas")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class RutaTuristicaController {

    private final RutaTuristicaRepository repo;
    private final ModuloTurismoService service;

    public record CrearRutaRequest(RutaTuristica ruta, DetalleRutaParada detalleInicial) {
    }

    public RutaTuristicaController(RutaTuristicaRepository repo, ModuloTurismoService service) {
        this.repo = repo;
        this.service = service;
    }

    @GetMapping
    public List<RutaTuristica> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RutaTuristica> obtener(@PathVariable Integer id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RutaTuristica crear(@RequestBody CrearRutaRequest req) {
        return service.crearRutaConDetalleInicial(req.ruta(), req.detalleInicial());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RutaTuristica> actualizar(@PathVariable Integer id, @RequestBody RutaTuristica datos) {
        if (!repo.existsById(id))
            return ResponseEntity.notFound().build();
        datos.setIdRuta(id);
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
