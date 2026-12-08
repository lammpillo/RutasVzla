package com.rutasvzla.service;

import com.rutasvzla.model.GuiaBaquiano;
import com.rutasvzla.model.GuiaBaquianoId;
import com.rutasvzla.repository.GuiaBaquianoRepository;
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GuiaBaquianoService {
    private final GuiaBaquianoRepository repositorio;
    private final EntityManager entityManager;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public GuiaBaquianoService(GuiaBaquianoRepository repositorio, EntityManager entityManager) {
        this.repositorio = repositorio;
        this.entityManager = entityManager;
    }

    @Transactional
    public Respuesta registrar(String numeroRtn, String codigoLicencia, String contrasena, GuiaBaquiano.Perfil perfil) {
        GuiaBaquianoId id = identificador(numeroRtn, codigoLicencia);
        validarPerfil(perfil);
        if (contrasena == null || contrasena.isBlank()
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria y admite hasta 72 bytes.");
        }

        GuiaBaquiano guia = new GuiaBaquiano(id, encoder.encode(contrasena), perfil);
        try {
            entityManager.persist(guia);
            entityManager.flush();
        } catch (RuntimeException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe un guía con ese RTN y código de licencia.");
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar el guía.");
        }
        return respuesta(guia);
    }

    @Transactional(readOnly = true)
    public List<Respuesta> listar() {
        return repositorio.findAll().stream().map(this::respuesta).toList();
    }

    @Transactional(readOnly = true)
    public Respuesta consultar(String numeroRtn, String codigoLicencia) {
        return respuesta(buscar(identificador(numeroRtn, codigoLicencia)));
    }

    @Transactional
    public Respuesta actualizar(String numeroRtn, String codigoLicencia, GuiaBaquiano.Perfil perfil) {
        validarPerfil(perfil);
        GuiaBaquiano guia = buscar(identificador(numeroRtn, codigoLicencia));
        guia.actualizarPerfil(perfil);
        return respuesta(guia);
    }

    @Transactional
    public void eliminar(String numeroRtn, String codigoLicencia) {
        try {
            repositorio.delete(buscar(identificador(numeroRtn, codigoLicencia)));
        } catch (RuntimeException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && "23503".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "El guía tiene registros asociados y no puede eliminarse.");
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el guía.");
        }
    }

    private Respuesta respuesta(GuiaBaquiano guia) {
        return new Respuesta(guia.getId().numeroRtn(), guia.getId().codigoLicencia(), guia.perfil());
    }

    public record Respuesta(String numeroRtn, String codigoLicencia, GuiaBaquiano.Perfil perfil) {}

    private GuiaBaquiano buscar(GuiaBaquianoId id) {
        return repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "GuiaBaquiano no encontrado."));
    }

    private GuiaBaquianoId identificador(String numeroRtn, String codigoLicencia) {
        if (numeroRtn == null || numeroRtn.isBlank()
                || codigoLicencia == null || codigoLicencia.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El RTN y el código de licencia son obligatorios.");
        }
        return new GuiaBaquianoId(numeroRtn.strip(), codigoLicencia.strip());
    }

    private void validarPerfil(GuiaBaquiano.Perfil perfil) {
        if (perfil == null || (perfil.aniosTrayectoria() != null && perfil.aniosTrayectoria() < 0)
                || (perfil.tarifaHorarioServicio() != null
                    && (perfil.tarifaHorarioServicio().signum() <= 0
                        || perfil.tarifaHorarioServicio().compareTo(new java.math.BigDecimal("10000000000")) >= 0
                        || perfil.tarifaHorarioServicio().stripTrailingZeros().scale() > 2))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Perfil inválido. La trayectoria debe ser no negativa y la tarifa positiva con hasta dos decimales.");
        }
        validarValores(perfil.idiomas());
        validarValores(perfil.especialidades());
    }

    private void validarValores(Set<String> valores) {
        if (valores != null && valores.stream().anyMatch(v -> v == null || v.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los idiomas y las especialidades deben tener valores no vacíos.");
        }
    }
}
