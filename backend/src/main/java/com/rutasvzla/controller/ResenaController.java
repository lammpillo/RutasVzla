package com.rutasvzla.controller;

import com.rutasvzla.service.ResenaService;
import com.rutasvzla.service.ResenaService.Registro;
import com.rutasvzla.service.ResenaService.Resena;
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
@RequestMapping("/api/resenas")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class ResenaController {
    private final ResenaService servicio;

    public ResenaController(ResenaService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Resena registrar(@RequestBody Registro datos) {
        return servicio.registrar(datos);
    }

    @GetMapping("/{codigoResena}")
    public Resena consultar(@PathVariable String codigoResena) {
        return servicio.consultar(codigoResena);
    }
}