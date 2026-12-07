package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "institucion_ente_publico")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class InstitucionEntePublico {

    @EmbeddedId
    private InstitucionEntePublicoId id;

    @Column(name = "contrasenia_uj", nullable = false)
    private String contraseniaUj;

    @Column(name = "nivel_territorial_comp", length = 30, nullable = false)
    private String nivelTerritorialComp;

    @Column(name = "nombre_func_enlace", length = 150, nullable = false)
    private String nombreFuncEnlace;

    @Column(name = "decreto_adscrip_patrim", length = 150, nullable = false)
    private String decretoAdscripPatrim;
}