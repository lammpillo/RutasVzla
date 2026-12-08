package com.rutasvzla.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.rutasvzla.model.InstitucionEntePublico;
import com.rutasvzla.repository.InstitucionEntePublicoRepository;
import com.rutasvzla.repository.UsuarioJuridicoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InstitucionEntePublicoService {

    private final UsuarioJuridicoRepository usuarioJuridicoRepo;
    private final InstitucionEntePublicoRepository institucionRepo;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> NIVELES_VALIDOS = Set.of("nacional", "estadal", "municipal", "parroquial");

    @Transactional
    public InstitucionEntePublico registrarInstitucion(InstitucionEntePublico inst) {
        if (inst.getRif() == null || !inst.getRif().matches("^[GJ]-[0-9]{8}-[0-9]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de RIF institucional inválido.");
        }
        // Restricción 30: Partición disjunta en UsuarioJuridico
        if (usuarioJuridicoRepo.existsByRif(inst.getRif())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El RIF ya está registrado como Usuario Jurídico (Comercio o Institución).");
        }
        if (institucionRepo.existsByDenomOficial(inst.getDenomOficial())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La denominación oficial ya existe.");
        }
        if (!NIVELES_VALIDOS.contains(inst.getNivelTerritorialComp())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel territorial no válido.");
        }
        inst.setContraseniaUj(passwordEncoder.encode(inst.getContraseniaUj()));
        return institucionRepo.save(inst);
    }

    @Transactional(readOnly = true)
    public List<InstitucionEntePublico> listarTodas() {
        return institucionRepo.findAll();
    }

    @Transactional
    public InstitucionEntePublico actualizarInstitucion(String rif, InstitucionEntePublico datos) {
        InstitucionEntePublico existente = institucionRepo.findById(rif)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Institución pública no encontrada."));

        if (!NIVELES_VALIDOS.contains(datos.getNivelTerritorialComp())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nivel territorial no válido.");
        }

        existente.setNivelTerritorialComp(datos.getNivelTerritorialComp());
        existente.setNombreFuncEnlace(datos.getNombreFuncEnlace());
        existente.setDecretoAdscripPatrim(datos.getDecretoAdscripPatrim());
        return institucionRepo.save(existente);
    }
}