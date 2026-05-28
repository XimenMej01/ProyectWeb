package com.example.DesarrolloWeb.controller;

import com.example.DesarrolloWeb.model.dto.response.OpcionDTO;
import com.example.DesarrolloWeb.service.OpcionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/api/opciones")
public class OpcionController {
    @Autowired private OpcionService opcionService;
    @GetMapping
    public ResponseEntity<List<OpcionDTO>> listarOpciones() {
        return ResponseEntity.ok(opcionService.listarOpcionesActivas());
    }
}