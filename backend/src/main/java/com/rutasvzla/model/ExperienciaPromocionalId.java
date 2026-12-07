package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class ExperienciaPromocionalId implements Serializable {
    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "fecha_activacion", nullable = false)
    private LocalDate fechaActivacion;
}