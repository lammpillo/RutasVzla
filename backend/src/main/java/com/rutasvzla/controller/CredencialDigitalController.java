package com.rutasvzla.controller;

import com.rutasvzla.service.CredencialDigitalService;
import com.rutasvzla.service.CredencialDigitalService.CanjeGuia;
import com.rutasvzla.service.CredencialDigitalService.Credencial;
import com.rutasvzla.service.CredencialDigitalService.Emision;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.rutasvzla.service.CredencialDigitalService.CanjeComercio;

@RestController
@RequestMapping("/api/credenciales")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class CredencialDigitalController {
    private final CredencialDigitalService servicio;

    public CredencialDigitalController(CredencialDigitalService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Credencial emitir(@RequestBody Emision datos) {
        return servicio.emitir(datos);
    }

    @GetMapping("/{codigo}")
    public Credencial consultar(@PathVariable String codigo) {
        return servicio.consultar(codigo);
    }

    @PostMapping("/{codigo}/canje")
    @PreAuthorize("hasRole('ADMIN')")
    public Credencial canjear(@PathVariable String codigo, @RequestBody CanjeGuia datos) {
        return servicio.canjear(codigo, datos);
    }

    @PostMapping("/{codigo}/canje-comercio")
    @PreAuthorize("hasRole('ADMIN')")
    public Credencial canjearPorComercio(
            @PathVariable String codigo, @RequestBody CanjeComercio datos) {
        return servicio.canjearPorComercio(codigo, datos);
    }
}
