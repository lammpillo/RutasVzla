package com.rutasvzla.model;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class InstitucionEntePublicoId implements Serializable {
    @Column(name = "rif", nullable = false)
    private String rif;

    @Column(name = "denom_oficial", nullable = false)
    private String denomOficial;
}