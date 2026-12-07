package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "visitante")
public class Visitante {
    @EmbeddedId
    private VisitanteId id;

    @Column(name = "contrasena_visitante", nullable = false)
    private String contrasenaHash;

    @Column(name = "nombres", nullable = false)
    private String nombres;

    @Column(name = "apellidos", nullable = false)
    private String apellidos;

    @Column(name = "pais_origen")
    private String paisOrigen;

    @Column(name = "idioma_nativo")
    private String idiomaNativo;

    @Column(name = "grupo_sanguineo")
    private String grupoSanguineo;

    @Column(name = "necesidad_accesibilidad")
    private String necesidadAccesibilidad;

    @Column(name = "telefono_emergencia")
    private String telefonoEmergencia;

    protected Visitante() {}

    public Visitante(VisitanteId id, String contrasenaHash, Perfil perfil) {
        this.id = id;
        this.contrasenaHash = contrasenaHash;
        actualizarPerfil(perfil);
    }

    public void actualizarPerfil(Perfil perfil) {
        nombres = perfil.nombres();
        apellidos = perfil.apellidos();
        paisOrigen = perfil.paisOrigen();
        idiomaNativo = perfil.idiomaNativo();
        grupoSanguineo = perfil.grupoSanguineo();
        necesidadAccesibilidad = perfil.necesidadAccesibilidad();
        telefonoEmergencia = perfil.telefonoEmergencia();
    }

    public VisitanteId getId() {
        return id;
    }

    public Perfil perfil() {
        return new Perfil(nombres, apellidos, paisOrigen, idiomaNativo, grupoSanguineo,
                necesidadAccesibilidad, telefonoEmergencia);
    }

    public record Perfil(
            String nombres,
            String apellidos,
            String paisOrigen,
            String idiomaNativo,
            String grupoSanguineo,
            String necesidadAccesibilidad,
            String telefonoEmergencia
    ) {}
}
