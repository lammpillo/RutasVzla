package com.rutasvzla.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "municipio")
public class Municipio {

    @EmbeddedId
    private MunicipioId id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nombre_estado", referencedColumnName = "nombre_estado", insertable = false, updatable = false)
    private Estado estado;
}