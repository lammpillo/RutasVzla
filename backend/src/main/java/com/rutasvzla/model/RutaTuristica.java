package com.rutasvzla.model;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "ruta_turistica")
public class RutaTuristica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ruta")
    private Integer idRuta;

    @Column(name = "nombre_ruta", nullable = false, length = 150)
    private String nombreRuta;

    @Column(name = "tipo_ruta", nullable = false, length = 20)
    private String tipoRuta;

    @Column(name = "nombre_estado_origen", nullable = false, length = 100)
    private String nombreEstadoOrigen;

    @Column(name = "nombre_municipio_origen", nullable = false, length = 100)
    private String nombreMunicipioOrigen;

    @Column(name = "nivel_dificultad", nullable = false, length = 40)
    private String nivelDificultad;

    @Column(name = "mejor_horario_inicio", nullable = false)
    private LocalTime mejorHorarioInicio;

    @Column(name = "duracion_estimada", nullable = false)
    private Integer duracionEstimada;

    // Getters y Setters
    public Integer getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(Integer idRuta) {
        this.idRuta = idRuta;
    }

    public String getNombreRuta() {
        return nombreRuta;
    }

    public void setNombreRuta(String nombreRuta) {
        this.nombreRuta = nombreRuta;
    }

    public String getTipoRuta() {
        return tipoRuta;
    }

    public void setTipoRuta(String tipoRuta) {
        this.tipoRuta = tipoRuta;
    }

    public String getNombreEstadoOrigen() {
        return nombreEstadoOrigen;
    }

    public void setNombreEstadoOrigen(String nombreEstadoOrigen) {
        this.nombreEstadoOrigen = nombreEstadoOrigen;
    }

    public String getNombreMunicipioOrigen() {
        return nombreMunicipioOrigen;
    }

    public void setNombreMunicipioOrigen(String nombreMunicipioOrigen) {
        this.nombreMunicipioOrigen = nombreMunicipioOrigen;
    }

    public String getNivelDificultad() {
        return nivelDificultad;
    }

    public void setNivelDificultad(String nivelDificultad) {
        this.nivelDificultad = nivelDificultad;
    }

    public LocalTime getMejorHorarioInicio() {
        return mejorHorarioInicio;
    }

    public void setMejorHorarioInicio(LocalTime mejorHorarioInicio) {
        this.mejorHorarioInicio = mejorHorarioInicio;
    }

    public Integer getDuracionEstimada() {
        return duracionEstimada;
    }

    public void setDuracionEstimada(Integer duracionEstimada) {
        this.duracionEstimada = duracionEstimada;
    }
}
