package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.request.*;
import com.example.DesarrolloWeb.model.dto.response.*;
import com.example.DesarrolloWeb.model.entity.*;
import com.example.DesarrolloWeb.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired private ProductoRepository productoRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private PresentacionRepository presentacionRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDirBase;

    // ---------- Manejo de fotos con ID ----------
    private String guardarFotoConId(Long id, MultipartFile fotoFile, String subcarpeta) throws IOException {
        String extension = "";
        String originalFilename = fotoFile.getOriginalFilename();
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String nombreArchivo = id + extension;
        Path rutaCompleta = Paths.get(uploadDirBase, subcarpeta, nombreArchivo);
        Files.createDirectories(rutaCompleta.getParent());
        Files.write(rutaCompleta, fotoFile.getBytes());
        return nombreArchivo;
    }

    private void eliminarFoto(String nombreFoto, String subcarpeta) {
        if (nombreFoto == null || nombreFoto.isEmpty()) return;
        try {
            Path rutaFoto = Paths.get(uploadDirBase, subcarpeta, nombreFoto);
            Files.deleteIfExists(rutaFoto);
        } catch (IOException e) {
            System.err.println("Error al eliminar foto: " + nombreFoto + " - " + e.getMessage());
        }
    }

    // ---------- Listado ----------
    public Page<RespuestaProductoDTO> listar(String busqueda, Pageable pageable) {
        Page<Producto> page;
        if (busqueda == null || busqueda.isBlank()) {
            page = productoRepository.findByEstadoNot(2, pageable);
        } else {
            page = productoRepository.buscar(busqueda, 2, pageable);
        }
        return page.map(this::toDtoConPresentaciones);
    }

    public RespuestaProductoDTO obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));
        return toDtoConPresentaciones(producto);
    }

    // ---------- Crear producto (con reactivación) ----------
    @Transactional
    public Producto crear(ProductoCreacionDTO dto, MultipartFile fotoFile, String creadoPor) throws IOException {
        // 1. Buscar un producto eliminado (estado=2) con el mismo registro sanitario
        Optional<Producto> productoEliminado = productoRepository.findByRegistroSanitarioAndEstado(dto.registroSanitario(), 2);

        if (productoEliminado.isPresent()) {
            // Reactivar el producto eliminado
            Producto producto = productoEliminado.get();
            producto.setNombre(dto.nombre());
            producto.setDescripcion(dto.descripcion());
            producto.setPrincipioActivo(dto.principioActivo());
            producto.setConcentracion(dto.concentracion());
            producto.setRegistroSanitario(dto.registroSanitario());
            producto.setLaboratorio(dto.laboratorio());
            producto.setFormaFarmaceutica(dto.formaFarmaceutica());
            producto.setEstado(1);
            producto.setFechaEliminacion(null);

            // Actualizar categoría si se proporciona
            if (dto.idCategoria() != null) {
                Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                        .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
                if (categoria.getEstado() != 1)
                    throw new NegocioException("No se puede asignar una categoría inactiva");
                producto.setCategoria(categoria);
            }

            // Manejo de foto (si se envía una nueva, reemplazar)
            if (fotoFile != null && !fotoFile.isEmpty()) {
                if (producto.getFoto() != null) {
                    eliminarFoto(producto.getFoto(), "productos");
                }
                producto.setFoto(guardarFotoConId(producto.getId(), fotoFile, "productos"));
            }

            producto.setAuditoria(creadoPor, false); // false porque es una reactivación (modificación)
            return productoRepository.save(producto);
        }

        // 2. Si no existe eliminado, validar que no haya un producto activo con el mismo registro sanitario
        if (productoRepository.findByRegistroSanitarioAndEstado(dto.registroSanitario(), 1).isPresent()) {
            throw new RecursoDuplicadoException("Ya existe un producto activo con ese registro sanitario");
        }

        // 3. Creación normal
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
                .principioActivo(dto.principioActivo())
                .concentracion(dto.concentracion())
                .registroSanitario(dto.registroSanitario())
                .laboratorio(dto.laboratorio())
                .formaFarmaceutica(dto.formaFarmaceutica())
                .categoria(categoria)
                .estado(dto.estado() != null ? dto.estado() : 1)
                .build();

        producto.setAuditoria(creadoPor, true);
        producto = productoRepository.save(producto);

        if (fotoFile != null && !fotoFile.isEmpty()) {
            producto.setFoto(guardarFotoConId(producto.getId(), fotoFile, "productos"));
            producto = productoRepository.save(producto);
        }

        return producto;
    }

    // ---------- Actualizar producto ----------
    @Transactional
    public Producto actualizar(Long id, ProductoActualizacionDTO dto,
                               MultipartFile fotoFile, String modificadoPor) throws IOException {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));

        if (dto.nombre() != null) producto.setNombre(dto.nombre());
        if (dto.descripcion() != null) producto.setDescripcion(dto.descripcion());
        if (dto.principioActivo() != null) producto.setPrincipioActivo(dto.principioActivo());
        if (dto.concentracion() != null) producto.setConcentracion(dto.concentracion());

        if (dto.registroSanitario() != null && !dto.registroSanitario().equals(producto.getRegistroSanitario())) {
            if (productoRepository.existsByRegistroSanitarioAndIdNot(dto.registroSanitario(), id)) {
                throw new RecursoDuplicadoException("El registro sanitario ya está en uso por otro producto");
            }
            producto.setRegistroSanitario(dto.registroSanitario());
        }

        if (dto.laboratorio() != null) producto.setLaboratorio(dto.laboratorio());
        if (dto.formaFarmaceutica() != null) producto.setFormaFarmaceutica(dto.formaFarmaceutica());

        if (dto.idCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(dto.idCategoria())
                    .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
            if (categoria.getEstado() != 1)
                throw new NegocioException("No se puede asignar una categoría inactiva");
            producto.setCategoria(categoria);
        }

        if (dto.estado() != null) {
            producto.setEstado(dto.estado());
            if (dto.estado() == 2) producto.setFechaEliminacion(LocalDateTime.now());
            else producto.setFechaEliminacion(null);
        }

        if (fotoFile != null && !fotoFile.isEmpty()) {
            if (producto.getFoto() != null) {
                eliminarFoto(producto.getFoto(), "productos");
            }
            producto.setFoto(guardarFotoConId(producto.getId(), fotoFile, "productos"));
        }

        producto.setAuditoria(modificadoPor, false);
        return productoRepository.save(producto);
    }

    // ---------- Eliminación lógica de producto ----------
    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));

        if (producto.getFoto() != null) {
            eliminarFoto(producto.getFoto(), "productos");
            producto.setFoto(null);
        }

        producto.setEstado(2);
        producto.setFechaEliminacion(LocalDateTime.now());
        producto.setAuditoria(modificadoPor, false);

        List<Presentacion> presentacionesActivas = presentacionRepository.findByProductoIdAndEstado(id, 1);
        for (Presentacion pres : presentacionesActivas) {
            pres.setEstado(2);
            pres.setAuditoria(modificadoPor, false);
        }
        presentacionRepository.saveAll(presentacionesActivas);
        productoRepository.save(producto);
    }

    // ---------- Gestión de presentaciones ----------
    @Transactional
    public Presentacion agregarPresentacion(Long productoId, PresentacionCreacionDTO dto,
                                            MultipartFile fotoFile, String creadoPor) throws IOException {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new NegocioException("Producto no encontrado"));

        // 1. Intentar reactivar una presentación eliminada que coincida en SKU, código de barras o nombre
        Presentacion presentacionExistente = null;

        if (dto.sku() != null && !dto.sku().isBlank()) {
            presentacionExistente = presentacionRepository.findBySkuAndEstado(dto.sku(), 2).orElse(null);
        }
        if (presentacionExistente == null && dto.codigoBarras() != null && !dto.codigoBarras().isBlank()) {
            presentacionExistente = presentacionRepository.findByCodigoBarrasAndEstado(dto.codigoBarras(), 2).orElse(null);
        }
        if (presentacionExistente == null && dto.nombre() != null) {
            presentacionExistente = presentacionRepository.findByProductoIdAndNombreAndEstado(productoId, dto.nombre(), 2).orElse(null);
        }

        if (presentacionExistente != null) {
            // Verificar límite de presentaciones activas (excluyendo la que vamos a reactivar)
            long activasActuales = presentacionRepository.countByProductoIdAndEstadoNot(productoId, 2);
            if (activasActuales >= 6) {
                throw new NegocioException("Cada producto puede tener como máximo 6 presentaciones activas. No se puede reactivar.");
            }

            // Reactivar y actualizar datos
            presentacionExistente.setNombre(dto.nombre());
            presentacionExistente.setSku(dto.sku());
            presentacionExistente.setCodigoBarras(dto.codigoBarras());
            presentacionExistente.setCantidad(dto.cantidad());
            presentacionExistente.setUnidadMedida(dto.unidadMedida());
            presentacionExistente.setPrecioCosto(dto.precioCosto());
            presentacionExistente.setPrecioVenta(dto.precioVenta());
            presentacionExistente.setPorcentajeOferta(dto.porcentajeOferta() != null ? dto.porcentajeOferta() : 0);
            presentacionExistente.setStock(dto.stock() != null ? dto.stock() : 0);
            presentacionExistente.setStockMinimo(dto.stockMinimo() != null ? dto.stockMinimo() : 0);
            presentacionExistente.setPeso(dto.peso());
            presentacionExistente.setGarantiaMeses(dto.garantiaMeses() != null ? dto.garantiaMeses() : 0);
            presentacionExistente.setEstado(1);

            if (fotoFile != null && !fotoFile.isEmpty()) {
                if (presentacionExistente.getFoto() != null) {
                    eliminarFoto(presentacionExistente.getFoto(), "presentaciones");
                }
                presentacionExistente.setFoto(guardarFotoConId(presentacionExistente.getId(), fotoFile, "presentaciones"));
            }

            boolean esPrincipal = dto.esPrincipal() != null && dto.esPrincipal();
            if (esPrincipal && !presentacionExistente.getEsPrincipal()) {
                desmarcarOtrasPrincipales(producto, presentacionExistente);
            }
            presentacionExistente.setEsPrincipal(esPrincipal);

            presentacionExistente.setAuditoria(creadoPor, false);
            return presentacionRepository.save(presentacionExistente);
        }

        // 2. No existe eliminada → crear una nueva, pero antes validar límite y unicidad
        long activasActuales = presentacionRepository.countByProductoIdAndEstadoNot(productoId, 2);
        if (activasActuales >= 6) {
            throw new NegocioException("Cada producto puede tener como máximo 6 presentaciones activas");
        }

        if (presentacionRepository.findBySkuAndEstado(dto.sku(), 1).isPresent()) {
            throw new RecursoDuplicadoException("Ya existe una presentación activa con ese SKU");
        }
        if (dto.codigoBarras() != null && !dto.codigoBarras().isBlank() &&
                presentacionRepository.findByCodigoBarrasAndEstado(dto.codigoBarras(), 1).isPresent()) {
            throw new RecursoDuplicadoException("Ya existe una presentación activa con ese código de barras");
        }
        if (presentacionRepository.existsByProductoIdAndNombreAndEstadoNot(productoId, dto.nombre(), 2)) {
            throw new RecursoDuplicadoException("Ya existe una presentación activa con ese nombre para este producto");
        }

        // Creación normal
        Presentacion presentacion = Presentacion.builder()
                .nombre(dto.nombre())
                .sku(dto.sku())
                .codigoBarras(dto.codigoBarras())
                .cantidad(dto.cantidad())
                .unidadMedida(dto.unidadMedida())
                .precioCosto(dto.precioCosto())
                .precioVenta(dto.precioVenta())
                .porcentajeOferta(dto.porcentajeOferta() != null ? dto.porcentajeOferta() : 0)
                .stock(dto.stock() != null ? dto.stock() : 0)
                .stockMinimo(dto.stockMinimo() != null ? dto.stockMinimo() : 0)
                .peso(dto.peso())
                .garantiaMeses(dto.garantiaMeses() != null ? dto.garantiaMeses() : 0)
                .esPrincipal(dto.esPrincipal() != null ? dto.esPrincipal() : false)
                .producto(producto)
                .estado(1)
                .build();

        presentacion.setAuditoria(creadoPor, true);
        presentacion = presentacionRepository.save(presentacion);

        if (fotoFile != null && !fotoFile.isEmpty()) {
            presentacion.setFoto(guardarFotoConId(presentacion.getId(), fotoFile, "presentaciones"));
            presentacion = presentacionRepository.save(presentacion);
        }

        if (presentacion.getEsPrincipal()) {
            desmarcarOtrasPrincipales(producto, null);
        }

        return presentacion;
    }

    @Transactional
    public Presentacion actualizarPresentacion(Long presentacionId, PresentacionActualizacionDTO dto,
                                               MultipartFile fotoFile, String modificadoPor) throws IOException {
        Presentacion pres = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new NegocioException("Presentación no encontrada"));

        if (dto.nombre() != null && !dto.nombre().equals(pres.getNombre())) {
            if (presentacionRepository.existsByProductoIdAndNombreAndEstadoNot(
                    pres.getProducto().getId(), dto.nombre(), 2))
                throw new RecursoDuplicadoException("Ya existe otra presentación con ese nombre para este producto");
            pres.setNombre(dto.nombre());
        }
        if (dto.sku() != null) {
            validarUnicidadPresentacion(dto.sku(), null, presentacionId);
            pres.setSku(dto.sku());
        }
        if (dto.codigoBarras() != null) {
            validarUnicidadPresentacion(null, dto.codigoBarras(), presentacionId);
            pres.setCodigoBarras(dto.codigoBarras());
        }
        if (dto.cantidad() != null) pres.setCantidad(dto.cantidad());
        if (dto.unidadMedida() != null) pres.setUnidadMedida(dto.unidadMedida());
        if (dto.precioCosto() != null) pres.setPrecioCosto(dto.precioCosto());
        if (dto.precioVenta() != null) pres.setPrecioVenta(dto.precioVenta());
        if (dto.porcentajeOferta() != null) pres.setPorcentajeOferta(dto.porcentajeOferta());
        if (dto.stock() != null) pres.setStock(dto.stock());
        if (dto.stockMinimo() != null) pres.setStockMinimo(dto.stockMinimo());
        if (dto.peso() != null) pres.setPeso(dto.peso());
        if (dto.garantiaMeses() != null) pres.setGarantiaMeses(dto.garantiaMeses());

        if (dto.esPrincipal() != null) {
            if (dto.esPrincipal() && !pres.getEsPrincipal()) {
                desmarcarOtrasPrincipales(pres.getProducto(), pres);
            }
            pres.setEsPrincipal(dto.esPrincipal());
        }

        if (dto.estado() != null) {
            if (dto.estado() != 1 && pres.getEsPrincipal()) {
                throw new NegocioException("No se puede desactivar la presentación principal. Marque otra como principal primero.");
            }
            pres.setEstado(dto.estado());
        }

        if (fotoFile != null && !fotoFile.isEmpty()) {
            if (pres.getFoto() != null) {
                eliminarFoto(pres.getFoto(), "presentaciones");
            }
            pres.setFoto(guardarFotoConId(pres.getId(), fotoFile, "presentaciones"));
        }

        pres.setAuditoria(modificadoPor, false);
        return presentacionRepository.save(pres);
    }

    @Transactional
    public void eliminarPresentacion(Long presentacionId, String modificadoPor) {
        Presentacion pres = presentacionRepository.findById(presentacionId)
                .orElseThrow(() -> new NegocioException("Presentación no encontrada"));

        if (pres.getEsPrincipal()) {
            throw new NegocioException("No se puede eliminar la presentación principal. Marque otra como principal primero.");
        }

        pres.setEstado(2);
        pres.setAuditoria(modificadoPor, false);
        presentacionRepository.save(pres);
    }

    // Métodos existentes
    public List<RespuestaPresentacionDTO> listarPresentacionesPorProducto(Long productoId) {
        return presentacionRepository.findByProductoIdAndEstadoNot(productoId, 2)
                .stream().map(RespuestaPresentacionDTO::new).toList();
    }

    public List<RespuestaPresentacionDTO> listarPresentacionesDisponibles() {
        return presentacionRepository.findAllByEstadoNot(2)
                .stream().map(RespuestaPresentacionDTO::new).toList();
    }

    // ---------- Métodos auxiliares ----------
    private RespuestaProductoDTO toDtoConPresentaciones(Producto p) {
        List<RespuestaPresentacionDTO> pres = presentacionRepository
                .findByProductoIdAndEstado(p.getId(), 1)
                .stream().map(RespuestaPresentacionDTO::new).toList();
        return new RespuestaProductoDTO(p, pres);
    }

    // Versión corregida: solo considera presentaciones activas (estado=1) para evitar duplicados
    private void validarUnicidadPresentacion(String sku, String codigoBarras, Long ignorarId) {
        if (sku != null && !sku.isBlank()) {
            presentacionRepository.findBySkuAndEstado(sku, 1).ifPresent(p -> {
                if (ignorarId == null || !p.getId().equals(ignorarId))
                    throw new RecursoDuplicadoException("El SKU ya está registrado en otra presentación activa");
            });
        }
        if (codigoBarras != null && !codigoBarras.isBlank()) {
            if (!codigoBarras.matches("\\d+"))
                throw new NegocioException("El código de barras solo puede contener números");
            presentacionRepository.findByCodigoBarrasAndEstado(codigoBarras, 1).ifPresent(p -> {
                if (ignorarId == null || !p.getId().equals(ignorarId))
                    throw new RecursoDuplicadoException("El código de barras ya está registrado en otra presentación activa");
            });
        }
    }

    private void desmarcarOtrasPrincipales(Producto producto, Presentacion excepto) {
        List<Presentacion> todas = presentacionRepository.findByProductoIdAndEstado(producto.getId(), 1);
        for (Presentacion p : todas) {
            if (!p.equals(excepto) && Boolean.TRUE.equals(p.getEsPrincipal())) {
                p.setEsPrincipal(false);
                presentacionRepository.save(p);
            }
        }
    }
}