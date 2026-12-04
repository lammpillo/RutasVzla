package com.rutasvzla.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "via")
public class Via {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_via")
    private Integer idVia;

    @Column(name = "nombre_via", nullable = false, length = 150)
    private String nombreVia;

    @Column(name = "tipo_infraestructura", nullable = false, length = 80)
    private String tipoInfraestructura;

    @Column(name = "tipo_desnivel", nullable = false, length = 30)
    private String tipoDesnivel;

    @Column(name = "condicion_terreno", nullable = false, length = 80)
    private String condicionTerreno;

    @Column(name = "estado_via", nullable = false, length = 30)
    private String estadoVia = "habilitada";

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "via_modo_recorrido", joinColumns = @JoinColumn(name = "id_via"))
    @Column(name = "modo_recorrido", nullable = false, length = 60)
    private Set<String> modosRecorrido = new HashSet<>();

    // Getters y Setters
    public Integer getIdVia() {
        return idVia;
    }

    public void setIdVia(Integer idVia) {
        this.idVia = idVia;
    }

    public String getNombreVia() {
        return nombreVia;
    }

    public void setNombreVia(String nombreVia) {
        this.nombreVia = nombreVia;
    }

    public String getTipoInfraestructura() {
        return tipoInfraestructura;
    }

    public void setTipoInfraestructura(String tipoInfraestructura) {
        this.tipoInfraestructura = tipoInfraestructura;
    }

    public String getTipoDesnivel() {
        return tipoDesnivel;
    }

    public void setTipoDesnivel(String tipoDesnivel) {
        this.tipoDesnivel = tipoDesnivel;
    }

    public String getCondicionTerreno() {
        return condicionTerreno;
    }

    public void setCondicionTerreno(String condicionTerreno) {
        this.condicionTerreno = condicionTerreno;
    }

    public String getEstadoVia() {
        return estadoVia;
    }

    public void setEstadoVia(String estadoVia) {
        this.estadoVia = estadoVia;
    }

    public Set<String> getModosRecorrido() {
        return modosRecorrido;
    }

    public void setModosRecorrido(Set<String> modosRecorrido) {
        this.modosRecorrido = modosRecorrido;
    }
}