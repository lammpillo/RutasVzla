package com.rutasvzla.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "parada_transporte")
public class ParadaTransporte {

    @Id
    @Column(name = "codigo_terminal", length = 30)
    private String codigoTerminal;

    @Column(name = "nombre_descriptivo", nullable = false, length = 150)
    private String nombreDescriptivo;

    @Column(name = "modalidad_transporte", nullable = false, length = 60)
    private String modalidadTransporte;

    @Column(name = "tarifa_basica", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaBasica;

    @Column(name = "capacidad_aforo", nullable = false)
    private Integer capacidadAforo;

    @Column(name = "frecuencia_paso_min", nullable = false)
    private Integer frecuenciaPasoMin;

    @Column(name = "hora_apertura", nullable = false)
    private LocalTime horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    private LocalTime horaCierre;

    @Column(name = "latitud_parada", nullable = false, precision = 9, scale = 6)
    private BigDecimal latitudParada;

    @Column(name = "longitud_parada", nullable = false, precision = 9, scale = 6)
    private BigDecimal longitudParada;

    @Column(name = "elevacion_parada", nullable = false, precision = 8, scale = 2)
    private BigDecimal elevacionParada;

    @Column(name = "nivel_accesibilidad", nullable = false, length = 50)
    private String nivelAccesibilidad;

    @Column(name = "estado_disponibilidad", nullable = false, length = 30)
    private String estadoDisponibilidad = "activa";

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "parada_equipamiento", joinColumns = @JoinColumn(name = "codigo_terminal"))
    @Column(name = "equipamiento", nullable = false, length = 50)
    private Set<String> equipamientos = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "adyacente", joinColumns = @JoinColumn(name = "codigo_terminal"), inverseJoinColumns = @JoinColumn(name = "id_via"))
    private Set<Via> viasAdyacentes = new HashSet<>();

    // Getters y Setters
    public String getCodigoTerminal() {
        return codigoTerminal;
    }

    public void setCodigoTerminal(String codigoTerminal) {
        this.codigoTerminal = codigoTerminal;
    }

    public String getNombreDescriptivo() {
        return nombreDescriptivo;
    }

    public void setNombreDescriptivo(String nombreDescriptivo) {
        this.nombreDescriptivo = nombreDescriptivo;
    }

    public String getModalidadTransporte() {
        return modalidadTransporte;
    }

    public void setModalidadTransporte(String modalidadTransporte) {
        this.modalidadTransporte = modalidadTransporte;
    }

    public BigDecimal getTarifaBasica() {
        return tarifaBasica;
    }

    public void setTarifaBasica(BigDecimal tarifaBasica) {
        this.tarifaBasica = tarifaBasica;
    }

    public Integer getCapacidadAforo() {
        return capacidadAforo;
    }

    public void setCapacidadAforo(Integer capacidadAforo) {
        this.capacidadAforo = capacidadAforo;
    }

    public Integer getFrecuenciaPasoMin() {
        return frecuenciaPasoMin;
    }

    public void setFrecuenciaPasoMin(Integer frecuenciaPasoMin) {
        this.frecuenciaPasoMin = frecuenciaPasoMin;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(LocalTime horaApertura) {
        this.horaApertura = horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(LocalTime horaCierre) {
        this.horaCierre = horaCierre;
    }

    public BigDecimal getLatitudParada() {
        return latitudParada;
    }

    public void setLatitudParada(BigDecimal latitudParada) {
        this.latitudParada = latitudParada;
    }

    public BigDecimal getLongitudParada() {
        return longitudParada;
    }

    public void setLongitudParada(BigDecimal longitudParada) {
        this.longitudParada = longitudParada;
    }

    public BigDecimal getElevacionParada() {
        return elevacionParada;
    }

    public void setElevacionParada(BigDecimal elevacionParada) {
        this.elevacionParada = elevacionParada;
    }

    public String getNivelAccesibilidad() {
        return nivelAccesibilidad;
    }

    public void setNivelAccesibilidad(String nivelAccesibilidad) {
        this.nivelAccesibilidad = nivelAccesibilidad;
    }

    public String getEstadoDisponibilidad() {
        return estadoDisponibilidad;
    }

    public void setEstadoDisponibilidad(String estadoDisponibilidad) {
        this.estadoDisponibilidad = estadoDisponibilidad;
    }

    public Set<String> getEquipamientos() {
        return equipamientos;
    }

    public void setEquipamientos(Set<String> equipamientos) {
        this.equipamientos = equipamientos;
    }

    public Set<Via> getViasAdyacentes() {
        return viasAdyacentes;
    }

    public void setViasAdyacentes(Set<Via> viasAdyacentes) {
        this.viasAdyacentes = viasAdyacentes;
    }
}
