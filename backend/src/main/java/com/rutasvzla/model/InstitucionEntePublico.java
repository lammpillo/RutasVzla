package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.*;

// SUBTIPO 2: INSTITUCION_ENTE_PUBLICO
@Entity
@Table(name = "institucion_ente_publico")
@PrimaryKeyJoinColumn(name = "rif")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class InstitucionEntePublico extends UsuarioJuridico {

    @Column(name = "denom_oficial", nullable = false, unique = true)
    private String denomOficial;

    @Column(name = "nivel_territorial_comp", length = 30, nullable = false)
    private String nivelTerritorialComp;

    @Column(name = "nombre_func_enlace", length = 150, nullable = false)
    private String nombreFuncEnlace;

    @Column(name = "decreto_adscrip_patrim", length = 150, nullable = false)
    private String decretoAdscripPatrim;
}