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
@RequestMapping("/api/sliders")
public class SliderController {

    @Autowired private SliderService sliderService;

    // Admin
    @GetMapping("/admin")
    public ResponseEntity<List<RespuestaSliderDTO>> listarTodos(HttpSession session) {
        return ResponseEntity.ok(sliderService.listarTodos());
    }

    @PostMapping("/admin")
    public ResponseEntity<RespuestaSliderDTO> crear(@Valid SliderCreacionDTO dto, HttpSession session) throws IOException {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.status(HttpStatus.CREATED).body(sliderService.crear(dto, creadoPor));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<RespuestaSliderDTO> actualizar(@PathVariable Long id,
                                                         @Valid SliderActualizacionDTO dto,
                                                         HttpSession session) throws IOException {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        return ResponseEntity.ok(sliderService.actualizar(id, dto, modificadoPor));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        sliderService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }

    // Público
    @GetMapping("/activos")
    public ResponseEntity<List<RespuestaSliderDTO>> listarActivos() {
        return ResponseEntity.ok(sliderService.listarActivos());
    }
}