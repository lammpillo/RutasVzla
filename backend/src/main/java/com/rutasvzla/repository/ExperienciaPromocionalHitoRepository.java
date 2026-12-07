package com.rutasvzla.repository;

import com.rutasvzla.model.ExperienciaPromocionalHito;
import com.rutasvzla.model.ExperienciaPromocionalHitoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExperienciaPromocionalHitoRepository extends JpaRepository<ExperienciaPromocionalHito, ExperienciaPromocionalHitoId> {
}