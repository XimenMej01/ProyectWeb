package com.example.DesarrolloWeb.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/logos")
public class LogoController {

    @Autowired private LogoService logoService;

    // ------ Administración (requiere autenticación y permiso) ------
    @GetMapping("/admin")
    public ResponseEntity<List<RespuestaLogoDTO>> listarTodos(HttpSession session) {
        // Asumimos que el interceptor ya verificó autenticación y permisos
        return ResponseEntity.ok(logoService.listarTodos());
    }

    @PostMapping("/admin")
    public ResponseEntity<RespuestaLogoDTO> crear(@Valid LogoCreacionDTO dto, HttpSession session) throws IOException {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.status(HttpStatus.CREATED).body(logoService.crear(dto, creadoPor));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<RespuestaLogoDTO> actualizar(@PathVariable Long id,
                                                       @Valid LogoActualizacionDTO dto,
                                                       HttpSession session) throws IOException {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.ok(logoService.actualizar(id, dto, modificadoPor));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        logoService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }

    // ------ Endpoints públicos (para la página web) ------
    @GetMapping("/activo")
    public ResponseEntity<RespuestaLogoDTO> obtenerLogoActivo() {
        RespuestaLogoDTO logo = logoService.obtenerLogoActivo();
        if (logo == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(logo);
    }
}