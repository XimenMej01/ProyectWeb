package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.request.AsignarOpcionesDTO;
import com.example.DesarrolloWeb.model.dto.request.PerfilCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.PerfilActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaPerfilDTO;
import com.example.DesarrolloWeb.model.entity.Opcion;
import com.example.DesarrolloWeb.model.entity.Perfil;
import com.example.DesarrolloWeb.model.entity.PerfilOpcion;
import com.example.DesarrolloWeb.repository.OpcionRepository;
import com.example.DesarrolloWeb.repository.PerfilOpcionRepository;
import com.example.DesarrolloWeb.repository.PerfilRepository;
import com.example.DesarrolloWeb.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class PerfilService {
    @Autowired private PerfilRepository perfilRepository;
    @Autowired private PerfilOpcionRepository perfilOpcionRepository;
    @Autowired private OpcionRepository opcionRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    public RespuestaPerfilDTO obtenerPorId(Long id) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        return new RespuestaPerfilDTO(perfil);
    }
    public Page<RespuestaPerfilDTO> listarTodos(String busqueda, Pageable pageable) {
        Page<Perfil> page;
        if (busqueda == null || busqueda.isBlank()) {
            // Corregido: excluir eliminados (estado != 2)
            page = perfilRepository.findByNombreContainingAndEstadoNot("", 2, pageable);
        } else {
            page = perfilRepository.findByNombreContainingAndEstadoNot(busqueda, 2, pageable);
        }
        return page.map(RespuestaPerfilDTO::new);
    }
    @Transactional
    public Perfil crearPerfil(PerfilCreacionDTO dto, String creadoPor) {
        if (perfilRepository.existsByNombre(dto.nombre())) {
            throw new RecursoDuplicadoException("Ya existe un perfil con ese nombre");
        }
        Perfil perfil = new Perfil();
        perfil.setNombre(dto.nombre());
        perfil.setDescripcion(dto.descripcion());
        perfil.setEstado(1);
        perfil.setUsuarioCreacion(creadoPor);
        perfil.setUsuarioModificacion(creadoPor);
        return perfilRepository.save(perfil);
    }
    @Transactional
    public Perfil actualizarPerfil(Long id, PerfilActualizacionDTO dto, String modificadoPor) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        if (dto.nombre() != null && !dto.nombre().equals(perfil.getNombre())) {
            if (perfilRepository.existsByNombre(dto.nombre())) {
                throw new RecursoDuplicadoException("Ya existe otro perfil con ese nombre");
            }
            perfil.setNombre(dto.nombre());
        }
        if (dto.descripcion() != null) {
            perfil.setDescripcion(dto.descripcion());
        }
        if (dto.estado() != null) {
            perfil.setEstado(dto.estado());
            if (dto.estado() == 2) {
                perfil.setFechaEliminacion(LocalDateTime.now());
            } else {
                perfil.setFechaEliminacion(null);
            }
        }
        perfil.setUsuarioModificacion(modificadoPor);
        return perfilRepository.save(perfil);
    }
    @Transactional
    public void eliminarPerfil(Long id, String modificadoPor, Long idUsuarioActual) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        if (perfil.getNombre().equalsIgnoreCase("Administrador") || (id == 1L)) {
            throw new NegocioException("No se puede eliminar el perfil de Administrador");
        }
        long cantidadUsuarios = usuarioRepository.countByPerfilIdAndEstadoNot(id, 2);
        if (cantidadUsuarios > 0) {
            throw new NegocioException("No se puede eliminar el perfil porque tiene usuarios asociados");
        }
        perfil.setEstado(2);
        perfil.setFechaEliminacion(LocalDateTime.now());
        perfil.setUsuarioModificacion(modificadoPor);
        perfilRepository.save(perfil);
    }
    @Transactional
    public void asignarOpciones(Long perfilId, AsignarOpcionesDTO dto, String modificadoPor) {
        Perfil perfil = perfilRepository.findById(perfilId)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        perfilOpcionRepository.eliminarPorPerfilId(perfilId);
        for (Long idOpcion : dto.idsOpcion()) {
            Opcion opcion = opcionRepository.findById(idOpcion)
                    .orElseThrow(() -> new NegocioException("Opción no encontrada: " + idOpcion));
            PerfilOpcion po = PerfilOpcion.builder()
                    .perfil(perfil)
                    .opcion(opcion)
                    .estado(1)
                    .build();
            perfilOpcionRepository.save(po);
        }
        perfil.setUsuarioModificacion(modificadoPor);
        perfilRepository.save(perfil);
    }
    public List<Long> obtenerOpcionesAsignadas(Long perfilId) {
        return perfilOpcionRepository.findByPerfilId(perfilId).stream()
                .map(po -> po.getOpcion().getId())
                .toList();
    }
}