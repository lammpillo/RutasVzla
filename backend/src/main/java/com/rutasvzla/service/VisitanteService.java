package com.rutasvzla.service;

import com.rutasvzla.model.Visitante;
import com.rutasvzla.model.VisitanteId;
import com.rutasvzla.repository.VisitanteRepository;
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VisitanteService {
    private final VisitanteRepository repositorio;
    private final EntityManager entityManager;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public VisitanteService(VisitanteRepository repositorio, EntityManager entityManager) {
        this.repositorio = repositorio;
        this.entityManager = entityManager;
    }

    @Transactional
    public Visitante registrar(String tipo, String numero, String contrasena, Visitante.Perfil perfil) {
        VisitanteId id = documento(tipo, numero);
        validarPerfil(perfil);
        if (contrasena == null || contrasena.isBlank()
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria y admite hasta 72 bytes.");
        }

        Visitante visitante = new Visitante(id, encoder.encode(contrasena), perfil);
        try {
            entityManager.persist(visitante);
            entityManager.flush();
        } catch (RuntimeException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe un visitante con ese documento.");
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar el visitante.");
        }
        return visitante;
    }

    @Transactional(readOnly = true)
    public List<Visitante> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Visitante consultar(String tipo, String numero) {
        return buscar(documento(tipo, numero));
    }

    @Transactional
    public Visitante actualizar(String tipo, String numero, Visitante.Perfil perfil) {
        validarPerfil(perfil);
        Visitante visitante = buscar(documento(tipo, numero));
        visitante.actualizarPerfil(perfil);
        return visitante;
    }

    @Transactional
    public void eliminar(String tipo, String numero) {
        try {
            repositorio.delete(buscar(documento(tipo, numero)));
        } catch (RuntimeException error) {
            for (Throwable causa = error; causa != null; causa = causa.getCause()) {
                if (causa instanceof SQLException sql && "23503".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "El visitante tiene registros asociados y no puede eliminarse.");
                }
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo eliminar el visitante.");
        }
    }

    private Visitante buscar(VisitanteId id) {
        return repositorio.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Visitante no encontrado."));
    }

    private VisitanteId documento(String tipo, String numero) {
        String tipoNormalizado = tipo == null ? "" : tipo.strip().toLowerCase(Locale.ROOT);
        if ((!tipoNormalizado.equals("cédula") && !tipoNormalizado.equals("pasaporte"))
                || numero == null || numero.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Documento inválido.");
        }
        return new VisitanteId(tipoNormalizado, numero.strip());
    }

    private void validarPerfil(Visitante.Perfil perfil) {
        if (perfil == null || perfil.nombres() == null || perfil.nombres().isBlank()
                || perfil.apellidos() == null || perfil.apellidos().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Los nombres y apellidos son obligatorios.");
        }
    }
}
