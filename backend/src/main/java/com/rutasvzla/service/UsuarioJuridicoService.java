package com.rutasvzla.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.rutasvzla.model.ComercioAliado;
import com.rutasvzla.model.InstitucionEntePublico;
import com.rutasvzla.model.UsuarioJuridico;
import com.rutasvzla.repository.UsuarioJuridicoRepository;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioJuridicoService {

    private final UsuarioJuridicoRepository usuarioJuridicoRepo;
    private final PasswordEncoder passwordEncoder;

    @Data @Builder
    public static class SesionUsuarioJuridicoDTO {
        private String rif;
        private String tipoActor;     // "COMERCIO_ALIADO" o "INSTITUCION_PUBLICA"
        private String nombreVisible; // razonSocial o denomOficial
    }

    @Transactional(readOnly = true)
    public SesionUsuarioJuridicoDTO autenticar(String rif, String contrasenia) {
        UsuarioJuridico uj = usuarioJuridicoRepo.findById(rif)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales inválidas o RIF no registrado."
                ));

        if (!passwordEncoder.matches(contrasenia, uj.getContraseniaUj())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas.");
        }

        if (uj instanceof ComercioAliado comercio) {
            return SesionUsuarioJuridicoDTO.builder()
                    .rif(comercio.getRif())
                    .tipoActor("COMERCIO_ALIADO")
                    .nombreVisible(comercio.getRazonSocial())
                    .build();
        } else if (uj instanceof InstitucionEntePublico inst) {
            return SesionUsuarioJuridicoDTO.builder()
                    .rif(inst.getRif())
                    .tipoActor("INSTITUCION_PUBLICA")
                    .nombreVisible(inst.getDenomOficial())
                    .build();
        }

        throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "El usuario jurídico no posee un subtipo especializado válido."
        );
    }

    @Transactional
    public void actualizarContrasenia(String rif, String contraseniaActual, String contraseniaNueva) {
        if (contraseniaNueva == null || contraseniaNueva.length() < 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener al menos 6 caracteres."
            );
        }

        UsuarioJuridico uj = usuarioJuridicoRepo.findById(rif)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario jurídico no encontrado."
                ));

        if (!passwordEncoder.matches(contraseniaActual, uj.getContraseniaUj())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La contraseña actual no coincide.");
        }

        uj.setContraseniaUj(passwordEncoder.encode(contraseniaNueva));
        usuarioJuridicoRepo.save(uj);
    }
}