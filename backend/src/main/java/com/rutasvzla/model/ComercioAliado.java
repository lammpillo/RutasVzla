package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

// SUBTIPO 1: COMERCIO_ALIADO
@Entity
@Table(name = "comercio_aliado")
@PrimaryKeyJoinColumn(name = "rif")
@Data @EqualsAndHashCode(callSuper = true)
@NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class ComercioAliado extends UsuarioJuridico {

    @Column(name = "razon_social", nullable = false, unique = true)
    private String razonSocial;

    @Column(name = "categoria_comercial", length = 80, nullable = false)
    private String categoriaComercial;

    @Column(name = "aforo_personas", nullable = false)
    private Integer aforoPersonas;

    @Column(name = "numero_permiso_sanitario", length = 50, nullable = false)
    private String numeroPermisoSanitario;

    @Column(name = "hora_apertura_com", nullable = false)
    private LocalTime horaAperturaCom;

    @Column(name = "hora_cierre_com", nullable = false)
    private LocalTime horaCierreCom;

    @Column(name = "cuenta_bancaria_inst", length = 20, nullable = false)
    private String cuentaBancariaInst;
}