package com.rutasvzla.service;

import java.util.List;
import java.util.Set;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.rutasvzla.model.ComercioAliado;
import com.rutasvzla.repository.ComercioAliadoRepository;
import com.rutasvzla.repository.UsuarioJuridicoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComercioAliadoService {

    private final UsuarioJuridicoRepository usuarioJuridicoRepo;
    private final ComercioAliadoRepository comercioRepo;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> CATEGORIAS_VALIDAS = Set.of(
        "gastronomico", "sanitario", "alquiler_equipos", "artesanal", "hospedaje", "otro"
    );

    @Transactional
    public ComercioAliado registrarComercio(ComercioAliado comercio) {
        if (comercio.getRif() == null || !comercio.getRif().matches("^[JVEGPC]-[0-9]{8}-[0-9]$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de RIF inválido.");
        }
        // Restricción 30: Partición disjunta en UsuarioJuridico
        if (usuarioJuridicoRepo.existsByRif(comercio.getRif())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "El RIF ya está registrado como Usuario Jurídico (Comercio o Institución).");
        }
        if (comercioRepo.existsByRazonSocial(comercio.getRazonSocial())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La razón social ya está registrada.");
        }
        if (!CATEGORIAS_VALIDAS.contains(comercio.getCategoriaComercial())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría comercial no permitida.");
        }
        if (comercio.getAforoPersonas() == null || comercio.getAforoPersonas() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aforo debe ser mayor a cero.");
        }
        // Restricción 28: Hora de apertura anterior al cierre
        if (!comercio.getHoraAperturaCom().isBefore(comercio.getHoraCierreCom())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de apertura debe ser anterior al cierre.");
        }
        if (comercio.getCuentaBancariaInst() == null || !comercio.getCuentaBancariaInst().matches("^[0-9]{20}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta bancaria debe tener 20 dígitos.");
        }
        comercio.setContraseniaUj(passwordEncoder.encode(comercio.getContraseniaUj()));
        return comercioRepo.save(comercio);
    }

    @Transactional(readOnly = true)
    public List<ComercioAliado> listarTodos() {
        return comercioRepo.findAll();
    }

    @Transactional
    public ComercioAliado actualizarComercio(String rif, ComercioAliado datos) {
        ComercioAliado existente = comercioRepo.findById(rif)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comercio aliado no encontrado."));

        if (!CATEGORIAS_VALIDAS.contains(datos.getCategoriaComercial())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría comercial no permitida.");
        }
        if (datos.getAforoPersonas() == null || datos.getAforoPersonas() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El aforo debe ser mayor a cero.");
        }
        if (!datos.getHoraAperturaCom().isBefore(datos.getHoraCierreCom())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La hora de apertura debe ser anterior al cierre.");
        }
        if (datos.getCuentaBancariaInst() == null || !datos.getCuentaBancariaInst().matches("^[0-9]{20}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cuenta bancaria debe tener 20 dígitos.");
        }

        existente.setCategoriaComercial(datos.getCategoriaComercial());
        existente.setAforoPersonas(datos.getAforoPersonas());
        existente.setNumeroPermisoSanitario(datos.getNumeroPermisoSanitario());
        existente.setHoraAperturaCom(datos.getHoraAperturaCom());
        existente.setHoraCierreCom(datos.getHoraCierreCom());
        existente.setCuentaBancariaInst(datos.getCuentaBancariaInst());
        return comercioRepo.save(existente);
    }

    /**
     * Función complementaria a CredencialDigitalService (Módulo C):
     * Permite a un Comercio Aliado validar y canjear una credencial digital en estado 'emitido'.
     */
    @Transactional
    public String canjearCredencialPorComercio(String codigoVerificacion, String rifComercio) {
        ComercioAliado comercio = comercioRepo.findById(rifComercio)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comercio aliado no encontrado."));

        String estadoActual = comercioRepo.findEstadoCredencial(codigoVerificacion);
        if (estadoActual == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La credencial digital no existe.");
        }
        if (!"emitido".equals(estadoActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se puede canjear una credencial emitida.");
        }

        try {
            return comercioRepo.ejecutarCanjeComercio(
                codigoVerificacion, comercio.getRif(), comercio.getRazonSocial()
            );
        } catch (DataAccessException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se pudo canjear la credencial: verifica la fecha programada y el horario del hito.",
                ex
            );
        }
    }
}