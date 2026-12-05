package com.rutasvzla.repository;

import com.rutasvzla.model.PuntoAnclaje;
import com.rutasvzla.model.PuntoAnclajeId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PuntoAnclajeRepository extends JpaRepository<PuntoAnclaje, PuntoAnclajeId> {
    List<PuntoAnclaje> findByIdNombreEstadoAndIdNombreMunicipioAndIdNombreParroquiaAndIdIdHitoOrderByIdIdAnclajeAsc(
            String nombreEstado, String nombreMunicipio, String nombreParroquia, Integer idHito);
}