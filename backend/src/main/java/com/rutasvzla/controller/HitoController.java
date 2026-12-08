package com.rutasvzla.controller;

import com.rutasvzla.model.Categoria;
import com.rutasvzla.model.Hito;
import com.rutasvzla.model.HitoId;
import com.rutasvzla.model.ParroquiaId;
import com.rutasvzla.repository.CategoriaRepository;
import com.rutasvzla.repository.HitoRepository;
import com.rutasvzla.repository.ParroquiaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/hitos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','LECTOR')")
public class HitoController {

    private static final Set<String> ESTADOS_OPERATIVOS_VALIDOS = Set.of(
            "operativo", "en_restauracion", "cerrado_temporalmente", "inactivo"
    );

    private final HitoRepository repo;
    private final ParroquiaRepository parroquiaRepo;
    private final CategoriaRepository categoriaRepo;

    @GetMapping
    public List<Hito> listar() {
        return repo.findAll();
    }

    @GetMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    public ResponseEntity<Hito> obtener(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito) {
        return repo.findById(new HitoId(estado, municipio, parroquia, idHito))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> crear(@RequestBody Hito hito) {
        if (hito == null || hito.getId() == null
                || hito.getId().getNombreEstado() == null || hito.getId().getNombreEstado().isBlank()
                || hito.getId().getNombreMunicipio() == null || hito.getId().getNombreMunicipio().isBlank()
                || hito.getId().getNombreParroquia() == null || hito.getId().getNombreParroquia().isBlank()
                || hito.getId().getIdHito() == null || hito.getId().getIdHito() <= 0) {
            return ResponseEntity.badRequest().body("La ubicación territorial y un ID de hito positivo (> 0) son obligatorios.");
        }

        ParroquiaId parId = new ParroquiaId(
                hito.getId().getNombreEstado().trim(),
                hito.getId().getNombreMunicipio().trim(),
                hito.getId().getNombreParroquia().trim()
        );
        if (!parroquiaRepo.existsById(parId)) {
            return ResponseEntity.badRequest().body("La parroquia especificada no existe.");
        }

        HitoId hitoId = new HitoId(parId.getNombreEstado(), parId.getNombreMunicipio(), parId.getNombreParroquia(), hito.getId().getIdHito());
        if (repo.existsById(hitoId)) {
            return ResponseEntity.status(409).body("Ya existe un hito con ID " + hitoId.getIdHito() + " en esa parroquia.");
        }
        hito.setId(hitoId);

        String error = validarCamposHito(hito);
        if (error != null) {
            return ResponseEntity.badRequest().body(error);
        }

        Set<Categoria> categoriasValidas = resolverCategorias(hito.getCategorias());
        if (categoriasValidas == null) {
            return ResponseEntity.badRequest().body("Una o más categorías seleccionadas no existen.");
        }
        hito.setCategorias(categoriasValidas);

        return ResponseEntity.ok(repo.save(hito));
    }

    @PutMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<?> actualizar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito,
            @RequestBody Hito datos) {
        HitoId id = new HitoId(estado, municipio, parroquia, idHito);
        return repo.findById(id).map(hito -> {
            String error = validarCamposHito(datos);
            if (error != null) {
                return ResponseEntity.badRequest().body((Object) error);
            }
            Set<Categoria> categoriasValidas = resolverCategorias(datos.getCategorias());
            if (categoriasValidas == null) {
                return ResponseEntity.badRequest().body((Object) "Una o más categorías seleccionadas no existen.");
            }

            hito.setNombreHito(datos.getNombreHito().trim());
            hito.setLatitudHito(datos.getLatitudHito());
            hito.setLongitudHito(datos.getLongitudHito());
            hito.setElevacion(datos.getElevacion());
            hito.setLibreAcceso(datos.getLibreAcceso());
            hito.setHoraApertura(Boolean.TRUE.equals(datos.getLibreAcceso()) ? null : datos.getHoraApertura());
            hito.setHoraCierre(Boolean.TRUE.equals(datos.getLibreAcceso()) ? null : datos.getHoraCierre());
            hito.setEstadoOperativo(datos.getEstadoOperativo());
            hito.setCategorias(categoriasValidas);
            return ResponseEntity.ok((Object) repo.save(hito));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{estado}/{municipio}/{parroquia}/{idHito}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(
            @PathVariable String estado, @PathVariable String municipio,
            @PathVariable String parroquia, @PathVariable Integer idHito) {
        HitoId id = new HitoId(estado, municipio, parroquia, idHito);
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private String validarCamposHito(Hito h) {
        if (h == null || h.getNombreHito() == null || h.getNombreHito().isBlank()) {
            return "El nombre del hito es obligatorio.";
        }
        h.setNombreHito(h.getNombreHito().trim());

        if (h.getLatitudHito() == null
                || h.getLatitudHito().compareTo(new BigDecimal("-90")) < 0
                || h.getLatitudHito().compareTo(new BigDecimal("90")) > 0) {
            return "La latitud debe estar entre -90 y 90.";
        }
        if (h.getLongitudHito() == null
                || h.getLongitudHito().compareTo(new BigDecimal("-180")) < 0
                || h.getLongitudHito().compareTo(new BigDecimal("180")) > 0) {
            return "La longitud debe estar entre -180 y 180.";
        }
        if (h.getElevacion() == null) {
            return "La elevación es obligatoria.";
        }
        if (h.getEstadoOperativo() == null || !ESTADOS_OPERATIVOS_VALIDOS.contains(h.getEstadoOperativo())) {
            return "Estado operativo inválido. Valores permitidos: operativo, en_restauracion, cerrado_temporalmente, inactivo.";
        }
        boolean libre = Boolean.TRUE.equals(h.getLibreAcceso());
        h.setLibreAcceso(libre);
        if (libre) {
            h.setHoraApertura(null);
            h.setHoraCierre(null);
        } else {
            if (h.getHoraApertura() == null || h.getHoraCierre() == null) {
                return "Cuando el hito no es de libre acceso, debe indicar hora de apertura y hora de cierre.";
            }
            if (!h.getHoraCierre().isAfter(h.getHoraApertura())) {
                return "La hora de cierre debe ser posterior a la hora de apertura.";
            }
        }
        if (h.getCategorias() == null || h.getCategorias().isEmpty()) {
            return "El hito debe tener al menos una categoría asignada (participación total).";
        }
        return null;
    }

    private Set<Categoria> resolverCategorias(Set<Categoria> entradas) {
        Set<Categoria> resultado = new HashSet<>();
        for (Categoria c : entradas) {
            if (c == null || c.getNombreCategoria() == null) return null;
            var encontrada = categoriaRepo.findById(c.getNombreCategoria());
            if (encontrada.isEmpty()) return null;
            resultado.add(encontrada.get());
        }
        return resultado;
    }
}