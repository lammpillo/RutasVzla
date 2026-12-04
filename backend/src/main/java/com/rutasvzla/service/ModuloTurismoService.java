package com.rutasvzla.service;

import com.rutasvzla.model.*;
import com.rutasvzla.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModuloTurismoService {

    private final ViaRepository viaRepo;
    private final TramoRepository tramoRepo;
    private final RutaTuristicaRepository rutaRepo;
    private final DetalleRutaParadaRepository detalleRepo;

    public ModuloTurismoService(ViaRepository viaRepo, TramoRepository tramoRepo,
            RutaTuristicaRepository rutaRepo, DetalleRutaParadaRepository detalleRepo) {
        this.viaRepo = viaRepo;
        this.tramoRepo = tramoRepo;
        this.rutaRepo = rutaRepo;
        this.detalleRepo = detalleRepo;
    }

    // R15: Crea la Vía y su primer Tramo en la misma transacción antes del COMMIT
    @Transactional
    public Via crearViaConTramoInicial(Via via, Tramo tramoInicial) {
        Via viaGuardada = viaRepo.save(via);
        if (tramoInicial != null) {
            if (tramoInicial.getId() == null) {
                tramoInicial.setId(new TramoId(viaGuardada.getIdVia(), 1));
            } else {
                tramoInicial.getId().setIdVia(viaGuardada.getIdVia());
            }
            tramoRepo.save(tramoInicial);
        }
        return viaGuardada;
    }

    // Participación total: Crea la Ruta y su primer Detalle (secuencia 1) en la
    // misma transacción
    @Transactional
    public RutaTuristica crearRutaConDetalleInicial(RutaTuristica ruta, DetalleRutaParada detalleInicial) {
        RutaTuristica rutaGuardada = rutaRepo.save(ruta);
        if (detalleInicial != null) {
            if (detalleInicial.getId() == null) {
                detalleInicial.setId(new DetalleRutaParadaId(rutaGuardada.getIdRuta(), 1));
            } else {
                detalleInicial.getId().setIdRuta(rutaGuardada.getIdRuta());
            }
            detalleRepo.save(detalleInicial);
        }
        return rutaGuardada;
    }
}
