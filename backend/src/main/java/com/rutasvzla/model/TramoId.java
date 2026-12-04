package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TramoId implements Serializable {

    @Column(name = "id_via")
    private Integer idVia;

    @Column(name = "id_tramo")
    private Integer idTramo;

    public TramoId() {
    }

    public TramoId(Integer idVia, Integer idTramo) {
        this.idVia = idVia;
        this.idTramo = idTramo;
    }

    public Integer getIdVia() {
        return idVia;
    }

    public void setIdVia(Integer idVia) {
        this.idVia = idVia;
    }

    public Integer getIdTramo() {
        return idTramo;
    }

    public void setIdTramo(Integer idTramo) {
        this.idTramo = idTramo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof TramoId that))
            return false;
        return Objects.equals(idVia, that.idVia) && Objects.equals(idTramo, that.idTramo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idVia, idTramo);
    }
}
