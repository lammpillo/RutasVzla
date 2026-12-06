package com.rutasvzla.service;

import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResenaService {
    private final JdbcClient jdbc;

    public ResenaService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Resena registrar(Registro datos) {
        Visita visita = datos.visita();
        Recorrido recorrido = datos.recorrido();

        if (vacio(datos.tipoDocAutor()) || vacio(datos.numeroDocAutor())
                || vacio(datos.opinionTextual()) || !enRango(datos.calificacionEstrellas())
                || !enRango(datos.indiceSegPercibida())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica el autor, la opinión y ambas calificaciones entre 1 y 5.");
        }

        if ((visita == null) == (recorrido == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica exactamente una visita o un recorrido.");
        }

        if (visita != null && (vacio(visita.nombreEstado())
                || vacio(visita.nombreMunicipio()) || vacio(visita.nombreParroquia())
                || visita.idHito() == null || visita.idHito() <= 0
                || visita.fechaHora() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica la clave completa del hito y la fecha de la visita.");
        }

        if (recorrido != null && (recorrido.idRuta() == null
                || recorrido.idRuta() <= 0 || recorrido.fechaInicio() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica la ruta y la fecha de inicio del recorrido.");
        }

        try {
            return jdbc.sql("""
                    INSERT INTO evaluacion_experiencia (
                        codigo_resena, tipo_doc_autor, numero_doc_autor,
                        nombre_estado_visita, nombre_municipio_visita, nombre_parroquia_visita,
                        id_hito_visita, tipo_doc_visita, numero_doc_visita, fecha_hora_visita,
                        id_ruta_rec, fecha_inicio_rec, calificacion_estrellas,
                        indice_seg_percibida, opinion_textual
                    )
                    VALUES (
                        :codigo, :tipoDoc, :numeroDoc, :estado, :municipio, :parroquia,
                        :idHito, :tipoDocVisita, :numeroDocVisita, :fechaVisita,
                        :idRuta, :fechaInicio, :estrellas, :seguridad, :opinion
                    )
                    RETURNING codigo_resena, tipo_doc_autor, numero_doc_autor,
                              nombre_estado_visita, nombre_municipio_visita,
                              nombre_parroquia_visita, id_hito_visita, fecha_hora_visita,
                              id_ruta_rec, fecha_inicio_rec, calificacion_estrellas,
                              indice_seg_percibida, opinion_textual, fecha_emision,
                              verif_recorrido_efectivo
                    """)
                    .param("codigo", UUID.randomUUID().toString())
                    .param("tipoDoc", datos.tipoDocAutor())
                    .param("numeroDoc", datos.numeroDocAutor())
                    .param("estado", visita == null ? null : visita.nombreEstado(), Types.VARCHAR)
                    .param("municipio", visita == null ? null : visita.nombreMunicipio(), Types.VARCHAR)
                    .param("parroquia", visita == null ? null : visita.nombreParroquia(), Types.VARCHAR)
                    .param("idHito", visita == null ? null : visita.idHito(), Types.INTEGER)
                    .param("tipoDocVisita", visita == null ? null : datos.tipoDocAutor(), Types.VARCHAR)
                    .param("numeroDocVisita", visita == null ? null : datos.numeroDocAutor(), Types.VARCHAR)
                    .param("fechaVisita", visita == null ? null : visita.fechaHora(),
                            Types.TIMESTAMP_WITH_TIMEZONE)
                    .param("idRuta", recorrido == null ? null : recorrido.idRuta(), Types.INTEGER)
                    .param("fechaInicio", recorrido == null ? null : recorrido.fechaInicio(),
                            Types.TIMESTAMP_WITH_TIMEZONE)
                    .param("estrellas", datos.calificacionEstrellas())
                    .param("seguridad", datos.indiceSegPercibida())
                    .param("opinion", datos.opinionTextual())
                    .query(Resena.class)
                    .single();
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La experiencia ya tiene una reseña.");
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La reseña no cumple las restricciones del autor o de la experiencia.");
        } catch (DataAccessException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "P0001".equals(sql.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La reseña requiere una visita realizada o un recorrido completado por su autor.");
            }
            throw ex;
        }
    }

    public Resena consultar(String codigoResena) {
        return jdbc.sql("""
                SELECT codigo_resena, tipo_doc_autor, numero_doc_autor,
                       nombre_estado_visita, nombre_municipio_visita,
                       nombre_parroquia_visita, id_hito_visita, fecha_hora_visita,
                       id_ruta_rec, fecha_inicio_rec, calificacion_estrellas,
                       indice_seg_percibida, opinion_textual, fecha_emision,
                       verif_recorrido_efectivo
                FROM evaluacion_experiencia
                WHERE codigo_resena = :codigo
                """)
                .param("codigo", codigoResena)
                .query(Resena.class)
                .optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La reseña no existe."));
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static boolean enRango(Integer valor) {
        return valor != null && valor >= 1 && valor <= 5;
    }

    public record Visita(
            String nombreEstado, String nombreMunicipio, String nombreParroquia,
            Integer idHito, OffsetDateTime fechaHora
    ) {}

    public record Recorrido(Integer idRuta, OffsetDateTime fechaInicio) {}

    public record Registro(
            String tipoDocAutor, String numeroDocAutor, Visita visita, Recorrido recorrido,
            Integer calificacionEstrellas, Integer indiceSegPercibida, String opinionTextual
    ) {}

    public record Resena(
            String codigoResena, String tipoDocAutor, String numeroDocAutor,
            String nombreEstadoVisita, String nombreMunicipioVisita, String nombreParroquiaVisita,
            Integer idHitoVisita, OffsetDateTime fechaHoraVisita,
            Integer idRutaRec, OffsetDateTime fechaInicioRec,
            Integer calificacionEstrellas, Integer indiceSegPercibida, String opinionTextual,
            OffsetDateTime fechaEmision, boolean verifRecorridoEfectivo
    ) {}
}
