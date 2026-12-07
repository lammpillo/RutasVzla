package com.rutasvzla.service;

import com.rutasvzla.model.*;
import com.rutasvzla.repository.ComercioAliadoRepository;
import com.rutasvzla.repository.ExperienciaPromocionalRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExperienciaPromocionalService {

    private final ExperienciaPromocionalRepository experienciaRepo;
    private final ComercioAliadoRepository comercioRepo;

    @Data @Builder
    public static class CatalogoOfertaDTO {
        private String titulo;
        private LocalDate fechaActivacion;
        private LocalDate fechaVencimiento;
        private String descripcion;
        private BigDecimal precioOriginal;
        private BigDecimal porcentajeDescuento;
        private BigDecimal precioFinal;
        private int cupoMaximo;
        private int cuposDisponibles;
        private String etiquetaDisponibilidad; // "Disponible" o "Agotado"
        private String codigoPromocional;
    }

    public interface ReporteRendimientoPromocionDTO {
        String getTituloPromocion();
        String getHitoAsociado();
        Integer getCupoMaximo();
        Integer getCuposCanjeados();
        BigDecimal getPrecioOferta();
        BigDecimal getPorcentajeAgotamiento();
    }

    // HU-PROM-001: CREATE
    @Transactional
    public ExperienciaPromocional crearExperiencia(
            ExperienciaPromocional exp,
            String rifComercio,
            List<ExperienciaPromocionalHitoId> hitosIds) {

        if (hitosIds == null || hitosIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La experiencia promocional debe vincularse obligatoriamente a al menos un hito.");
        }
        if (experienciaRepo.existsById(exp.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Ya existe una experiencia con el mismo título y fecha de activación.");
        }
        if (exp.getCodigoPromocional() != null &&
            experienciaRepo.existsByCodigoPromocional(exp.getCodigoPromocional())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El código promocional ya existe en el sistema.");
        }
        if (!exp.getFechaVencimiento().isAfter(exp.getId().getFechaActivacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La fecha de vencimiento debe ser estrictamente posterior a la de activación.");
        }
        if (exp.getPorcentajeDescuento().compareTo(BigDecimal.ZERO) < 0 ||
            exp.getPorcentajeDescuento().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El porcentaje de descuento debe estar entre 0 y 100.");
        }
        if (exp.getPrecioTotal().compareTo(BigDecimal.ZERO) < 0 || exp.getCupoMaximo() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El precio no puede ser negativo y el cupo máximo debe ser al menos 1.");
        }

        ComercioAliado comercio = comercioRepo.findById(rifComercio)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comercio aliado no encontrado."));

        if (!experienciaRepo.existsRutaTuristica(exp.getIdRuta())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La ruta turística indicada no existe.");
        }
        if (!experienciaRepo.existsGuiaBaquiano(exp.getNumeroRtnGuia(), exp.getCodigoLicenciaGuia())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El guía baquiano indicado no existe.");
        }

        exp.setComercioAliado(comercio);
        exp.setEstado("activa");

        for (ExperienciaPromocionalHitoId hId : hitosIds) {
            if (!experienciaRepo.existsHito(
                    hId.getNombreEstado(), hId.getNombreMunicipio(), hId.getNombreParroquia(), hId.getIdHito())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Uno de los hitos asociados no existe en la base de datos.");
            }
            hId.setTituloExperiencia(exp.getId().getTitulo());
            hId.setFechaActivacion(exp.getId().getFechaActivacion());
            exp.getHitosIncluidos().add(
                ExperienciaPromocionalHito.builder().id(hId).experiencia(exp).build()
            );
        }

        return experienciaRepo.save(exp);
    }

    // HU-PROM-002: READ catálogo vigente
    @Transactional(readOnly = true)
    public List<CatalogoOfertaDTO> consultarCatalogoVigente(LocalDate fechaConsulta) {
        LocalDate hoy = (fechaConsulta != null) ? fechaConsulta : LocalDate.now();
        List<ExperienciaPromocional> vigentes = experienciaRepo.findVigentesEnFecha(hoy);

        return vigentes.stream().map(exp -> {
            int canjeados = experienciaRepo.contarCuposCanjeadosPorExperiencia(
                exp.getId().getTitulo(), exp.getId().getFechaActivacion()
            );
            int disponibles = Math.max(0, exp.getCupoMaximo() - canjeados);
            BigDecimal factorDesc = BigDecimal.ONE.subtract(
                exp.getPorcentajeDescuento().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );
            BigDecimal precioFinal = exp.getPrecioTotal().multiply(factorDesc).setScale(2, RoundingMode.HALF_UP);

            return CatalogoOfertaDTO.builder()
                .titulo(exp.getId().getTitulo())
                .fechaActivacion(exp.getId().getFechaActivacion())
                .fechaVencimiento(exp.getFechaVencimiento())
                .descripcion(exp.getDescripcion())
                .precioOriginal(exp.getPrecioTotal())
                .porcentajeDescuento(exp.getPorcentajeDescuento())
                .precioFinal(precioFinal)
                .cupoMaximo(exp.getCupoMaximo())
                .cuposDisponibles(disponibles)
                .etiquetaDisponibilidad(disponibles == 0 ? "Agotado" : "Disponible")
                .codigoPromocional(exp.getCodigoPromocional())
                .build();
        }).toList();
    }

    // HU-PROM-003: UPDATE
    @Transactional
    public ExperienciaPromocional actualizarExperiencia(
            ExperienciaPromocionalId id,
            ExperienciaPromocional cambios,
            String rifSolicitante,
            boolean esAdmin) {

        ExperienciaPromocional existente = experienciaRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada."));

        if (!esAdmin && !existente.getComercioAliado().getRif().equals(rifSolicitante)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo el comercio creador o el administrador pueden modificar esta promoción.");
        }
        if (cambios.getCodigoPromocional() != null &&
            !cambios.getCodigoPromocional().equals(existente.getCodigoPromocional())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "No se permite modificar el código promocional original.");
        }
        if (!cambios.getFechaVencimiento().isAfter(existente.getId().getFechaActivacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "La nueva fecha de vencimiento debe ser posterior a la fecha de activación.");
        }

        int cuposCanjeados = experienciaRepo.contarCuposCanjeadosPorExperiencia(
            id.getTitulo(), id.getFechaActivacion()
        );
        if (cambios.getCupoMaximo() < cuposCanjeados) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El nuevo cupo máximo (" + cambios.getCupoMaximo() + ") no puede ser menor a los cupos ya canjeados (" + cuposCanjeados + ").");
        }

        existente.setDescripcion(cambios.getDescripcion());
        existente.setPorcentajeDescuento(cambios.getPorcentajeDescuento());
        existente.setPrecioTotal(cambios.getPrecioTotal());
        existente.setCupoMaximo(cambios.getCupoMaximo());
        existente.setFechaVencimiento(cambios.getFechaVencimiento());
        existente.setFechaUltimaModificacion(OffsetDateTime.now());

        return experienciaRepo.save(existente);
    }

    // HU-PROM-004: DELETE lógico (Solo Administrador)
    @Transactional
    public void desactivarExperiencia(ExperienciaPromocionalId id, boolean esAdmin) {
        if (!esAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Solo el administrador del sistema puede desactivar manualmente una promoción.");
        }
        ExperienciaPromocional existente = experienciaRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada."));

        existente.setEstado("inactiva");
        existente.setFechaUltimaModificacion(OffsetDateTime.now());
        experienciaRepo.save(existente);
    }

    // HU-RPT-004: Reporte de rendimiento comercial por comercio aliado
    @Transactional(readOnly = true)
    public List<ReporteRendimientoPromocionDTO> generarReporteRendimientoPorComercio(String rifComercio) {
        return experienciaRepo.obtenerMetricasRendimientoPorComercio(rifComercio);
    }
}