package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "estado")
public class Estado {
    @Id
    @Column(name = "nombre_estado", length = 100, nullable = false)
    private String nombreEstado;
}