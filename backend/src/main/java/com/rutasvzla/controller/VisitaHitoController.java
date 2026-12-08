package com.rutasvzla.controller;

import com.rutasvzla.service.VisitaHitoService;
import com.rutasvzla.service.VisitaHitoService.Visita;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visitas-hito")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class VisitaHitoController {
    private final VisitaHitoService servicio;

    public VisitaHitoController(VisitaHitoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Visita registrar(@RequestBody Visita datos) {
        return servicio.registrar(datos);
    }

    @GetMapping("/{tipoDoc}/{numeroDoc}")
    public List<Visita> consultar(@PathVariable String tipoDoc, @PathVariable String numeroDoc) {
        return servicio.consultar(tipoDoc, numeroDoc);
    }
}
