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
public class RecorridoService {
    private static final String COLUMNAS_RECORRIDO = """
            id_ruta, tipo_doc, numero_doc, fecha_inicio_rec,
            numero_rtn_guia, codigo_licencia_guia, fecha_fin_rec, completado
            """;
    private static final RowMapper<Recorrido> MAPEAR_RECORRIDO = (rs, fila) -> new Recorrido(
            rs.getInt("id_ruta"), rs.getString("tipo_doc"), rs.getString("numero_doc"),
            rs.getObject("fecha_inicio_rec", OffsetDateTime.class),
            rs.getString("numero_rtn_guia"), rs.getString("codigo_licencia_guia"),
            rs.getObject("fecha_fin_rec", OffsetDateTime.class), rs.getBoolean("completado"));
    private final JdbcClient jdbc;

    public RecorridoService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Adscripcion adscribir(Adscripcion datos) {
        if (datos.idRuta() == null || datos.idRuta() <= 0
                || vacio(datos.numeroRtn()) || vacio(datos.codigoLicencia())) {
            throw error(HttpStatus.BAD_REQUEST, "Indica una ruta, el RTN y el código de licencia.");
        }

        try {
            jdbc.sql("""
                    INSERT INTO adscrito (numero_rtn, codigo_licencia, id_ruta)
                    VALUES (:rtn, :licencia, :ruta)
                    """)
                    .param("rtn", datos.numeroRtn())
                    .param("licencia", datos.codigoLicencia())
                    .param("ruta", datos.idRuta())
                    .update();
        } catch (DuplicateKeyException ex) {
            throw error(HttpStatus.CONFLICT, "El guía ya está adscrito a esta ruta.");
        } catch (DataIntegrityViolationException ex) {
            throw error(HttpStatus.BAD_REQUEST, "La ruta o el guía indicado no existe.");
        }
        return datos;
    }

    public List<Adscripcion> consultarAdscripciones(int idRuta) {
        return jdbc.sql("""
                SELECT id_ruta, numero_rtn, codigo_licencia
                FROM adscrito WHERE id_ruta = :ruta
                ORDER BY numero_rtn, codigo_licencia
                """)
                .param("ruta", idRuta)
                .query((rs, fila) -> new Adscripcion(rs.getInt("id_ruta"),
                        rs.getString("numero_rtn"), rs.getString("codigo_licencia")))
                .list();
    }

    public void desadscribir(int idRuta, String numeroRtn, String codigoLicencia) {
        int filas = jdbc.sql("""
                DELETE FROM adscrito
                WHERE id_ruta = :ruta AND numero_rtn = :rtn AND codigo_licencia = :licencia
                """)
                .param("ruta", idRuta)
                .param("rtn", numeroRtn)
                .param("licencia", codigoLicencia)
                .update();
        if (filas == 0) {
            throw error(HttpStatus.NOT_FOUND, "Adscripción no encontrada.");
        }
    }

    public Recorrido registrar(Registro datos) {
        if (datos.idRuta() == null || datos.idRuta() <= 0 || vacio(datos.tipoDoc())
                || vacio(datos.numeroDoc()) || datos.fechaInicio() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Indica la ruta, el documento y la fecha de inicio.");
        }
        if ((datos.numeroRtnGuia() == null) != (datos.codigoLicenciaGuia() == null)
                || (datos.numeroRtnGuia() != null
                    && (vacio(datos.numeroRtnGuia()) || vacio(datos.codigoLicenciaGuia())))) {
            throw error(HttpStatus.BAD_REQUEST, "Indica ambos datos del guía o deja ambos sin valor.");
        }

        try {
            return jdbc.sql("""
                    INSERT INTO recorrido (id_ruta, tipo_doc, numero_doc, fecha_inicio_rec,
                                           numero_rtn_guia, codigo_licencia_guia)
                    VALUES (:ruta, :tipo, :numero, :inicio, :rtn, :licencia)
                    RETURNING
                    """ + COLUMNAS_RECORRIDO)
                    .param("ruta", datos.idRuta())
                    .param("tipo", datos.tipoDoc())
                    .param("numero", datos.numeroDoc())
                    .param("inicio", datos.fechaInicio())
                    .param("rtn", datos.numeroRtnGuia(), java.sql.Types.VARCHAR)
                    .param("licencia", datos.codigoLicenciaGuia(), java.sql.Types.VARCHAR)
                    .query(MAPEAR_RECORRIDO).single();
        } catch (DuplicateKeyException ex) {
            throw error(HttpStatus.CONFLICT, "El recorrido ya existe.");
        } catch (DataIntegrityViolationException ex) {
            throw error(HttpStatus.BAD_REQUEST, "Verifica la ruta, el visitante y el guía.");
        }
    }

    public List<Recorrido> listar() {
        return jdbc.sql("SELECT " + COLUMNAS_RECORRIDO + """
                FROM recorrido
                ORDER BY fecha_inicio_rec DESC
                """)
                .query(MAPEAR_RECORRIDO).list();
    }

    public List<Recorrido> consultar(int idRuta, String tipoDoc, String numeroDoc) {
        return jdbc.sql("SELECT " + COLUMNAS_RECORRIDO + """
                FROM recorrido
                WHERE id_ruta = :ruta AND tipo_doc = :tipo AND numero_doc = :numero
                ORDER BY fecha_inicio_rec DESC
                """)
                .param("ruta", idRuta).param("tipo", tipoDoc).param("numero", numeroDoc)
                .query(MAPEAR_RECORRIDO).list();
    }

    public Recorrido completar(int idRuta, String tipoDoc, String numeroDoc, Cierre datos) {
        if (datos.fechaInicio() == null || datos.fechaFin() == null
                || !datos.fechaFin().isAfter(datos.fechaInicio())
                || datos.fechaFin().isAfter(OffsetDateTime.now())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La fecha de fin debe ser posterior al inicio y no puede estar en el futuro.");
        }

        return jdbc.sql("""
                UPDATE recorrido SET fecha_fin_rec = :fin, completado = TRUE
                WHERE id_ruta = :ruta AND tipo_doc = :tipo AND numero_doc = :numero
                  AND fecha_inicio_rec = :inicio AND NOT completado
                RETURNING
                """ + COLUMNAS_RECORRIDO)
                .param("ruta", idRuta).param("tipo", tipoDoc).param("numero", numeroDoc)
                .param("inicio", datos.fechaInicio()).param("fin", datos.fechaFin())
                .query(MAPEAR_RECORRIDO).optional()
                .orElseThrow(() -> error(HttpStatus.CONFLICT,
                        "No hay un recorrido pendiente con esa clave."));
    }

    public void eliminar(int idRuta, String tipoDoc, String numeroDoc, OffsetDateTime fechaInicio) {
        int filas = jdbc.sql("""
                DELETE FROM recorrido
                WHERE id_ruta = :ruta AND tipo_doc = :tipo AND numero_doc = :numero
                  AND fecha_inicio_rec = :inicio
                """)
                .param("ruta", idRuta).param("tipo", tipoDoc).param("numero", numeroDoc)
                .param("inicio", fechaInicio)
                .update();
        if (filas == 0) {
            throw error(HttpStatus.NOT_FOUND, "Recorrido no encontrado.");
        }
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }

    public record Adscripcion(Integer idRuta, String numeroRtn, String codigoLicencia) {}

    public record Registro(Integer idRuta, String tipoDoc, String numeroDoc, OffsetDateTime fechaInicio,
                           String numeroRtnGuia, String codigoLicenciaGuia) {}

    public record Cierre(OffsetDateTime fechaInicio, OffsetDateTime fechaFin) {}

    public record Recorrido(int idRuta, String tipoDoc, String numeroDoc, OffsetDateTime fechaInicio,
                            String numeroRtnGuia, String codigoLicenciaGuia,
                            OffsetDateTime fechaFin, boolean completado) {}
}
