package com.rutasvzla.repository;

import com.rutasvzla.model.Parroquia;
import com.rutasvzla.model.ParroquiaId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParroquiaRepository extends JpaRepository<Parroquia, ParroquiaId> {
    List<Parroquia> findByIdNombreEstadoAndIdNombreMunicipioOrderByIdNombreParroquiaAsc(
            String nombreEstado, String nombreMunicipio);
}