package com.example.DesarrolloWeb.exception;

import com.example.DesarrolloWeb.model.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;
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
    public ResponseEntity<?> manejarGenerico(Exception e, HttpServletRequest request) throws NoResourceFoundException {
        if (e instanceof NoResourceFoundException) {
            throw (NoResourceFoundException) e;
        }
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno del servidor: " + e.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> manejarArchivoGrande(MaxUploadSizeExceededException e) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new ErrorResponse("El archivo excede el tamaño máximo permitido (10MB)"));
    }

    @ExceptionHandler(PerfilInactivoException.class)
    public ResponseEntity<Map<String, Object>> handlePerfilInactivo(PerfilInactivoException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("mensaje", ex.getMessage());
        body.put("perfilId", ex.getPerfilId());
        body.put("nombreExistente", ex.getNombreExistente());
        body.put("estadoExistente", 0);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}