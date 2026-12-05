package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@Entity
@Table(name = "actividad_cultural")
public class ActividadCultural {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_actividad")
    private Integer idActividad;

    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "nombre_estado", length = 100, nullable = false)
    private String nombreEstado;

    @Column(name = "nombre_municipio", length = 100, nullable = false)
    private String nombreMunicipio;

    @Column(name = "nombre_parroquia", length = 100, nullable = false)
    private String nombreParroquia;

    @Column(name = "id_hito", nullable = false)
    private Integer idHito;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_municipio", referencedColumnName = "nombre_municipio", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_parroquia", referencedColumnName = "nombre_parroquia", insertable = false, updatable = false),
            @JoinColumn(name = "id_hito", referencedColumnName = "id_hito", insertable = false, updatable = false)
    })
    private Hito hito;
}