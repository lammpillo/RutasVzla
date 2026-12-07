package com.rutasvzla.model;    
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;


@Entity
@Table(name = "reporte_incidencia")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteIncidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "numero_reporte")
    private Integer numeroReporte;

    @Column(name = "nivel_severidad", length = 20, nullable = false)
    private String nivelSeveridad; // 'bajo', 'medio', 'critico'

    @Column(name = "fecha_hora_deteccion", nullable = false)
    @Builder.Default
    private OffsetDateTime fechaHoraDeteccion = OffsetDateTime.now();

    @Column(name = "fecha_estimada_solucion", nullable = false)
    private OffsetDateTime fechaEstimadaSolucion;

    @Column(name = "narrativa_evento", nullable = false, columnDefinition = "TEXT")
    private String narrativaEvento;

    @Column(name = "estado_reporte", length = 20, nullable = false)
    @Builder.Default
    private String estadoReporte = "preliminar"; // 'preliminar', 'activo', 'resuelto'

    @Column(name = "motivo_prorroga", columnDefinition = "TEXT")
    private String motivoProrroga;

    @Column(name = "fecha_hora_validacion")
    private OffsetDateTime fechaHoraValidacion;

    @Column(name = "fecha_cierre")
    private OffsetDateTime fechaCierre;

    // Objeto afectado (Arco exclusivo: Tramo del Módulo B o Hito del Módulo A)
    @Column(name = "id_via")
    private Integer idVia;

    @Column(name = "id_tramo")
    private Integer idTramo;

    @Column(name = "nombre_estado_hito", length = 100)
    private String nombreEstadoHito;

    @Column(name = "nombre_municipio_hito", length = 100)
    private String nombreMunicipioHito;

    @Column(name = "nombre_parroquia_hito", length = 100)
    private String nombreParroquiaHito;

    @Column(name = "id_hito")
    private Integer idHito;

    // Actor reportante (Arco exclusivo: Visitante, Guía o Institución Pública)
    @Column(name = "tipo_doc_visitante")
    private String tipoDocVisitante;

    @Column(name = "numero_doc_visitante")
    private String numeroDocVisitante;

    @Column(name = "numero_rtn_guia")
    private String numeroRtnGuia;

    @Column(name = "codigo_licencia_guia")
    private String codigoLicenciaGuia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "rif_inst_reporta", referencedColumnName = "rif"),
        @JoinColumn(name = "denom_inst_reporta", referencedColumnName = "denom_oficial")
    })
    private InstitucionEntePublico institucionReporta;

    // Autoridad institucional validadora / responsable de prórroga y cierre
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "rif_inst_valida", referencedColumnName = "rif"),
        @JoinColumn(name = "denom_inst_valida", referencedColumnName = "denom_oficial")
    })
    private InstitucionEntePublico institucionValida;
}