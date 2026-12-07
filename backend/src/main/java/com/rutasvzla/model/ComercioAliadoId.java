package com.rutasvzla.model;

import jakarta.persistence.Column;
import lombok.*;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class ComercioAliadoId implements Serializable {
    @Column(name = "rif", nullable = false)
    private String rif;

    @Column(name = "razon_social", nullable = false)
    private String razonSocial;
}