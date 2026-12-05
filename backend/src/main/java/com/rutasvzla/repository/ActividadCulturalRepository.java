package com.rutasvzla.repository;

import com.rutasvzla.model.ActividadCultural;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActividadCulturalRepository extends JpaRepository<ActividadCultural, Integer> {
    List<ActividadCultural> findByNombreEstadoAndNombreMunicipioAndNombreParroquiaAndIdHitoOrderByFechaInicioAsc(
            String nombreEstado, String nombreMunicipio, String nombreParroquia, Integer idHito);
}