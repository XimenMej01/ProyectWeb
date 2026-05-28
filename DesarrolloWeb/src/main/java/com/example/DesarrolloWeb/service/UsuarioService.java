package com.example.DesarrolloWeb.service;


import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.request.UsuarioCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.UsuarioActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaUsuarioDTO;
import com.example.DesarrolloWeb.model.entity.Perfil;
import com.example.DesarrolloWeb.model.entity.Usuario;
import com.example.DesarrolloWeb.repository.PerfilRepository;
import com.example.DesarrolloWeb.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
@Service
public class UsuarioService {
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PerfilRepository perfilRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    public Usuario autenticar(String nombreUsuario, String contrasenaRaw) {
        Usuario usuario = usuarioRepository.findByNombreUsuarioAndEstadoNot(nombreUsuario, 2)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no existe"));
        if (usuario.getFechaBloqueo() != null && usuario.getFechaBloqueo().isAfter(LocalDateTime.now().minusMinutes(5))) {
            throw new UsuarioBloqueadoException("Cuenta bloqueada. Intente más tarde.");
        }
        if (!passwordEncoder.matches(contrasenaRaw, usuario.getHashContrasena())) {
            int intentos = (usuario.getIntentosFallidos() == null ? 0 : usuario.getIntentosFallidos()) + 1;
            usuario.setIntentosFallidos(intentos);
            if (intentos >= 5) {
                usuario.setFechaBloqueo(LocalDateTime.now());
            }
            usuarioRepository.save(usuario);
            throw new CredencialesInvalidasException("Contraseña incorrecta");
        }
        usuario.setIntentosFallidos(0);
        usuario.setFechaBloqueo(null);
        if (usuario.getEstado() != 1) {
            throw new UsuarioInactivoException("Usuario inactivo o eliminado");
        }
        if (usuario.getPerfil().getEstado() != 1) {
            throw new UsuarioInactivoException("El perfil asociado está inactivo");
        }
        return usuarioRepository.save(usuario);
    }
    @Transactional
    public Usuario crearUsuario(UsuarioCreacionDTO dto, String creadoPor) {
        if (usuarioRepository.existsByNombreUsuario(dto.nombreUsuario())) {
            throw new RecursoDuplicadoException("El nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByCorreoElectronico(dto.correoElectronico())) {
            throw new RecursoDuplicadoException("El correo ya está registrado");
        }
        Perfil perfil = perfilRepository.findById(dto.idPerfil())
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        if (perfil.getEstado() != 1) {
            throw new NegocioException("No se puede asignar un perfil inactivo");
        }
        Usuario usuario = Usuario.builder()
                .nombreUsuario(dto.nombreUsuario())
                .correoElectronico(dto.correoElectronico())
                .hashContrasena(passwordEncoder.encode(dto.contrasena()))
                .perfil(perfil)
                .estado(1)
                .intentosFallidos(0)
                .build();
        usuario.setAuditoria(creadoPor, true);
        return usuarioRepository.save(usuario);
    }
    @Transactional
    public Usuario actualizarUsuario(Long id, UsuarioActualizacionDTO dto, String modificadoPor) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
        if (dto.nombreUsuario() != null && !dto.nombreUsuario().equals(usuario.getNombreUsuario())) {
            if (usuarioRepository.existsByNombreUsuario(dto.nombreUsuario())) {
                throw new RecursoDuplicadoException("El nombre de usuario ya existe");
            }
            usuario.setNombreUsuario(dto.nombreUsuario());
        }
        if (dto.correoElectronico() != null && !dto.correoElectronico().equals(usuario.getCorreoElectronico())) {
            if (usuarioRepository.existsByCorreoElectronico(dto.correoElectronico())) {
                throw new RecursoDuplicadoException("El correo ya está registrado");
            }
            usuario.setCorreoElectronico(dto.correoElectronico());
        }
        if (dto.contrasena() != null && !dto.contrasena().isBlank()) {
            usuario.setHashContrasena(passwordEncoder.encode(dto.contrasena()));
        }
        if (dto.idPerfil() != null) {
            Perfil perfil = perfilRepository.findById(dto.idPerfil())
                    .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
            if (perfil.getEstado() != 1) {
                throw new NegocioException("No se puede asignar un perfil inactivo");
            }
            usuario.setPerfil(perfil);
        }
        if (dto.estado() != null) {
            usuario.setEstado(dto.estado());
            if (dto.estado() == 2) {
                usuario.setFechaEliminacion(LocalDateTime.now());
            } else {
                usuario.setFechaEliminacion(null);
            }
        }
        usuario.setAuditoria(modificadoPor, false);
        return usuarioRepository.save(usuario);
    }
    @Transactional
    public void eliminarUsuario(Long id, String modificadoPor, Long idUsuarioActual) {
        if (id.equals(idUsuarioActual)) {
            throw new NegocioException("No puede eliminar su propio usuario");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
        usuario.setEstado(2);
        usuario.setFechaEliminacion(LocalDateTime.now());
        usuario.setAuditoria(modificadoPor, false);
        usuarioRepository.save(usuario);
    }
    @Transactional
    public void restaurarUsuario(Long id, String modificadoPor) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
        if (usuario.getEstado() != 2) {
            throw new NegocioException("Solo se pueden restaurar usuarios eliminados");
        }
        usuario.setEstado(1);
        usuario.setFechaEliminacion(null);
        usuario.setAuditoria(modificadoPor, false);
        usuarioRepository.save(usuario);
    }
    public RespuestaUsuarioDTO obtenerUsuarioPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
        return toDto(usuario);
    }
    public Page<RespuestaUsuarioDTO> listarTodos(String busqueda, Pageable pageable) {
        Page<Usuario> page;
        if (busqueda == null || busqueda.isBlank()) {
            page = usuarioRepository.findByNombreUsuarioContainingOrCorreoElectronicoContainingAndEstadoNot("", "", 2, pageable);
        } else {
            page = usuarioRepository.findByNombreUsuarioContainingOrCorreoElectronicoContainingAndEstadoNot(busqueda, busqueda, 2, pageable);
        }
        return page.map(this::toDto);
    }
    private RespuestaUsuarioDTO toDto(Usuario u) {
        return new RespuestaUsuarioDTO(
                u.getId(), u.getNombreUsuario(), u.getCorreoElectronico(),
                u.getPerfil().getNombre(), u.getEstado(),
                u.getFechaCreacion(), u.getFechaModificacion()
        );
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
    }
}
