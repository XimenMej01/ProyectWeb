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
import java.util.Optional;

@Service
public class PerfilService {

    @Autowired private PerfilRepository perfilRepository;
    @Autowired private PerfilOpcionRepository perfilOpcionRepository;
    @Autowired private OpcionRepository opcionRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    // Opciones críticas que no pueden ser removidas del perfil del usuario actual
    private static final List<String> OPCIONES_CRITICAS = List.of(
            "/api/perfiles",
            "/api/usuarios"
    );

    public RespuestaPerfilDTO obtenerPorId(Long id) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        return new RespuestaPerfilDTO(perfil);
    }

    public Page<RespuestaPerfilDTO> listarTodos(String busqueda, Pageable pageable) {
        Page<Perfil> page;
        if (busqueda == null || busqueda.isBlank()) {
            page = perfilRepository.findByNombreContainingAndEstadoNot("", 2, pageable);
        } else {
            page = perfilRepository.findByNombreContainingAndEstadoNot(busqueda, 2, pageable);
        }
        return page.map(RespuestaPerfilDTO::new);
    }

    @Transactional
    public Perfil crearPerfil(PerfilCreacionDTO dto, String creadoPor) {
        // Normalizar nombre: sin espacios al inicio/fin, case-insensitive
        String nombreNormalizado = dto.nombre().trim();

        // 1. Verificar si existe un perfil ACTIVO con ese nombre (insensible a mayúsculas)
        Optional<Perfil> perfilActivo = perfilRepository.findByNombreIgnoreCase(nombreNormalizado);
        if (perfilActivo.isPresent() && perfilActivo.get().getEstado() == 1) {
            throw new RecursoDuplicadoException("Ya existe un perfil activo con ese nombre");
        }

        // 2. Verificar si existe un perfil INACTIVO
        Optional<Perfil> perfilInactivo = perfilRepository.findByNombreIgnoreCase(nombreNormalizado);
        if (perfilInactivo.isPresent() && perfilInactivo.get().getEstado() == 0) {
            throw new PerfilInactivoException(
                    "Ya existe un perfil inactivo con ese nombre. ¿Desea reactivarlo?",
                    perfilInactivo.get().getId(),
                    perfilInactivo.get().getNombre()
            );
        }

        // 3. Verificar si existe un perfil ELIMINADO (lógico) -> reactivar y actualizar
        Optional<Perfil> perfilEliminado = perfilRepository.findByNombreIgnoreCase(nombreNormalizado);
        if (perfilEliminado.isPresent() && perfilEliminado.get().getEstado() == 2) {
            Perfil existente = perfilEliminado.get();
            // Actualizar datos con los nuevos valores ingresados
            existente.setNombre(dto.nombre().trim());       // mantener el nombre ingresado (ya normalizado)
            existente.setDescripcion(dto.descripcion());
            existente.setEstado(1);                         // reactivar
            existente.setFechaEliminacion(null);
            existente.setUsuarioModificacion(creadoPor);
            // (opcional) también se podría querer registrar que fue reactivado
            return perfilRepository.save(existente);
        }

        // 4. Si no existe en ningún estado, crear uno nuevo
        Perfil perfil = new Perfil();
        perfil.setNombre(dto.nombre().trim());
        perfil.setDescripcion(dto.descripcion());
        perfil.setEstado(1);
        perfil.setUsuarioCreacion(creadoPor);
        perfil.setUsuarioModificacion(creadoPor);
        return perfilRepository.save(perfil);
    }

    @Transactional
    public Perfil actualizarPerfil(Long id, PerfilActualizacionDTO dto, String modificadoPor, Long idPerfilUsuarioActual) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));

        // si es el perfil del usuario actual, no se puede desactivar (estado 0) ni eliminar lógicamente (estado 2)
        if (id.equals(idPerfilUsuarioActual) && dto.estado() != null && (dto.estado() == 0 || dto.estado() == 2)) {
            throw new NegocioException("No puede desactivar o eliminar su propio perfil mientras está en uso.");
        }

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
    public void eliminarPerfil(Long id, String modificadoPor, Long idUsuarioActual, Long idPerfilUsuarioActual) {
        Perfil perfil = perfilRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));

        // No se puede eliminar el perfil del usuario autenticado
        if (id.equals(idPerfilUsuarioActual)) {
            throw new NegocioException("No puede eliminar su propio perfil mientras está en uso.");
        }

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
    public void asignarOpciones(Long perfilId, AsignarOpcionesDTO dto, String modificadoPor, Long idPerfilUsuarioActual) {
        Perfil perfil = perfilRepository.findById(perfilId)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));

        // Si es el perfil del usuario actual, verificar que no se quiten opciones críticas
        if (perfilId.equals(idPerfilUsuarioActual)) {
            // Obtener IDs de opciones actualmente asignadas
            List<Long> opcionesActuales = perfilOpcionRepository.findByPerfilId(perfilId)
                    .stream().map(po -> po.getOpcion().getId()).toList();
            // Opciones que se pretenden quitar (están en actuales pero no en la nueva lista)
            List<Long> opcionesQuitadas = opcionesActuales.stream()
                    .filter(idOpcion -> !dto.idsOpcion().contains(idOpcion))
                    .toList();

            for (Long idOpcion : opcionesQuitadas) {
                Opcion opcion = opcionRepository.findById(idOpcion)
                        .orElseThrow(() -> new NegocioException("Opción no encontrada: " + idOpcion));
                if (OPCIONES_CRITICAS.contains(opcion.getRutaApi())) {
                    throw new NegocioException("No puede quitarle a su propio perfil el acceso a: " + opcion.getNombre());
                }
            }
        }

        // Eliminar todas las asignaciones anteriores y guardar las nuevas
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