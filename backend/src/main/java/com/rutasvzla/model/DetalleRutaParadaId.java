package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DetalleRutaParadaId implements Serializable {

    @Column(name = "id_ruta")
    private Integer idRuta;

    @Column(name = "numero_secuencia")
    private Integer numeroSecuencia;

    public DetalleRutaParadaId() {
    }

    public DetalleRutaParadaId(Integer idRuta, Integer numeroSecuencia) {
        this.idRuta = idRuta;
        this.numeroSecuencia = numeroSecuencia;
    }

    public Integer getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(Integer idRuta) {
        this.idRuta = idRuta;
    }

    public Integer getNumeroSecuencia() {
        return numeroSecuencia;
    }

    public void setNumeroSecuencia(Integer numeroSecuencia) {
        this.numeroSecuencia = numeroSecuencia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof DetalleRutaParadaId that))
            return false;
        return Objects.equals(idRuta, that.idRuta) && Objects.equals(numeroSecuencia, that.numeroSecuencia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRuta, numeroSecuencia);
    }
}