package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public record VisitanteId(
        @Column(name = "tipo_doc") String tipoDoc,
        @Column(name = "numero_doc") String numeroDoc
) implements Serializable {}
