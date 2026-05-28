package com.example.DesarrolloWeb.service;
import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.request.CategoriaCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.CategoriaActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaCategoriaDTO;
import com.example.DesarrolloWeb.model.entity.Categoria;
import com.example.DesarrolloWeb.repository.CategoriaRepository;
import com.example.DesarrolloWeb.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoriaService {

    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private ProductoRepository productoRepository;

    public Page<RespuestaCategoriaDTO> listar(String busqueda, Pageable pageable) {
        Page<Categoria> page;
        if (busqueda == null || busqueda.isBlank())
            page = categoriaRepository.findByNombreContainingAndEstadoNot("", 2, pageable);
        else
            page = categoriaRepository.findByNombreContainingAndEstadoNot(busqueda, 2, pageable);
        return page.map(RespuestaCategoriaDTO::new);
    }

    public List<RespuestaCategoriaDTO> listarActivas() {
        List<Categoria> activas = categoriaRepository.findByEstado(1);
        return activas.stream().map(RespuestaCategoriaDTO::new).collect(Collectors.toList());
    }

    public RespuestaCategoriaDTO obtenerPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
        return new RespuestaCategoriaDTO(categoria);
    }

    @Transactional
    public Categoria crear(CategoriaCreacionDTO dto, String creadoPor) {
        if (categoriaRepository.existsByNombreAndEstadoNot(dto.nombre(), 2)) {
            throw new RecursoDuplicadoException("Ya existe una categoría con ese nombre");
        }
        Categoria categoria = Categoria.builder()
                .nombre(dto.nombre())
                .descripcion(dto.descripcion())
                .estado(1)
                .build();
        categoria.setAuditoria(creadoPor, true);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, CategoriaActualizacionDTO dto, String modificadoPor) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
        if (dto.nombre() != null && !dto.nombre().equals(categoria.getNombre())) {
            if (categoriaRepository.existsByNombreAndEstadoNot(dto.nombre(), 2)) {
                throw new RecursoDuplicadoException("Ya existe otra categoría con ese nombre");
            }
            categoria.setNombre(dto.nombre());
        }
        if (dto.descripcion() != null) categoria.setDescripcion(dto.descripcion());
        if (dto.estado() != null) {
            categoria.setEstado(dto.estado());
            if (dto.estado() == 2) categoria.setFechaEliminacion(LocalDateTime.now());
            else categoria.setFechaEliminacion(null);
        }
        categoria.setAuditoria(modificadoPor, false);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Categoría no encontrada"));
        boolean tieneProductos = productoRepository.existsByCategoriaIdAndEstadoNot(id, 2);
        if (tieneProductos) {
            throw new NegocioException("No se puede eliminar la categoría porque tiene productos asociados activos");
        }
        categoria.setEstado(2);
        categoria.setFechaEliminacion(LocalDateTime.now());
        categoria.setAuditoria(modificadoPor, false);
        categoriaRepository.save(categoria);
    }
}