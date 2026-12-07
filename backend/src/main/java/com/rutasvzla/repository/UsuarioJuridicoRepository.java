package com.rutasvzla.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rutasvzla.model.UsuarioJuridico;

@Repository
public interface UsuarioJuridicoRepository extends JpaRepository<UsuarioJuridico, String> {
    boolean existsByRif(String rif);
}