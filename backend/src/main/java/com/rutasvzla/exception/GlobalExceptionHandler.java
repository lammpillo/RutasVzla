package com.rutasvzla.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDbConstraintViolation(DataIntegrityViolationException ex) {
        Throwable root = ex.getMostSpecificCause();
        String mensaje = (root != null && root.getMessage() != null) ? root.getMessage() : ex.getMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error de restricción en Base de Datos: " + mensaje);
    }
}