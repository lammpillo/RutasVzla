package com.rutasvzla.repository;

import com.rutasvzla.model.Municipio;
import com.rutasvzla.model.MunicipioId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MunicipioRepository extends JpaRepository<Municipio, MunicipioId> {
    List<Municipio> findByIdNombreEstadoOrderByIdNombreMunicipioAsc(String nombreEstado);
}