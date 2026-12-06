package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class PuntoAnclajeId implements Serializable {

    @Column(name = "nombre_estado", length = 100, nullable = false)
    private String nombreEstado;

    @Column(name = "nombre_municipio", length = 100, nullable = false)
    private String nombreMunicipio;

    @Column(name = "nombre_parroquia", length = 100, nullable = false)
    private String nombreParroquia;

    @Column(name = "id_hito", nullable = false)
    private Integer idHito;

    @Column(name = "id_anclaje", nullable = false)
    private Integer idAnclaje;
}