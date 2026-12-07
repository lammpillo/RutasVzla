package com.rutasvzla.service;

import com.rutasvzla.model.ExperienciaPromocional;
import com.rutasvzla.model.ExperienciaPromocionalHito;
import com.rutasvzla.model.ExperienciaPromocionalHitoId;
import com.rutasvzla.model.ExperienciaPromocionalId;
import com.rutasvzla.repository.ExperienciaPromocionalHitoRepository;
import com.rutasvzla.repository.ExperienciaPromocionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExperienciaPromocionalHitoService {

    private final ExperienciaPromocionalRepository experienciaRepo;
    private final ExperienciaPromocionalHitoRepository expHitoRepo;

    @Transactional
    public ExperienciaPromocionalHito asociarHito(
            ExperienciaPromocionalHitoId hitoId,
            String rifSolicitante,
            boolean esAdmin) {

        ExperienciaPromocionalId expId = new ExperienciaPromocionalId(
                hitoId.getTituloExperiencia(), hitoId.getFechaActivacion()
        );
        ExperienciaPromocional exp = experienciaRepo.findById(expId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada."));

        if (!esAdmin && !exp.getComercioAliado().getRif().equals(rifSolicitante)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tiene permisos para modificar los hitos de esta promoción.");
        }
        if (!experienciaRepo.existsHito(
                hitoId.getNombreEstado(), hitoId.getNombreMunicipio(), hitoId.getNombreParroquia(), hitoId.getIdHito())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El hito indicado no existe.");
        }
        if (expHitoRepo.existsById(hitoId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El hito ya se encuentra incluido en esta experiencia.");
        }

        ExperienciaPromocionalHito vinculo = ExperienciaPromocionalHito.builder()
                .id(hitoId)
                .experiencia(exp)
                .build();

        return expHitoRepo.save(vinculo);
    }

    @Transactional
    public void desvincularHito(
            ExperienciaPromocionalHitoId hitoId,
            String rifSolicitante,
            boolean esAdmin) {

        ExperienciaPromocionalId expId = new ExperienciaPromocionalId(
                hitoId.getTituloExperiencia(), hitoId.getFechaActivacion()
        );
        ExperienciaPromocional exp = experienciaRepo.findById(expId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada."));

        if (!esAdmin && !exp.getComercioAliado().getRif().equals(rifSolicitante)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tiene permisos para modificar los hitos de esta promoción.");
        }
        if (!expHitoRepo.existsById(hitoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "El hito indicado no está vinculado a esta experiencia.");
        }
        if (exp.getHitosIncluidos().size() <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se puede desvincular el único hito de la experiencia promocional.");
        }

        exp.getHitosIncluidos().removeIf(h -> h.getId().equals(hitoId));
        expHitoRepo.deleteById(hitoId);
    }

    @Transactional(readOnly = true)
    public List<ExperienciaPromocionalHitoId> listarHitosDeExperiencia(ExperienciaPromocionalId expId) {
        ExperienciaPromocional exp = experienciaRepo.findById(expId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada."));

        return exp.getHitosIncluidos().stream()
                .map(ExperienciaPromocionalHito::getId)
                .toList();
    }
}