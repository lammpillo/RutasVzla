package com.rutasvzla.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "guia_baquiano")
public class GuiaBaquiano {
    @EmbeddedId
    private GuiaBaquianoId id;

    @Column(name = "contrasena_guia", nullable = false)
    private String contrasenaHash;

    @Column(name = "acreditacion_oficial")
    private String acreditacionOficial;

    @Column(name = "anios_trayectoria")
    private Integer aniosTrayectoria;

    @Column(name = "zona_geografica")
    private String zonaGeografica;

    @Column(name = "tarifa_horario_servicio", precision = 12, scale = 2)
    private BigDecimal tarifaHorarioServicio;

    @ElementCollection
    @CollectionTable(name = "guia_idioma", joinColumns = {
        @JoinColumn(name = "numero_rtn", referencedColumnName = "numero_rtn"),
        @JoinColumn(name = "codigo_licencia", referencedColumnName = "codigo_licencia")
    })
    @Column(name = "idioma", nullable = false)
    private Set<String> idiomas = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "guia_especialidad", joinColumns = {
        @JoinColumn(name = "numero_rtn", referencedColumnName = "numero_rtn"),
        @JoinColumn(name = "codigo_licencia", referencedColumnName = "codigo_licencia")
    })
    @Column(name = "especialidad_tematica", nullable = false)
    private Set<String> especialidades = new HashSet<>();

    protected GuiaBaquiano() {}

    public GuiaBaquiano(GuiaBaquianoId id, String contrasenaHash, Perfil perfil) {
        this.id = id;
        this.contrasenaHash = contrasenaHash;
        actualizarPerfil(perfil);
    }

    public void actualizarPerfil(Perfil perfil) {
        acreditacionOficial = perfil.acreditacionOficial();
        aniosTrayectoria = perfil.aniosTrayectoria();
        zonaGeografica = perfil.zonaGeografica();
        tarifaHorarioServicio = perfil.tarifaHorarioServicio();
        idiomas.clear();
        if (perfil.idiomas() != null) {
            idiomas.addAll(perfil.idiomas());
        }
        especialidades.clear();
        if (perfil.especialidades() != null) {
            especialidades.addAll(perfil.especialidades());
        }
    }

    public GuiaBaquianoId getId() {
        return id;
    }

    public Perfil perfil() {
        return new Perfil(acreditacionOficial, aniosTrayectoria, zonaGeografica, tarifaHorarioServicio,
                Set.copyOf(idiomas), Set.copyOf(especialidades));
    }

    public record Perfil(String acreditacionOficial, Integer aniosTrayectoria, String zonaGeografica,
                         BigDecimal tarifaHorarioServicio, Set<String> idiomas, Set<String> especialidades) {}
}
