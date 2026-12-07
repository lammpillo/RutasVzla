package com.rutasvzla.service;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VisitaHitoService {
    private static final RowMapper<Visita> MAPEAR_VISITA = (rs, fila) -> new Visita(
            rs.getString("nombre_estado"),
            rs.getString("nombre_municipio"),
            rs.getString("nombre_parroquia"),
            rs.getInt("id_hito"),
            rs.getString("tipo_doc"),
            rs.getString("numero_doc"),
            rs.getObject("fecha_hora", OffsetDateTime.class));

    private final JdbcClient jdbc;

    public VisitaHitoService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Visita registrar(Visita datos) {
        if (vacio(datos.nombreEstado()) || vacio(datos.nombreMunicipio())
                || vacio(datos.nombreParroquia()) || datos.idHito() == null
                || datos.idHito() <= 0 || vacio(datos.tipoDoc())
                || vacio(datos.numeroDoc()) || datos.fechaHora() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica la clave completa del hito, el documento y la fecha de la visita.");
        }

        try {
            return jdbc.sql("""
                    INSERT INTO visita_hito (
                        nombre_estado, nombre_municipio, nombre_parroquia, id_hito,
                        tipo_doc, numero_doc, fecha_hora
                    )
                    SELECT :estado, :municipio, :parroquia, :idHito,
                           :tipoDoc, :numeroDoc, :fechaHora
                    WHERE EXISTS (
                        SELECT 1 FROM hito
                        WHERE nombre_estado = :estado
                          AND nombre_municipio = :municipio
                          AND nombre_parroquia = :parroquia
                          AND id_hito = :idHito
                    )
                    RETURNING nombre_estado, nombre_municipio, nombre_parroquia,
                              id_hito, tipo_doc, numero_doc, fecha_hora
                    """)
                    .param("estado", datos.nombreEstado())
                    .param("municipio", datos.nombreMunicipio())
                    .param("parroquia", datos.nombreParroquia())
                    .param("idHito", datos.idHito())
                    .param("tipoDoc", datos.tipoDoc())
                    .param("numeroDoc", datos.numeroDoc())
                    .param("fechaHora", datos.fechaHora())
                    .query(MAPEAR_VISITA)
                    .optional()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "No existe un hito con esa clave."));
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La visita ya está registrada.");
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La visita no cumple las restricciones del hito o del visitante.");
        }
    }

    public List<Visita> consultar(String tipoDoc, String numeroDoc) {
        return jdbc.sql("""
                SELECT nombre_estado, nombre_municipio, nombre_parroquia,
                       id_hito, tipo_doc, numero_doc, fecha_hora
                FROM visita_hito
                WHERE tipo_doc = :tipoDoc AND numero_doc = :numeroDoc
                ORDER BY fecha_hora DESC, nombre_estado, nombre_municipio,
                         nombre_parroquia, id_hito
                """)
                .param("tipoDoc", tipoDoc)
                .param("numeroDoc", numeroDoc)
                .query(MAPEAR_VISITA)
                .list();
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public record Visita(
            String nombreEstado,
            String nombreMunicipio,
            String nombreParroquia,
            Integer idHito,
            String tipoDoc,
            String numeroDoc,
            OffsetDateTime fechaHora
    ) {}
}
