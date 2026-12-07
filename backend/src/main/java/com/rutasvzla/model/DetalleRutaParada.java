package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "detalle_ruta_parada")
public class DetalleRutaParada {

    @EmbeddedId
    private DetalleRutaParadaId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta", insertable = false, updatable = false)
    private RutaTuristica rutaTuristica;

    @Column(name = "nombre_estado", nullable = false, length = 100)
    private String nombreEstado;

    @Column(name = "nombre_municipio", nullable = false, length = 100)
    private String nombreMunicipio;

    @Column(name = "nombre_parroquia", nullable = false, length = 100)
    private String nombreParroquia;

    @Column(name = "id_hito", nullable = false)
    private Integer idHito;

    @Column(name = "codigo_terminal", length = 30)
    private String codigoTerminal;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codigo_terminal", insertable = false, updatable = false)
    private ParadaTransporte paradaTransporte;

    // Getters y Setters
    public DetalleRutaParadaId getId() {
        return id;
    }

    public void setId(DetalleRutaParadaId id) {
        this.id = id;
    }

    public RutaTuristica getRutaTuristica() {
        return rutaTuristica;
    }

    public void setRutaTuristica(RutaTuristica rutaTuristica) {
        this.rutaTuristica = rutaTuristica;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public String getNombreMunicipio() {
        return nombreMunicipio;
    }

    public void setNombreMunicipio(String nombreMunicipio) {
        this.nombreMunicipio = nombreMunicipio;
    }

    public String getNombreParroquia() {
        return nombreParroquia;
    }

    public void setNombreParroquia(String nombreParroquia) {
        this.nombreParroquia = nombreParroquia;
    }

    public Integer getIdHito() {
        return idHito;
    }

    public void setIdHito(Integer idHito) {
        this.idHito = idHito;
    }

    public String getCodigoTerminal() {
        return codigoTerminal;
    }

    public void setCodigoTerminal(String codigoTerminal) {
        this.codigoTerminal = codigoTerminal;
    }

    public ParadaTransporte getParadaTransporte() {
        return paradaTransporte;
    }

    public void setParadaTransporte(ParadaTransporte paradaTransporte) {
        this.paradaTransporte = paradaTransporte;
    }
}