package com.rutasvzla.controller;

import com.rutasvzla.model.DetalleRutaParada;
import com.rutasvzla.model.DetalleRutaParadaId;
import com.rutasvzla.repository.DetalleRutaParadaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/detalles-ruta")
@CrossOrigin(origins = "*")
public class DetalleRutaParadaController {

    private final DetalleRutaParadaRepository repo;

    public DetalleRutaParadaController(DetalleRutaParadaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<DetalleRutaParada> listarTodos() {
        return repo.findAll();
    }

    @GetMapping("/ruta/{idRuta}")
    public List<DetalleRutaParada> listarPorRuta(@PathVariable Integer idRuta) {
        return repo.findByIdIdRutaOrderByIdNumeroSecuenciaAsc(idRuta);
    }

    @PostMapping
    public DetalleRutaParada crear(@RequestBody DetalleRutaParada detalle) {
        return repo.save(detalle);
    }

    @PutMapping("/{idRuta}/{secuencia}")
    public ResponseEntity<DetalleRutaParada> actualizar(@PathVariable Integer idRuta,
            @PathVariable Integer secuencia,
            @RequestBody DetalleRutaParada datos) {
        DetalleRutaParadaId pk = new DetalleRutaParadaId(idRuta, secuencia);
        if (!repo.existsById(pk))
            return ResponseEntity.notFound().build();
        datos.setId(pk);
        return ResponseEntity.ok(repo.save(datos));
    }

    @DeleteMapping("/{idRuta}/{secuencia}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer idRuta, @PathVariable Integer secuencia) {
        DetalleRutaParadaId pk = new DetalleRutaParadaId(idRuta, secuencia);
        if (!repo.existsById(pk))
            return ResponseEntity.notFound().build();
        repo.deleteById(pk);
        return ResponseEntity.noContent().build();
    }
}
