package com.rutasvzla.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @Column(name = "nombre_categoria", length = 80, nullable = false)
    private String nombreCategoria;

    @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
    private String descripcion;
}