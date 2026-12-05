package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "detalle_ruta_parada")
public class DetalleRutaParada {

    @EmbeddedId
    private DetalleRutaParadaId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idRuta")
    @JoinColumn(name = "id_ruta", nullable = false)
    private RutaTuristica rutaTuristica;

    @Column(name = "nombre_estado", length = 100, nullable = false)
    private String nombreEstado;

    @Column(name = "nombre_municipio", length = 100, nullable = false)
    private String nombreMunicipio;

    @Column(name = "nombre_parroquia", length = 100, nullable = false)
    private String nombreParroquia;

    @Column(name = "id_hito", nullable = false)
    private Integer idHito;

    @Column(name = "codigo_terminal", length = 30)
    private String codigoTerminal;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codigo_terminal", insertable = false, updatable = false)
    private ParadaTransporte paradaTransporte;
}