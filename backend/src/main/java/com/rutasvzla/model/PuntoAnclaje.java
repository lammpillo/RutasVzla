package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@Entity
@Table(name = "punto_anclaje")
public class PuntoAnclaje {

    @EmbeddedId
    private PuntoAnclajeId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_municipio", referencedColumnName = "nombre_municipio", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_parroquia", referencedColumnName = "nombre_parroquia", insertable = false, updatable = false),
            @JoinColumn(name = "id_hito", referencedColumnName = "id_hito", insertable = false, updatable = false)
    })
    private Hito hito;

    @Column(name = "latitud_anclaje", precision = 9, scale = 6, nullable = false)
    private BigDecimal latitudAnclaje;

    @Column(name = "longitud_anclaje", precision = 9, scale = 6, nullable = false)
    private BigDecimal longitudAnclaje;

    @Column(name = "altitud_suelo", precision = 8, scale = 2, nullable = false)
    private BigDecimal altitudSuelo;

    @Column(name = "azimut", precision = 5, scale = 2, nullable = false)
    private BigDecimal azimut;

    @Column(name = "inclinacion", precision = 5, scale = 2, nullable = false)
    private BigDecimal inclinacion;

    @Column(name = "radio_efectividad", precision = 8, scale = 2, nullable = false)
    private BigDecimal radioEfectividad;

    @Column(name = "rotacion", precision = 5, scale = 2, nullable = false)
    private BigDecimal rotacion;

    @Column(name = "escala_visualizacion", precision = 6, scale = 3, nullable = false)
    private BigDecimal escalaVisualizacion = BigDecimal.ONE;
}