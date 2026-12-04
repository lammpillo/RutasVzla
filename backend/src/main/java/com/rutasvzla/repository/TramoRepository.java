package com.rutasvzla.repository;

import com.rutasvzla.model.Tramo;
import com.rutasvzla.model.TramoId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TramoRepository extends JpaRepository<Tramo, TramoId> {
    List<Tramo> findByIdIdViaOrderByIdIdTramoAsc(Integer idVia);
}
