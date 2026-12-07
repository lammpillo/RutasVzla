package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "experiencia_promocional")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ExperienciaPromocional {

    @EmbeddedId
    private ExperienciaPromocionalId id;

    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio_total", precision = 12, scale = 2, nullable = false)
    private BigDecimal precioTotal;

    @Column(name = "cupo_maximo", nullable = false)
    private Integer cupoMaximo;

    @Column(name = "porcentaje_descuento", precision = 5, scale = 2, nullable = false)
    private BigDecimal porcentajeDescuento;

    @Column(name = "codigo_promocional", unique = true)
    private String codigoPromocional;

    @Column(name = "estado", length = 20, nullable = false)
    @Builder.Default
    private String estado = "activa"; // 'activa', 'inactiva', 'cancelada'

    @Column(name = "fecha_ultima_modificacion")
    private OffsetDateTime fechaUltimaModificacion;

    // Claves foráneas hacia ComercioAliado, RutaTuristica (Módulo B) y GuiaBaquiano (Módulo C)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
        @JoinColumn(name = "rif_comercio", referencedColumnName = "rif", nullable = false),
        @JoinColumn(name = "razon_social_comercio", referencedColumnName = "razon_social", nullable = false)
    })
    private ComercioAliado comercioAliado;

    @Column(name = "id_ruta", nullable = false)
    private Integer idRuta;

    @Column(name = "numero_rtn_guia", nullable = false)
    private String numeroRtnGuia;

    @Column(name = "codigo_licencia_guia", nullable = false)
    private String codigoLicenciaGuia;

    @OneToMany(mappedBy = "experiencia", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ExperienciaPromocionalHito> hitosIncluidos = new ArrayList<>();
}
