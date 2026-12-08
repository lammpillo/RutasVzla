package com.rutasvzla.security;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    public record SesionActiva(String usuario, String rolApp, String rolPostgres) {}

    private final Map<String, SesionActiva> tokens = new ConcurrentHashMap<>();

    public void guardar(String token, String usuario, String rolApp, String rolPostgres) {
        tokens.put(token, new SesionActiva(usuario, rolApp, rolPostgres));
    }

    public SesionActiva obtener(String token) {
        return tokens.get(token);
    }

    public void eliminar(String token) {
        tokens.remove(token);
    }
}