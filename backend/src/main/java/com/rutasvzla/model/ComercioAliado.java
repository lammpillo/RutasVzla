package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;


// 1. COMERCIO_ALIADO
@Entity
@Table(name = "comercio_aliado")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ComercioAliado {

    @EmbeddedId
    private ComercioAliadoId id;

    @Column(name = "contrasenia_uj", nullable = false)
    private String contraseniaUj;

    @Column(name = "categoria_comercial", nullable = false)
    private String categoriaComercial;

    @Column(name = "aforo_personas", nullable = false)
    private Integer aforoPersonas;

    @Column(name = "numero_permiso_sanitario", nullable = false)
    private String numeroPermisoSanitario;

    @Column(name = "hora_apertura", nullable = false)
    private LocalTime horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    private LocalTime horaCierre;

    @Column(name = "cuenta_bancaria_inst", nullable = false)
    private String cuentaBancariaInst;
}
