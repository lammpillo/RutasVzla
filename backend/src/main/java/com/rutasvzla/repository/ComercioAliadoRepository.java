package com.rutasvzla.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rutasvzla.model.ComercioAliado;

@Repository
public interface ComercioAliadoRepository extends JpaRepository<ComercioAliado, String> {

    boolean existsByRazonSocial(String razonSocial);

    List<ComercioAliado> findByCategoriaComercial(String categoriaComercial);

    // Consulta directa sobre credencial_digital (Módulo C) para validar estado antes del canje comercial
    @Query(value = """
        SELECT estado_pase
        FROM credencial_digital
        WHERE codigo_verificacion = :codigo
    """, nativeQuery = true)
    String findEstadoCredencial(@Param("codigo") String codigoVerificacion);

    // Invoca la función almacenada de PostgreSQL para canjear una credencial desde un Comercio Aliado
    @Query(value = """
        SELECT CAST(
            fn_canjear_credencial(
                :codigo,
                :rifComercio,
                :razonSocial,
                CAST(NULL AS text),
                CAST(NULL AS text)
            ) AS text
        )
    """, nativeQuery = true)
    String ejecutarCanjeComercio(
        @Param("codigo") String codigoVerificacion,
        @Param("rifComercio") String rifComercio,
        @Param("razonSocial") String razonSocial
    );
}