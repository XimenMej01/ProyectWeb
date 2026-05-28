package com.example.DesarrolloWeb.controller;

import com.example.DesarrolloWeb.model.dto.request.*;
import com.example.DesarrolloWeb.model.dto.response.*;
import com.example.DesarrolloWeb.model.entity.Presentacion;
import com.example.DesarrolloWeb.model.entity.Producto;
import com.example.DesarrolloWeb.service.ProductoService;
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
@RequestMapping("/api/productos")
public class ProductoController {
    @Autowired private ProductoService productoService;
    // Productos
    @GetMapping
    public ResponseEntity<Page<RespuestaProductoDTO>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        return ResponseEntity.ok(productoService.listar(busqueda, PageRequest.of(pagina, tamano)));
    }
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaProductoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }
    @PostMapping
    public ResponseEntity<RespuestaProductoDTO> crear(@Valid @RequestBody ProductoCreacionDTO dto, HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Producto creado = productoService.crear(dto, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.obtenerPorId(creado.getId()));
    }
    @PutMapping("/{id}")
    public ResponseEntity<RespuestaProductoDTO> actualizar(@PathVariable Long id,
                                                           @Valid @RequestBody ProductoActualizacionDTO dto,
                                                           HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Producto actualizado = productoService.actualizar(id, dto, modificadoPor);
        return ResponseEntity.ok(productoService.obtenerPorId(actualizado.getId()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        productoService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }
    // Presentaciones (sub-recursos)
    @GetMapping("/{id}/presentaciones")
    public ResponseEntity<List<RespuestaPresentacionDTO>> listarPresentaciones(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.listarPresentacionesPorProducto(id));
    }
    @PostMapping("/{id}/presentaciones")
    public ResponseEntity<RespuestaPresentacionDTO> agregarPresentacion(@PathVariable Long id,
                                                                        @Valid @RequestBody PresentacionCreacionDTO dto,
                                                                        HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Presentacion nueva = productoService.agregarPresentacion(id, dto, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RespuestaPresentacionDTO(nueva));
    }
    @PutMapping("/presentaciones/{presentacionId}")
    public ResponseEntity<RespuestaPresentacionDTO> actualizarPresentacion(@PathVariable Long presentacionId,
                                                                           @Valid @RequestBody PresentacionActualizacionDTO dto,
                                                                           HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Presentacion actualizada = productoService.actualizarPresentacion(presentacionId, dto, modificadoPor);
        return ResponseEntity.ok(new RespuestaPresentacionDTO(actualizada));
    }
    @DeleteMapping("/presentaciones/{presentacionId}")
    public ResponseEntity<Void> eliminarPresentacion(@PathVariable Long presentacionId, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        productoService.eliminarPresentacion(presentacionId, modificadoPor);
        return ResponseEntity.noContent().build();
    }
}
