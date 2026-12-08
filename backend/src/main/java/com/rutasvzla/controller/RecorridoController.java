package com.rutasvzla.controller;

import com.rutasvzla.service.RecorridoService;
import com.rutasvzla.service.RecorridoService.Adscripcion;
import com.rutasvzla.service.RecorridoService.Cierre;
import com.rutasvzla.service.RecorridoService.Recorrido;
import com.rutasvzla.service.RecorridoService.Registro;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class RecorridoController {
    private final RecorridoService servicio;

    public RecorridoController(RecorridoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/adscripciones")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Adscripcion adscribir(@RequestBody Adscripcion datos) {
        return servicio.adscribir(datos);
    }

    @GetMapping("/adscripciones/{idRuta}")
    public List<Adscripcion> consultarAdscripciones(@PathVariable int idRuta) {
        return servicio.consultarAdscripciones(idRuta);
    }

    @DeleteMapping("/adscripciones/{idRuta}/{numeroRtn}/{codigoLicencia}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desadscribir(@PathVariable int idRuta, @PathVariable String numeroRtn,
                            @PathVariable String codigoLicencia) {
        servicio.desadscribir(idRuta, numeroRtn, codigoLicencia);
    }

    @GetMapping("/recorridos")
    public List<Recorrido> listar() {
        return servicio.listar();
    }

    @PostMapping("/recorridos")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Recorrido registrar(@RequestBody Registro datos) {
        return servicio.registrar(datos);
    }

    @GetMapping("/recorridos/{idRuta}/{tipoDoc}/{numeroDoc}")
    public List<Recorrido> consultar(@PathVariable int idRuta, @PathVariable String tipoDoc,
                                     @PathVariable String numeroDoc) {
        return servicio.consultar(idRuta, tipoDoc, numeroDoc);
    }

    @PutMapping("/recorridos/{idRuta}/{tipoDoc}/{numeroDoc}/completar")
    @PreAuthorize("hasRole('ADMIN')")
    public Recorrido completar(@PathVariable int idRuta, @PathVariable String tipoDoc,
                                @PathVariable String numeroDoc, @RequestBody Cierre datos) {
        return servicio.completar(idRuta, tipoDoc, numeroDoc, datos);
    }

    @DeleteMapping("/recorridos")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@RequestParam int idRuta, @RequestParam String tipoDoc,
                         @RequestParam String numeroDoc,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fechaInicio) {
        servicio.eliminar(idRuta, tipoDoc, numeroDoc, fechaInicio);
    }
}
