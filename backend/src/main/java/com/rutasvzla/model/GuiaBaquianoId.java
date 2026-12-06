package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public record GuiaBaquianoId(
        @Column(name = "numero_rtn") String numeroRtn,
        @Column(name = "codigo_licencia") String codigoLicencia
) implements Serializable {}
