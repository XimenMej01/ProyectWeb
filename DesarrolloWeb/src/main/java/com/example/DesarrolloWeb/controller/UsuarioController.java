package com.example.DesarrolloWeb.controller;

import com.example.DesarrolloWeb.model.dto.request.UsuarioCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.UsuarioActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaUsuarioDTO;
import com.example.DesarrolloWeb.model.entity.Usuario;
import com.example.DesarrolloWeb.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    @Autowired private UsuarioService usuarioService;
    // NOTA: La verificación de autenticación y permisos se realiza en los interceptores.
    // No es necesario repetir checkSession() aquí.
    @GetMapping
    public ResponseEntity<Page<RespuestaUsuarioDTO>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano,
            HttpSession session) {
        Page<RespuestaUsuarioDTO> usuarios = usuarioService.listarTodos(busqueda, PageRequest.of(pagina, tamano));
        return ResponseEntity.ok(usuarios);
    }
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaUsuarioDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerUsuarioPorId(id));
    }
    @PostMapping
    public ResponseEntity<RespuestaUsuarioDTO> crear(@Valid @RequestBody UsuarioCreacionDTO dto, HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Usuario creado = usuarioService.crearUsuario(dto, creadoPor);
        RespuestaUsuarioDTO respuesta = new RespuestaUsuarioDTO(
                creado.getId(), creado.getNombreUsuario(), creado.getCorreoElectronico(),
                creado.getPerfil().getNombre(), creado.getEstado(),
                creado.getFechaCreacion(), creado.getFechaModificacion()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
    @PutMapping("/{id}")
    public ResponseEntity<RespuestaUsuarioDTO> actualizar(@PathVariable Long id,
                                                          @Valid @RequestBody UsuarioActualizacionDTO dto,
                                                          HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Usuario actualizado = usuarioService.actualizarUsuario(id, dto, modificadoPor);
        RespuestaUsuarioDTO respuesta = new RespuestaUsuarioDTO(
                actualizado.getId(), actualizado.getNombreUsuario(), actualizado.getCorreoElectronico(),
                actualizado.getPerfil().getNombre(), actualizado.getEstado(),
                actualizado.getFechaCreacion(), actualizado.getFechaModificacion()
        );
        return ResponseEntity.ok(respuesta);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Long idUsuarioActual = (Long) session.getAttribute("idUsuario");
        usuarioService.eliminarUsuario(id, modificadoPor, idUsuarioActual);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Void> restaurar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        usuarioService.restaurarUsuario(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }
}