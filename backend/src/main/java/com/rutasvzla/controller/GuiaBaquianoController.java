package com.rutasvzla.controller;

import com.rutasvzla.model.GuiaBaquiano;
import com.rutasvzla.service.GuiaBaquianoService;
import com.rutasvzla.service.GuiaBaquianoService.Respuesta;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/guias-baquianos")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class GuiaBaquianoController {
    private final GuiaBaquianoService servicio;

    public GuiaBaquianoController(GuiaBaquianoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Respuesta> listar() {
        return servicio.listar();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Respuesta registrar(@RequestBody Registro datos) {
        return servicio.registrar(
                datos.numeroRtn(), datos.codigoLicencia(), datos.contrasena(), datos.perfil());
    }

    @GetMapping("/{numeroRtn}/{codigoLicencia}")
    public Respuesta consultar(@PathVariable String numeroRtn, @PathVariable String codigoLicencia) {
        return servicio.consultar(numeroRtn, codigoLicencia);
    }

    @PutMapping("/{numeroRtn}/{codigoLicencia}")
    @PreAuthorize("hasRole('ADMIN')")
    public Respuesta actualizar(@PathVariable String numeroRtn, @PathVariable String codigoLicencia,
            @RequestBody GuiaBaquiano.Perfil perfil) {
        return servicio.actualizar(numeroRtn, codigoLicencia, perfil);
    }

    @DeleteMapping("/{numeroRtn}/{codigoLicencia}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String numeroRtn, @PathVariable String codigoLicencia) {
        servicio.eliminar(numeroRtn, codigoLicencia);
    }

    public record Registro(String numeroRtn, String codigoLicencia, String contrasena,
                           GuiaBaquiano.Perfil perfil) {}

}
