package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "hito")
public class Hito {

    @EmbeddedId
    private HitoId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_municipio", referencedColumnName = "nombre_municipio", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_parroquia", referencedColumnName = "nombre_parroquia", insertable = false, updatable = false)
    })
    private Parroquia parroquia;

    @Column(name = "nombre_hito", length = 150, nullable = false)
    private String nombreHito;

    @Column(name = "latitud_hito", precision = 9, scale = 6, nullable = false)
    private BigDecimal latitudHito;

    @Column(name = "longitud_hito", precision = 9, scale = 6, nullable = false)
    private BigDecimal longitudHito;

    @Column(name = "elevacion", precision = 8, scale = 2, nullable = false)
    private BigDecimal elevacion;

    @Column(name = "libre_acceso", nullable = false)
    private Boolean libreAcceso = true;

    @Column(name = "hora_apertura")
    private LocalTime horaApertura;

    @Column(name = "hora_cierre")
    private LocalTime horaCierre;

    @Column(name = "estado_operativo", length = 30, nullable = false)
    private String estadoOperativo = "operativo";

    // Agrega su respectivo getter y setter
    @Column(name = "fecha_cambio_estado", insertable = false, updatable = false)
    private LocalDateTime fechaCambioEstado;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "clasificado_en",
            joinColumns = {
                    @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado"),
                    @JoinColumn(name = "nombre_municipio", referencedColumnName = "nombre_municipio"),
                    @JoinColumn(name = "nombre_parroquia", referencedColumnName = "nombre_parroquia"),
                    @JoinColumn(name = "id_hito", referencedColumnName = "id_hito")
            },
            inverseJoinColumns = @JoinColumn(name = "nombre_categoria", referencedColumnName = "nombre_categoria")
    )
    private Set<Categoria> categorias = new HashSet<>();
}