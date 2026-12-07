package com.rutasvzla.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

// SUPERTIPO: USUARIO_JURIDICO
@Entity
@Table(name = "usuario_juridico")
@Inheritance(strategy = InheritanceType.JOINED)
@Data @NoArgsConstructor @AllArgsConstructor @SuperBuilder
public abstract class UsuarioJuridico {

    @Id
    @Column(name = "rif", nullable = false)
    private String rif;

    @Column(name = "contrasenia_uj", nullable = false)
    private String contraseniaUj;
}
