package com.rutasvzla.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.sql.Types;

@Service
public class CredencialDigitalService {
    private final JdbcClient jdbc;

    public CredencialDigitalService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Credencial emitir(Emision datos) {
        if (vacio(datos.tipoDoc()) || vacio(datos.numeroDoc())
                || vacio(datos.nombreEstado()) || vacio(datos.nombreMunicipio())
                || vacio(datos.nombreParroquia()) || datos.idHito() == null
                || datos.idHito() <= 0 || datos.fechaHoraProgram() == null
                || datos.montoAbonado() == null || datos.montoAbonado().signum() < 0
                || datos.cantidadBenef() == null || datos.cantidadBenef() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica el visitante, la clave del hito, la fecha, el monto y los beneficiarios.");
        }

        try {
            return jdbc.sql("""
                    INSERT INTO credencial_digital (
                        codigo_verificacion, tipo_doc, numero_doc, nombre_estado,
                        nombre_municipio, nombre_parroquia, id_hito,
                        fecha_hora_program, monto_abonado, cantidad_benef
                    )
                    VALUES (
                        :codigo, :tipoDoc, :numeroDoc, :estado, :municipio,
                        :parroquia, :idHito, :fecha, :monto, :beneficiarios
                    )
                    RETURNING *
                    """)
                    .param("codigo", UUID.randomUUID().toString())
                    .param("tipoDoc", datos.tipoDoc())
                    .param("numeroDoc", datos.numeroDoc())
                    .param("estado", datos.nombreEstado())
                    .param("municipio", datos.nombreMunicipio())
                    .param("parroquia", datos.nombreParroquia())
                    .param("idHito", datos.idHito())
                    .param("fecha", datos.fechaHoraProgram())
                    .param("monto", datos.montoAbonado())
                    .param("beneficiarios", datos.cantidadBenef())
                    .query(Credencial.class)
                    .single();
        } catch (DataAccessException ex) {
            throw traducirError(ex,
                    "Verifica el visitante, la clave del hito, su horario y los datos de emisión.");
        }
    }

    public Credencial consultar(String codigo) {
        return jdbc.sql("""
                SELECT * FROM credencial_digital
                WHERE codigo_verificacion = :codigo
                """)
                .param("codigo", codigo)
                .query(Credencial.class)
                .optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La credencial no existe."));
    }

    @Transactional
    public Credencial canjear(String codigo, CanjeGuia datos) {
        if (vacio(datos.numeroRtnGuia()) || vacio(datos.codigoLicenciaGuia())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica el RTN y el código de licencia del guía.");
        }

        return ejecutarCanje(codigo, null, null,
                datos.numeroRtnGuia(), datos.codigoLicenciaGuia());
    }

    @Transactional
    public Credencial canjearPorComercio(String codigo, CanjeComercio datos) {
        if (vacio(datos.rif()) || vacio(datos.razonSocial())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indica el RIF y la razón social del comercio.");
        }

        return ejecutarCanje(codigo, datos.rif().trim(), datos.razonSocial().trim(),
                null, null);
    }

    private Credencial ejecutarCanje(String codigo, String rif, String razonSocial,
                                     String rtn, String licencia) {
        String estado = jdbc.sql("""
            SELECT estado_pase
            FROM credencial_digital
            WHERE codigo_verificacion = :codigo
            FOR UPDATE
            """)
                .param("codigo", codigo)
                .query(String.class)
                .optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La credencial no existe."));

        if (!"emitido".equals(estado)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede canjear una credencial emitida.");
        }

        try {
            jdbc.sql("""
                SELECT fn_canjear_credencial(:codigo, :rif, :razonSocial, :rtn, :licencia)
                """)
                    .param("codigo", codigo)
                    .param("rif", rif, Types.VARCHAR)
                    .param("razonSocial", razonSocial, Types.VARCHAR)
                    .param("rtn", rtn, Types.VARCHAR)
                    .param("licencia", licencia, Types.VARCHAR)
                    .query(OffsetDateTime.class)
                    .single();

            return consultar(codigo);
        } catch (DataAccessException ex) {
            throw traducirError(ex,
                    "Verifica el validador, la fecha programada y el horario del hito.");
        }
    }

    private static RuntimeException traducirError(DataAccessException ex, String mensaje) {
        if (ex instanceof DataIntegrityViolationException
                || (ex.getMostSpecificCause() instanceof SQLException sql
                && "P0001".equals(sql.getSQLState()))) {
            return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje, ex);
        }
        return ex;
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    public record Emision(
            String tipoDoc, String numeroDoc, String nombreEstado, String nombreMunicipio,
            String nombreParroquia, Integer idHito, OffsetDateTime fechaHoraProgram,
            BigDecimal montoAbonado, Integer cantidadBenef
    ) {}

    public record CanjeGuia(String numeroRtnGuia, String codigoLicenciaGuia) {}

    public record CanjeComercio(String rif, String razonSocial) {}

    public record Credencial(
            String codigoVerificacion, String estadoPase, OffsetDateTime fechaHoraProgram,
            BigDecimal montoAbonado, Integer cantidadBenef, OffsetDateTime fechaHoraCanje,
            String tipoDoc, String numeroDoc, String nombreEstado, String nombreMunicipio,
            String nombreParroquia, Integer idHito, String rifComercioValida,
            String razonSocialComercioValida, String numeroRtnGuiaValida,
            String codigoLicenciaGuiaValida
    ) {}
}
