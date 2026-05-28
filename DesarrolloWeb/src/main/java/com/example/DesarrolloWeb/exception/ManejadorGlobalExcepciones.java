package com.example.DesarrolloWeb.exception;

import com.example.DesarrolloWeb.model.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.stream.Collectors;
@RestControllerAdvice
public class ManejadorGlobalExcepciones {
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ErrorResponse> manejarNegocio(NegocioException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (e instanceof UsuarioNoEncontradoException) status = HttpStatus.NOT_FOUND;
        else if (e instanceof CredencialesInvalidasException) status = HttpStatus.UNAUTHORIZED;
        else if (e instanceof UsuarioBloqueadoException) status = HttpStatus.LOCKED;
        else if (e instanceof UsuarioInactivoException) status = HttpStatus.FORBIDDEN;
        else if (e instanceof RecursoDuplicadoException) status = HttpStatus.CONFLICT;
        else if (e instanceof AccesoDenegadoException) status = HttpStatus.FORBIDDEN;
        return ResponseEntity.status(status).body(new ErrorResponse(e.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException e) {
        String errores = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("Errores de validación: " + errores));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarGenerico(Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno del servidor: " + e.getMessage()));
    }
}