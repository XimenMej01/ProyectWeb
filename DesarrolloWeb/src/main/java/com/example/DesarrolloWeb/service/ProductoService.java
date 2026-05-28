package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.request.*;
import com.example.DesarrolloWeb.model.dto.response.*;
import com.example.DesarrolloWeb.model.entity.*;
import com.example.DesarrolloWeb.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class ProductoService {
    @Autowired private ProductoRepository productoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private PresentacionRepository presentacionRepository;
    public Page<RespuestaProductoDTO> listar(String busqueda, Pageable pageable) {
        Page<Producto> page;
        if (busqueda == null || busqueda.isBlank())
            page = productoRepository.findByNombreContainingOrSkuContainingAndEstadoNot("", "", 2, pageable);
        else
            page = productoRepository.findByNombreContainingOrSkuContainingAndEstadoNot(busqueda, busqueda, 2, pageable);
        return page.map(this::toDtoConPresentaciones);
    }
    public RespuestaProductoDTO obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));
        return toDtoConPresentaciones(producto);
    }
    @Transactional
    public Producto crear(ProductoCreacionDTO dto, String creadoPor) {
        validarUnicidadSkuCodigo(dto.sku(), dto.codigoBarras(), null);
        Categoria categoria = null;
        if (dto.idCategoria() != null) {
            categoria = categoriaRepository.findById(dto.idCategoria())
                    .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
            if (categoria.getEstado() != 1)
                throw new NegocioException("No se puede asignar una categoría inactiva");
        }
        Producto producto = Producto.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .marca(dto.marca())
                .modelo(dto.modelo())
                .sku(dto.sku())
                .codigoBarras(dto.codigoBarras())
                .categoria(categoria)
                .precioCosto(dto.precioCosto())
                .precioVenta(dto.precioVenta())
                .porcentajeOferta(dto.porcentajeOferta() != null ? dto.porcentajeOferta() : 0)
                .stock(dto.stock() != null ? dto.stock() : 0)
                .stockMinimo(dto.stockMinimo() != null ? dto.stockMinimo() : 0)
                .peso(dto.peso())
                .garantiaMeses(dto.garantiaMeses() != null ? dto.garantiaMeses() : 0)
                .estado(dto.estado() != null ? dto.estado() : 1)
                .build();
        producto.setAuditoria(creadoPor, true);
        Producto saved = productoRepository.save(producto);
        // Si se envía idPresentacionPrincipal, se asignará después de crear presentaciones (debe hacerse en actualización)
        return saved;
    }
    @Transactional
    public Producto actualizar(Long id, ProductoActualizacionDTO dto, String modificadoPor) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));
        if (dto.sku() != null && !dto.sku().equals(producto.getSku())) {
            validarUnicidadSkuCodigo(dto.sku(), null, id);
            producto.setSku(dto.sku());
        }
        if (dto.codigoBarras() != null && !dto.codigoBarras().equals(producto.getCodigoBarras())) {
            validarUnicidadSkuCodigo(null, dto.codigoBarras(), id);
            producto.setCodigoBarras(dto.codigoBarras());
        }
        if (dto.nombre() != null) producto.setNombre(dto.nombre());
        if (dto.descripcion() != null) producto.setDescripcion(dto.descripcion());
        if (dto.marca() != null) producto.setMarca(dto.marca());
        if (dto.modelo() != null) producto.setModelo(dto.modelo());
        if (dto.idCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                    .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
            if (categoria.getEstado() != 1) throw new NegocioException("Categoría inactiva");
            producto.setCategoria(categoria);
        }
        if (dto.precioCosto() != null) producto.setPrecioCosto(dto.precioCosto());
        if (dto.precioVenta() != null) producto.setPrecioVenta(dto.precioVenta());
        if (dto.porcentajeOferta() != null) producto.setPorcentajeOferta(dto.porcentajeOferta());
        if (dto.stock() != null) producto.setStock(dto.stock());
        if (dto.stockMinimo() != null) producto.setStockMinimo(dto.stockMinimo());
        if (dto.peso() != null) producto.setPeso(dto.peso());
        if (dto.garantiaMeses() != null) producto.setGarantiaMeses(dto.garantiaMeses());
        if (dto.estado() != null) {
            producto.setEstado(dto.estado());
            if (dto.estado() == 2) producto.setFechaEliminacion(LocalDateTime.now());
            else producto.setFechaEliminacion(null);
        }
        if (dto.idPresentacionPrincipal() != null) {
            Presentacion pp = presentacionRepository.findById(dto.idPresentacionPrincipal())
                    .orElseThrow(() -> new NegocioException("Presentación no encontrada"));
            if (!pp.getProducto().getId().equals(id))
                throw new NegocioException("La presentación principal debe pertenecer a este producto");
            producto.setPresentacionPrincipal(pp);
        }
        producto.setAuditoria(modificadoPor, false);
        return productoRepository.save(producto);
    }
    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));
        producto.setEstado(2);
        producto.setFechaEliminacion(LocalDateTime.now());
        producto.setAuditoria(modificadoPor, false);
        productoRepository.save(producto);
    }
    // --- Gestión de presentaciones ---
    @Transactional
    public Presentacion agregarPresentacion(Long productoId, PresentacionCreacionDTO dto, String creadoPor) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));
        if (presentacionRepository.existsByProductoIdAndNombreAndEstadoNot(productoId, dto.nombre(), 2)) {
            throw new RecursoDuplicadoException("Ya existe una presentación con ese nombre para este producto");
        }
        Presentacion presentacion = Presentacion.builder()
                .nombre(dto.nombre())
                .precioCosto(dto.precioCosto())
                .precioVenta(dto.precioVenta())
                .producto(producto)
                .estado(1)
                .build();
        presentacion.setAuditoria(creadoPor, true);
        return presentacionRepository.save(presentacion);
    }
    @Transactional
    public Presentacion actualizarPresentacion(Long presentacionId, PresentacionActualizacionDTO dto, String modificadoPor) {
        Presentacion pres = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new NegocioException("Presentación no encontrada"));
        if (dto.nombre() != null && !dto.nombre().equals(pres.getNombre())) {
            if (presentacionRepository.existsByProductoIdAndNombreAndEstadoNot(pres.getProducto().getId(), dto.nombre(), 2))
                throw new RecursoDuplicadoException("Ya existe otra presentación con ese nombre para este producto");
            pres.setNombre(dto.nombre());
        }
        if (dto.precioCosto() != null) pres.setPrecioCosto(dto.precioCosto());
        if (dto.precioVenta() != null) pres.setPrecioVenta(dto.precioVenta());
        if (dto.estado() != null) pres.setEstado(dto.estado());
        pres.setAuditoria(modificadoPor, false);
        return presentacionRepository.save(pres);
    }
    @Transactional
    public void eliminarPresentacion(Long presentacionId, String modificadoPor) {
        Presentacion pres = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new NegocioException("Presentación no encontrada"));
        // Si es la presentación principal del producto, no se puede eliminar (opcional)
        Producto producto = pres.getProducto();
        if (producto.getPresentacionPrincipal() != null && producto.getPresentacionPrincipal().getId().equals(presentacionId)) {
            throw new NegocioException("No se puede eliminar la presentación principal del producto. Cambie primero la presentación principal.");
        }
        pres.setEstado(2); // eliminación lógica
        pres.setAuditoria(modificadoPor, false);
        presentacionRepository.save(pres);
    }
    public List<RespuestaPresentacionDTO> listarPresentacionesPorProducto(Long productoId) {
        List<Presentacion> list = presentacionRepository.findByProductoIdAndEstado(productoId, 1);
        return list.stream().map(RespuestaPresentacionDTO::new).collect(Collectors.toList());
    }
    // --- Métodos privados auxiliares ---
    private void validarUnicidadSkuCodigo(String sku, String codigoBarras, Long idIgnorar) {
        if (sku != null && !sku.isBlank()) {
            productoRepository.findBySkuAndEstadoNot(sku, 2).ifPresent(p -> {
                if (idIgnorar == null || !p.getId().equals(idIgnorar))
                    throw new RecursoDuplicadoException("El SKU ya está registrado");
            });
        }
        if (codigoBarras != null && !codigoBarras.isBlank()) {
            if (!codigoBarras.matches("\\d+")) throw new NegocioException("El código de barras solo puede contener números");
            productoRepository.findByCodigoBarrasAndEstadoNot(codigoBarras, 2).ifPresent(p -> {
                if (idIgnorar == null || !p.getId().equals(idIgnorar))
                    throw new RecursoDuplicadoException("El código de barras ya está registrado");
            });
        }
    }
    private RespuestaProductoDTO toDtoConPresentaciones(Producto p) {
        List<RespuestaPresentacionDTO> pres = presentacionRepository.findByProductoIdAndEstado(p.getId(), 1)
                .stream().map(RespuestaPresentacionDTO::new).toList();
        return new RespuestaProductoDTO(p, pres);
    }
}
