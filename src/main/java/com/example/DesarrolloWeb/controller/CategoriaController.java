package com.example.DesarrolloWeb.controller;
import com.example.DesarrolloWeb.model.dto.request.CategoriaCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.CategoriaActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaCategoriaDTO;
import com.example.DesarrolloWeb.model.entity.Categoria;
import com.example.DesarrolloWeb.service.CategoriaService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<Page<RespuestaCategoriaDTO>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        return ResponseEntity.ok(categoriaService.listar(busqueda, PageRequest.of(pagina, tamano)));
    }

    @GetMapping("/activas")
    public ResponseEntity<List<RespuestaCategoriaDTO>> listarActivas() {
        return ResponseEntity.ok(categoriaService.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCategoriaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<RespuestaCategoriaDTO> crear(@Valid @RequestBody CategoriaCreacionDTO dto, HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Categoria creada = categoriaService.crear(dto, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RespuestaCategoriaDTO(creada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaCategoriaDTO> actualizar(@PathVariable Long id,
                                                            @Valid @RequestBody CategoriaActualizacionDTO dto,
                                                            HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Categoria actualizada = categoriaService.actualizar(id, dto, modificadoPor);
        return ResponseEntity.ok(new RespuestaCategoriaDTO(actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        categoriaService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }
}