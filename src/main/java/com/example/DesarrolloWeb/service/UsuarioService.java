package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.*;
import com.example.DesarrolloWeb.model.dto.response.RespuestaUsuarioDTO;
import com.example.DesarrolloWeb.model.entity.Perfil;
import com.example.DesarrolloWeb.model.entity.Usuario;
import com.example.DesarrolloWeb.repository.PerfilRepository;
import com.example.DesarrolloWeb.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PerfilRepository perfilRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Value("${file.upload-dir}")
    private String uploadDir;   // uploads/usuarios/

    //  guarda la foto usando el ID del usuario como nombre
    private String guardarFotoUsuario(Long usuarioId, MultipartFile fotoFile) throws IOException {
        String originalFilename = fotoFile.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String nombreFoto = usuarioId + extension;
        Path ruta = Paths.get(uploadDir, nombreFoto);
        Files.createDirectories(ruta.getParent());
        Files.write(ruta, fotoFile.getBytes());
        return nombreFoto;
    }

    //  ahora la foto está en uploads/usuarios/
    private void eliminarFoto(String nombreFoto) {
        if (nombreFoto == null || nombreFoto.isEmpty()) return;
        try {
            Path rutaFoto = Paths.get(uploadDir, nombreFoto);
            Files.deleteIfExists(rutaFoto);
        } catch (IOException e) {
            System.err.println("Error al eliminar la foto: " + nombreFoto + " - " + e.getMessage());
        }
    }

    // autenticar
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
    public Usuario crearUsuario(String nombreUsuario, String correoElectronico, String contrasena,
                                Long idPerfil, MultipartFile fotoFile, String creadoPor) throws IOException {
        // 1. Verificar que no exista un usuario activo/inactivo (no eliminado) con esos datos
        if (usuarioRepository.existsByNombreUsuario(nombreUsuario)) {
            throw new RecursoDuplicadoException("El nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByCorreoElectronico(correoElectronico)) {
            throw new RecursoDuplicadoException("El correo ya está registrado");
        }

        Perfil perfil = perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
        if (perfil.getEstado() != 1) {
            throw new NegocioException("No se puede asignar un perfil inactivo");
        }

        // 2. Buscar si existe un usuario ELIMINADO (estado = 2) con el mismo nombre de usuario
        Optional<Usuario> eliminadoPorNombre = usuarioRepository.findByNombreUsuarioAndEstado(nombreUsuario, 2);
        if (eliminadoPorNombre.isPresent()) {
            Usuario usuario = eliminadoPorNombre.get();
            // Reactivar el usuario eliminado
            usuario.setCorreoElectronico(correoElectronico);
            usuario.setHashContrasena(passwordEncoder.encode(contrasena));
            usuario.setPerfil(perfil);
            usuario.setEstado(1);                         // Activo
            usuario.setFechaEliminacion(null);
            usuario.setIntentosFallidos(0);
            usuario.setFechaBloqueo(null);
            // Manejar foto
            if (fotoFile != null && !fotoFile.isEmpty()) {
                String nombreFoto = guardarFotoUsuario(usuario.getId(), fotoFile);
                usuario.setFoto(nombreFoto);
            }
            usuario.setAuditoria(creadoPor, false);       // actualización
            return usuarioRepository.save(usuario);
        }

        // 3. Buscar por correo electrónico eliminado
        Optional<Usuario> eliminadoPorCorreo = usuarioRepository.findByCorreoElectronicoAndEstado(correoElectronico, 2);
        if (eliminadoPorCorreo.isPresent()) {
            Usuario usuario = eliminadoPorCorreo.get();
            // Reactivar y actualizar también el nombre de usuario (que podría ser diferente)
            usuario.setNombreUsuario(nombreUsuario);
            usuario.setHashContrasena(passwordEncoder.encode(contrasena));
            usuario.setPerfil(perfil);
            usuario.setEstado(1);
            usuario.setFechaEliminacion(null);
            usuario.setIntentosFallidos(0);
            usuario.setFechaBloqueo(null);
            if (fotoFile != null && !fotoFile.isEmpty()) {
                String nombreFoto = guardarFotoUsuario(usuario.getId(), fotoFile);
                usuario.setFoto(nombreFoto);
            }
            usuario.setAuditoria(creadoPor, false);
            return usuarioRepository.save(usuario);
        }

        // 4. Si no hay ningún eliminado coincidente, crear nuevo usuario
        Usuario usuario = Usuario.builder()
                .nombreUsuario(nombreUsuario)
                .correoElectronico(correoElectronico)
                .hashContrasena(passwordEncoder.encode(contrasena))
                .perfil(perfil)
                .estado(1)
                .intentosFallidos(0)
                .foto(null)
                .build();
        usuario.setAuditoria(creadoPor, true);
        usuario = usuarioRepository.save(usuario);

        if (fotoFile != null && !fotoFile.isEmpty()) {
            String nombreFoto = guardarFotoUsuario(usuario.getId(), fotoFile);
            usuario.setFoto(nombreFoto);
            usuario = usuarioRepository.save(usuario);
        }
        return usuario;
    }


    //  actualización usa directamente el ID
    @Transactional
    public Usuario actualizarUsuario(Long id, String nombreUsuario, String correoElectronico,
                                     String contrasena, Long idPerfil, Integer estado,
                                     MultipartFile fotoFile, String modificadoPor, String perfilUsuarioActual) throws IOException {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));

        if ("Administrador".equals(usuario.getPerfil().getNombre())
                && !"Administrador".equals(perfilUsuarioActual)) {
            throw new AccesoDenegadoException("No tiene permisos para editar a un administrador");
        }

        if (nombreUsuario != null && !nombreUsuario.equals(usuario.getNombreUsuario())) {
            if (usuarioRepository.existsByNombreUsuario(nombreUsuario)) {
                throw new RecursoDuplicadoException("El nombre de usuario ya existe");
            }
            usuario.setNombreUsuario(nombreUsuario);
        }

        if (correoElectronico != null && !correoElectronico.equals(usuario.getCorreoElectronico())) {
            if (usuarioRepository.existsByCorreoElectronico(correoElectronico)) {
                throw new RecursoDuplicadoException("El correo ya está registrado");
            }
            usuario.setCorreoElectronico(correoElectronico);
        }

        if (contrasena != null && !contrasena.isBlank()) {
            usuario.setHashContrasena(passwordEncoder.encode(contrasena));
        }

        if (idPerfil != null) {
            Perfil perfil = perfilRepository.findById(idPerfil)
                    .orElseThrow(() -> new NegocioException("Perfil no encontrado"));
            if (perfil.getEstado() != 1) {
                throw new NegocioException("No se puede asignar un perfil inactivo");
            }
            usuario.setPerfil(perfil);
        }

        if (estado != null) {
            usuario.setEstado(estado);
            if (estado == 2) {
                usuario.setFechaEliminacion(LocalDateTime.now());
            } else {
                usuario.setFechaEliminacion(null);
            }
        }

        // Manejo de la foto con ID fijo
        if (fotoFile != null && !fotoFile.isEmpty()) {
            // Eliminar la foto anterior si existe
            if (usuario.getFoto() != null) {
                eliminarFoto(usuario.getFoto());
            }
            // Guardar la nueva foto usando el ID del usuario
            String nombreFoto = guardarFotoUsuario(id, fotoFile);
            usuario.setFoto(nombreFoto);
        }

        usuario.setAuditoria(modificadoPor, false);
        return usuarioRepository.save(usuario);
    }

    // eliminar (sin cambios en lógica, pero ahora eliminarFoto apunta a usuarios/)
    @Transactional
    public void eliminarUsuario(Long id, String modificadoPor, Long idUsuarioActual, String perfilUsuarioActual) {
        if (id.equals(idUsuarioActual)) {
            throw new NegocioException("No puede eliminar su propio usuario");
        }
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));

        if ("Administrador".equals(usuario.getPerfil().getNombre()) && !"Administrador".equals(perfilUsuarioActual)) {
            throw new AccesoDenegadoException("No tiene permisos para eliminar a un administrador");
        }

        if (usuario.getFoto() != null) {
            eliminarFoto(usuario.getFoto());
            usuario.setFoto(null);
        }

        usuario.setEstado(2);
        usuario.setFechaEliminacion(LocalDateTime.now());
        usuario.setAuditoria(modificadoPor, false);
        usuarioRepository.save(usuario);
    }

    // restaurar (sin cambios)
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

    // consultas (sin cambios)
    public RespuestaUsuarioDTO obtenerUsuarioPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
        return toDto(usuario);
    }

    public Page<RespuestaUsuarioDTO> listarTodos(String busqueda, Pageable pageable) {
        String busquedaSegura = (busqueda == null || busqueda.isBlank()) ? "" : busqueda;
        Page<Usuario> page = usuarioRepository.buscarTodosExcluyendoEliminados(busquedaSegura, pageable);
        return page.map(this::toDto);
    }

    private RespuestaUsuarioDTO toDto(Usuario u) {
        return new RespuestaUsuarioDTO(
                u.getId(), u.getNombreUsuario(), u.getCorreoElectronico(),
                u.getPerfil().getNombre(), u.getEstado(),
                u.getFechaCreacion(), u.getFechaModificacion(),
                u.getFoto()
        );
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado"));
    }

    // crea la carpeta 'usuarios' dentro de uploadDir
    @PostConstruct
    public void init() {
        try {
            Path usuariosPath = Paths.get(uploadDir, "usuarios");
            if (!Files.exists(usuariosPath)) {
                Files.createDirectories(usuariosPath);
                System.out.println("Directorio de fotos de usuarios creado: " + usuariosPath.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("No se pudo crear el directorio de uploads/usuarios: " + e.getMessage());
        }
    }
}