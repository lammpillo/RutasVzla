package com.rutasvzla.controller;

import com.rutasvzla.model.ComercioAliado;
import com.rutasvzla.model.InstitucionEntePublico;
import com.rutasvzla.service.ComercioAliadoService;
import com.rutasvzla.service.InstitucionEntePublicoService;
import com.rutasvzla.service.UsuarioJuridicoService;
import com.rutasvzla.service.UsuarioJuridicoService.SesionUsuarioJuridicoDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/modulo-d/usuarios-juridicos")
@CrossOrigin(origins = "*")
public class UsuarioJuridicoController {

    private final UsuarioJuridicoService usuarioJuridicoService;
    private final ComercioAliadoService comercioService;
    private final InstitucionEntePublicoService institucionService;

    public UsuarioJuridicoController(
            UsuarioJuridicoService usuarioJuridicoService,
            ComercioAliadoService comercioService,
            InstitucionEntePublicoService institucionService) {
        this.usuarioJuridicoService = usuarioJuridicoService;
        this.comercioService = comercioService;
        this.institucionService = institucionService;
    }

    public record LoginRequest(String rif, String contrasenia) {}
    public record CambioContraseniaRequest(String contraseniaActual, String contraseniaNueva) {}
    public record CanjeComercioRequest(String codigoVerificacion) {}

    // --- SUPERTIPO ISA: AUTENTICACIÓN Y GESTIÓN DE CREDENCIALES ---
    @PostMapping("/login")
    public ResponseEntity<SesionUsuarioJuridicoDTO> autenticar(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(usuarioJuridicoService.autenticar(req.rif(), req.contrasenia()));
    }

    @PatchMapping("/{rif}/contrasenia")
    public ResponseEntity<Map<String, String>> actualizarContrasenia(
            @PathVariable String rif,
            @RequestBody CambioContraseniaRequest req) {
        usuarioJuridicoService.actualizarContrasenia(rif, req.contraseniaActual(), req.contraseniaNueva());
        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente."));
    }

    // --- SUBTIPO A: COMERCIOS ALIADOS ---
    @PostMapping("/comercios")
    public ResponseEntity<ComercioAliado> registrarComercio(@RequestBody ComercioAliado comercio) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comercioService.registrarComercio(comercio));
    }

    @GetMapping("/comercios")
    public ResponseEntity<List<ComercioAliado>> listarComercios() {
        return ResponseEntity.ok(comercioService.listarTodos());
    }

    @PutMapping("/comercios/{rif}")
    public ResponseEntity<ComercioAliado> actualizarComercio(
            @PathVariable String rif,
            @RequestBody ComercioAliado datos) {
        return ResponseEntity.ok(comercioService.actualizarComercio(rif, datos));
    }

    // Canje de Credencial Digital validado por Comercio Aliado (Integración Módulo C)
    @PostMapping("/comercios/{rif}/canjear-credencial")
    public ResponseEntity<Map<String, String>> canjearCredencial(
            @PathVariable String rif,
            @RequestBody CanjeComercioRequest req) {
        String fechaCanje = comercioService.canjearCredencialPorComercio(req.codigoVerificacion(), rif);
        return ResponseEntity.ok(Map.of(
                "mensaje", "Credencial canjeada exitosamente por el comercio aliado.",
                "fechaHoraCanje", fechaCanje
        ));
    }

    // --- SUBTIPO B: INSTITUCIONES / ENTES PÚBLICOS ---
    @PostMapping("/instituciones")
    public ResponseEntity<InstitucionEntePublico> registrarInstitucion(@RequestBody InstitucionEntePublico inst) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(institucionService.registrarInstitucion(inst));
    }

    @GetMapping("/instituciones")
    public ResponseEntity<List<InstitucionEntePublico>> listarInstituciones() {
        return ResponseEntity.ok(institucionService.listarTodas());
    }

    @PutMapping("/instituciones/{rif}")
    public ResponseEntity<InstitucionEntePublico> actualizarInstitucion(
            @PathVariable String rif,
            @RequestBody InstitucionEntePublico datos) {
        return ResponseEntity.ok(institucionService.actualizarInstitucion(rif, datos));
    }
}