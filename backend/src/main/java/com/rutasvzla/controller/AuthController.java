package com.rutasvzla.controller;

import com.rutasvzla.security.TokenStore;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    public record LoginRequest(String usuario, String contrasena) {
    }

    public record LoginResponse(String token, String usuario, boolean esSuperusuario,
                                Map<String, List<String>> permisos) {
    }

    public record ErrorResponse(String mensaje) {
    }

    @PersistenceContext
    private EntityManager entityManager;

    private final TokenStore tokenStore;

    @Value("${app.auth.admin.usuario:admin}")
    private String adminUsuario;

    @Value("${app.auth.admin.contrasena:admin123}")
    private String adminContrasena;

    @Value("${app.auth.lector.usuario:lector}")
    private String lectorUsuario;

    @Value("${app.auth.lector.contrasena:lector123}")
    private String lectorContrasena;

    public AuthController(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req == null || req.usuario() == null || req.usuario().isBlank()
                || req.contrasena() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Usuario y contraseña son obligatorios."));
        }

        String usuario = req.usuario().trim();

        boolean esAdmin = usuario.equals(adminUsuario) && req.contrasena().equals(adminContrasena);
        boolean esLector = usuario.equals(lectorUsuario) && req.contrasena().equals(lectorContrasena);

        if (!esAdmin && !esLector) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Credenciales inválidas."));
        }

        String rolApp = esAdmin ? "ADMIN" : "LECTOR";
        String rolPostgres = esAdmin ? "rol_rutas_admin" : "rol_rutas_lector";

        String token = UUID.randomUUID().toString();
        tokenStore.guardar(token, usuario, rolApp, rolPostgres);

        Map<String, List<String>> permisos = cargarPermisosDesdePostgres(rolPostgres);
        // esSuperusuario = false para que el frontend respete los privilegios reales de PostgreSQL
        return ResponseEntity.ok(new LoginResponse(token, usuario, false, permisos));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Token no proporcionado."));
        }
        String token = authHeader.substring("Bearer ".length()).trim();
        TokenStore.SesionActiva sesion = tokenStore.obtener(token);
        if (sesion == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Token inválido o expirado."));
        }

        Map<String, List<String>> permisos = cargarPermisosDesdePostgres(sesion.rolPostgres());
        return ResponseEntity.ok(new LoginResponse(token, sesion.usuario(), false, permisos));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            tokenStore.eliminar(authHeader.substring("Bearer ".length()).trim());
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Consulta los privilegios reales otorgados en PostgreSQL (DCL) mediante
     * information_schema.role_table_grants para el rol de base de datos asociado.
     */
    @SuppressWarnings("unchecked")
    private Map<String, List<String>> cargarPermisosDesdePostgres(String rolPostgres) {
        Map<String, List<String>> permisos = new LinkedHashMap<>();
        try {
            List<Object[]> filas = entityManager.createNativeQuery("""
                SELECT LOWER(table_name), privilege_type
                FROM information_schema.role_table_grants
                WHERE table_schema = 'public'
                  AND grantee = :rol
                  AND privilege_type IN ('SELECT', 'INSERT', 'UPDATE', 'DELETE')
                ORDER BY table_name, privilege_type
            """)
                    .setParameter("rol", rolPostgres)
                    .getResultList();

            for (Object[] fila : filas) {
                String tabla = String.valueOf(fila[0]);
                String privilegio = String.valueOf(fila[1]);
                permisos.computeIfAbsent(tabla, k -> new ArrayList<>()).add(privilegio);
            }
        } catch (Exception ex) {
            // Respaldo vacío si falla la consulta al diccionario de datos
        }
        return permisos;
    }
}