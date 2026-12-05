package com.rutasvzla.repository;

import com.rutasvzla.model.Hito;
import com.rutasvzla.model.HitoId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HitoRepository extends JpaRepository<Hito, HitoId> {
    List<Hito> findByIdNombreEstadoAndIdNombreMunicipioAndIdNombreParroquiaOrderByIdIdHitoAsc(
            String nombreEstado, String nombreMunicipio, String nombreParroquia);
}