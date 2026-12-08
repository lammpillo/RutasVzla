package com.rutasvzla.controller;

import com.rutasvzla.model.Visitante;
import com.rutasvzla.service.VisitanteService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visitantes")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class VisitanteController {
    private final VisitanteService servicio;

    public VisitanteController(VisitanteService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping
    public List<Respuesta> listar() {
        return servicio.listar().stream().map(this::respuesta).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Respuesta registrar(@RequestBody Registro datos) {
        return respuesta(servicio.registrar(
                datos.tipoDoc(), datos.numeroDoc(), datos.contrasena(), datos.perfil()));
    }

    @GetMapping("/{tipoDoc}/{numeroDoc}")
    public Respuesta consultar(@PathVariable String tipoDoc, @PathVariable String numeroDoc) {
        return respuesta(servicio.consultar(tipoDoc, numeroDoc));
    }

    @PutMapping("/{tipoDoc}/{numeroDoc}")
    @PreAuthorize("hasRole('ADMIN')")
    public Respuesta actualizar(@PathVariable String tipoDoc, @PathVariable String numeroDoc,
            @RequestBody Visitante.Perfil perfil) {
        return respuesta(servicio.actualizar(tipoDoc, numeroDoc, perfil));
    }

    @DeleteMapping("/{tipoDoc}/{numeroDoc}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String tipoDoc, @PathVariable String numeroDoc) {
        servicio.eliminar(tipoDoc, numeroDoc);
    }

    private Respuesta respuesta(Visitante visitante) {
        return new Respuesta(visitante.getId().tipoDoc(), visitante.getId().numeroDoc(),
                visitante.perfil());
    }

    public record Registro(String tipoDoc, String numeroDoc, String contrasena,
                           Visitante.Perfil perfil) {}

    public record Respuesta(String tipoDoc, String numeroDoc, Visitante.Perfil perfil) {}
}
