package com.rutasvzla.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class CatalogoExternoController {

    @PersistenceContext
    private EntityManager entityManager;

    public record MunicipioDTO(String nombreEstado, String nombreMunicipio) {
    }

    public record HitoDTO(String nombreEstado, String nombreMunicipio, String nombreParroquia, Integer idHito,
            String nombreHito) {
    }

    @GetMapping("/municipios")
    public List<MunicipioDTO> listarMunicipios() {
        List<?> rows = entityManager.createNativeQuery(
                "SELECT nombre_estado, nombre_municipio FROM municipio ORDER BY nombre_estado, nombre_municipio")
                .getResultList();

        return rows.stream().map(row -> {
            Object[] r = (Object[]) row;
            return new MunicipioDTO((String) r[0], (String) r[1]);
        }).toList();
    }

    @GetMapping("/hitos")
    public List<HitoDTO> listarHitos() {
        List<?> rows = entityManager.createNativeQuery(
                "SELECT nombre_estado, nombre_municipio, nombre_parroquia, id_hito, nombre_hito " +
                        "FROM hito ORDER BY nombre_estado, nombre_municipio, nombre_parroquia, id_hito")
                .getResultList();

        return rows.stream().map(row -> {
            Object[] r = (Object[]) row;
            return new HitoDTO(
                    (String) r[0],
                    (String) r[1],
                    (String) r[2],
                    ((Number) r[3]).intValue(),
                    (String) r[4]);
        }).toList();
    }
}