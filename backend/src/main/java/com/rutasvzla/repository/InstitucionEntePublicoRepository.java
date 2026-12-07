package com.rutasvzla.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rutasvzla.model.InstitucionEntePublico;

@Repository
public interface InstitucionEntePublicoRepository extends JpaRepository<InstitucionEntePublico, String> {

    boolean existsByDenomOficial(String denomOficial);

    List<InstitucionEntePublico> findByNivelTerritorialComp(String nivelTerritorialComp);
}