package com.rutasvzla.model;
import jakarta.persistence.*;
import lombok.*;

// 4. EXPERIENCIA_PROMOCIONAL_HITO (Tabla puente M:N con HITO del Módulo A)
@Entity
@Table(name = "experiencia_promocional_hito")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ExperienciaPromocionalHito {

    @EmbeddedId
    private ExperienciaPromocionalHitoId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("experienciaId") // Alternativamente usar @JoinColumns con insertable=false, updatable=false
    @JoinColumns({
        @JoinColumn(name = "titulo_experiencia", referencedColumnName = "titulo", insertable = false, updatable = false),
        @JoinColumn(name = "fecha_activacion", referencedColumnName = "fecha_activacion", insertable = false, updatable = false)
    })
    private ExperienciaPromocional experiencia;
}