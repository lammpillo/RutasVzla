package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tramo")
public class Tramo {

    @EmbeddedId
    private TramoId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_via", insertable = false, updatable = false)
    private Via via;

    @Column(name = "latitud_inicio", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudInicio;

    @Column(name = "longitud_inicio", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudInicio;

    @Column(name = "elevacion_inicio", nullable = false, precision = 8, scale = 2)
    private BigDecimal elevacionInicio;

    @Column(name = "latitud_final", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudFinal;

    @Column(name = "longitud_final", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudFinal;

    @Column(name = "elevacion_final", nullable = false, precision = 8, scale = 2)
    private BigDecimal elevacionFinal;

    @Column(name = "longitud_metros", nullable = false, precision = 10, scale = 2)
    private BigDecimal longitudMetros;

    // Getters y Setters
    public TramoId getId() {
        return id;
    }

    public void setId(TramoId id) {
        this.id = id;
    }

    public Via getVia() {
        return via;
    }

    public void setVia(Via via) {
        this.via = via;
    }

    public BigDecimal getLatitudInicio() {
        return latitudInicio;
    }

    public void setLatitudInicio(BigDecimal latitudInicio) {
        this.latitudInicio = latitudInicio;
    }

    public BigDecimal getLongitudInicio() {
        return longitudInicio;
    }

    public void setLongitudInicio(BigDecimal longitudInicio) {
        this.longitudInicio = longitudInicio;
    }

    public BigDecimal getElevacionInicio() {
        return elevacionInicio;
    }

    public void setElevacionInicio(BigDecimal elevacionInicio) {
        this.elevacionInicio = elevacionInicio;
    }

    public BigDecimal getLatitudFinal() {
        return latitudFinal;
    }

    public void setLatitudFinal(BigDecimal latitudFinal) {
        this.latitudFinal = latitudFinal;
    }

    public BigDecimal getLongitudFinal() {
        return longitudFinal;
    }

    public void setLongitudFinal(BigDecimal longitudFinal) {
        this.longitudFinal = longitudFinal;
    }

    public BigDecimal getElevacionFinal() {
        return elevacionFinal;
    }

    public void setElevacionFinal(BigDecimal elevacionFinal) {
        this.elevacionFinal = elevacionFinal;
    }

    public BigDecimal getLongitudMetros() {
        return longitudMetros;
    }

    public void setLongitudMetros(BigDecimal longitudMetros) {
        this.longitudMetros = longitudMetros;
    }
}
