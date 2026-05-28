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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    //  PRODUCTOS
    @GetMapping("/productos")
    public ResponseEntity<Page<RespuestaProductoDTO>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        return ResponseEntity.ok(productoService.listar(busqueda, PageRequest.of(pagina, tamano)));
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<RespuestaProductoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping(value = "/productos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RespuestaProductoDTO> crearProducto(
            @RequestParam("nombre") String nombre,
            @RequestParam("principioActivo") String principioActivo,
            @RequestParam("concentracion") String concentracion,
            @RequestParam("registroSanitario") String registroSanitario,
            @RequestParam("laboratorio") String laboratorio,
            @RequestParam("formaFarmaceutica") String formaFarmaceutica,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria,
            @RequestParam(value = "estado", defaultValue = "1") Integer estado,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) throws IOException {

        ProductoCreacionDTO dto = new ProductoCreacionDTO(
                nombre, descripcion, principioActivo, concentracion,
                registroSanitario, laboratorio, formaFarmaceutica,
                idCategoria, estado
        );
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Producto creado = productoService.crear(dto, fotoFile, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.obtenerPorId(creado.getId()));
    }

    @PutMapping(value = "/productos/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RespuestaProductoDTO> actualizarProducto(
            @PathVariable Long id,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "descripcion", required = false) String descripcion,
            @RequestParam(value = "principioActivo", required = false) String principioActivo,
            @RequestParam(value = "concentracion", required = false) String concentracion,
            @RequestParam(value = "registroSanitario", required = false) String registroSanitario,
            @RequestParam(value = "laboratorio", required = false) String laboratorio,
            @RequestParam(value = "formaFarmaceutica", required = false) String formaFarmaceutica,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria,
            @RequestParam(value = "estado", required = false) Integer estado,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) throws IOException {

        ProductoActualizacionDTO dto = new ProductoActualizacionDTO(
                nombre, descripcion, principioActivo, concentracion,
                registroSanitario, laboratorio, formaFarmaceutica,
                idCategoria, estado
        );
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Producto actualizado = productoService.actualizar(id, dto, fotoFile, modificadoPor);
        return ResponseEntity.ok(productoService.obtenerPorId(actualizado.getId()));
    }

    @DeleteMapping("/productos/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        productoService.eliminar(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }

    // PRESENTACIONES
    @GetMapping("/productos/{id}/presentaciones")
    public ResponseEntity<List<RespuestaPresentacionDTO>> listarPresentaciones(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.listarPresentacionesPorProducto(id));
    }

    @PostMapping(value = "/productos/{id}/presentaciones", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RespuestaPresentacionDTO> agregarPresentacion(
            @PathVariable Long id,
            @RequestParam("nombre") String nombre,
            @RequestParam("sku") String sku,
            @RequestParam(value = "codigoBarras", required = false) String codigoBarras,
            @RequestParam(value = "cantidad", required = false) Integer cantidad,
            @RequestParam(value = "unidadMedida", required = false) String unidadMedida,
            @RequestParam(value = "precioCosto", required = false) java.math.BigDecimal precioCosto,
            @RequestParam(value = "precioVenta", required = false) java.math.BigDecimal precioVenta,
            @RequestParam(value = "porcentajeOferta", defaultValue = "0") Integer porcentajeOferta,
            @RequestParam(value = "stock", defaultValue = "0") Integer stock,
            @RequestParam(value = "stockMinimo", defaultValue = "0") Integer stockMinimo,
            @RequestParam(value = "peso", required = false) java.math.BigDecimal peso,
            @RequestParam(value = "garantiaMeses", defaultValue = "0") Integer garantiaMeses,
            @RequestParam(value = "esPrincipal", defaultValue = "false") Boolean esPrincipal,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) throws IOException {

        PresentacionCreacionDTO dto = new PresentacionCreacionDTO(
                nombre, sku, codigoBarras, cantidad, unidadMedida,
                precioCosto, precioVenta, porcentajeOferta, stock, stockMinimo,
                peso, garantiaMeses, esPrincipal
        );
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Presentacion nueva = productoService.agregarPresentacion(id, dto, fotoFile, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RespuestaPresentacionDTO(nueva));
    }

    @PutMapping(value = "/presentaciones/{presentacionId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RespuestaPresentacionDTO> actualizarPresentacion(
            @PathVariable Long presentacionId,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "sku", required = false) String sku,
            @RequestParam(value = "codigoBarras", required = false) String codigoBarras,
            @RequestParam(value = "cantidad", required = false) Integer cantidad,
            @RequestParam(value = "unidadMedida", required = false) String unidadMedida,
            @RequestParam(value = "precioCosto", required = false) java.math.BigDecimal precioCosto,
            @RequestParam(value = "precioVenta", required = false) java.math.BigDecimal precioVenta,
            @RequestParam(value = "porcentajeOferta", required = false) Integer porcentajeOferta,
            @RequestParam(value = "stock", required = false) Integer stock,
            @RequestParam(value = "stockMinimo", required = false) Integer stockMinimo,
            @RequestParam(value = "peso", required = false) java.math.BigDecimal peso,
            @RequestParam(value = "garantiaMeses", required = false) Integer garantiaMeses,
            @RequestParam(value = "esPrincipal", required = false) Boolean esPrincipal,
            @RequestParam(value = "estado", required = false) Integer estado,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) throws IOException {

        PresentacionActualizacionDTO dto = new PresentacionActualizacionDTO(
                nombre, sku, codigoBarras, cantidad, unidadMedida,
                precioCosto, precioVenta, porcentajeOferta, stock, stockMinimo,
                peso, garantiaMeses, esPrincipal, estado
        );
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Presentacion actualizada = productoService.actualizarPresentacion(presentacionId, dto, fotoFile, modificadoPor);
        return ResponseEntity.ok(new RespuestaPresentacionDTO(actualizada));
    }

    @DeleteMapping("/presentaciones/{presentacionId}")
    public ResponseEntity<Void> eliminarPresentacion(@PathVariable Long presentacionId, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        productoService.eliminarPresentacion(presentacionId, modificadoPor);
        return ResponseEntity.noContent().build();
    }

    //  SELECTOR DINÁMICO DE PRESENTACIONES
    @GetMapping("/presentaciones/disponibles")
    public ResponseEntity<List<RespuestaPresentacionDTO>> listarPresentacionesDisponibles() {
        return ResponseEntity.ok(productoService.listarPresentacionesDisponibles());
    }
}