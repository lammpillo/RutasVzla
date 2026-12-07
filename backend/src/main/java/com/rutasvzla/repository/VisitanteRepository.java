package com.rutasvzla.repository;

import com.rutasvzla.model.Visitante;
import com.rutasvzla.model.VisitanteId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitanteRepository extends JpaRepository<Visitante, VisitanteId> {}
