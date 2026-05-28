package com.example.DesarrolloWeb.controller;


import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/redes-sociales")
public class RedSocialController {

    @Autowired private RedSocialService redSocialService;

    // Admin
    @GetMapping("/admin")
    public ResponseEntity<List<RespuestaRedSocialDTO>> listarTodas(HttpSession session) {
        return ResponseEntity.ok(redSocialService.listarTodas());
    }

    @PostMapping("/admin")
    public ResponseEntity<RespuestaRedSocialDTO> crear(@Valid @RequestBody RedSocialCreacionDTO dto, HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.status(HttpStatus.CREATED).body(redSocialService.crear(dto, creadoPor));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<RespuestaRedSocialDTO> actualizar(@PathVariable Long id,
                                                            @Valid @RequestBody RedSocialActualizacionDTO dto,
                                                            HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.ok(redSocialService.actualizar(id, dto, modificadoPor));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        redSocialService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }

    // Público (footer)
    @GetMapping("/activas")
    public ResponseEntity<List<RespuestaRedSocialDTO>> listarActivas() {
        return ResponseEntity.ok(redSocialService.listarActivas());
    }
}