package com.rutasvzla.repository;

import com.rutasvzla.model.DetalleRutaParada;
import com.rutasvzla.model.DetalleRutaParadaId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DetalleRutaParadaRepository extends JpaRepository<DetalleRutaParada, DetalleRutaParadaId> {
    List<DetalleRutaParada> findByIdIdRutaOrderByIdNumeroSecuenciaAsc(Integer idRuta);
}
