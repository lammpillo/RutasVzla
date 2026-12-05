package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "parroquia")
public class Parroquia {

    @EmbeddedId
    private ParroquiaId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado", insertable = false, updatable = false),
            @JoinColumn(name = "nombre_municipio", referencedColumnName = "nombre_municipio", insertable = false, updatable = false)
    })
    private Municipio municipio;
}