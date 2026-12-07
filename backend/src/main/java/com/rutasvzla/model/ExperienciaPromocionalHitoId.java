package com.rutasvzla.model;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;


@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class ExperienciaPromocionalHitoId implements Serializable {
    @Column(name = "titulo_experiencia", length = 150, nullable = false)
    private String tituloExperiencia;

    @Column(name = "fecha_activacion", nullable = false)
    private LocalDate fechaActivacion;

    @Column(name = "nombre_estado", length = 100, nullable = false)
    private String nombreEstado;

    @Column(name = "nombre_municipio", length = 100, nullable = false)
    private String nombreMunicipio;

    @Column(name = "nombre_parroquia", length = 100, nullable = false)
    private String nombreParroquia;

    @Column(name = "id_hito", nullable = false)
    private Integer idHito;
}