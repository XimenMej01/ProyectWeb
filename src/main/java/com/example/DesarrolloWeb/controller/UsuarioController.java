package com.example.DesarrolloWeb.controller;

import com.example.DesarrolloWeb.exception.NegocioException;
import com.example.DesarrolloWeb.model.dto.response.ErrorResponse;
import com.example.DesarrolloWeb.model.dto.response.RespuestaUsuarioDTO;
import com.example.DesarrolloWeb.model.entity.Usuario;
import com.example.DesarrolloWeb.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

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
    public ResponseEntity<?> crear(
            @RequestParam("nombreUsuario") String nombreUsuario,
            @RequestParam("correoElectronico") String correoElectronico,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("idPerfil") Long idPerfil,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) {

        try {
            String creadoPor = (String) session.getAttribute("nombreUsuario");
            Usuario creado = usuarioService.crearUsuario(nombreUsuario, correoElectronico, contrasena, idPerfil, fotoFile, creadoPor);
            RespuestaUsuarioDTO respuesta = new RespuestaUsuarioDTO(
                    creado.getId(), creado.getNombreUsuario(), creado.getCorreoElectronico(),
                    creado.getPerfil().getNombre(), creado.getEstado(),
                    creado.getFechaCreacion(), creado.getFechaModificacion(), creado.getFoto()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (NegocioException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al guardar la foto: " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error interno: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(
            @PathVariable Long id,
            @RequestParam(value = "nombreUsuario", required = false) String nombreUsuario,
            @RequestParam(value = "correoElectronico", required = false) String correoElectronico,
            @RequestParam(value = "contrasena", required = false) String contrasena,
            @RequestParam(value = "idPerfil", required = false) Long idPerfil,
            @RequestParam(value = "estado", required = false) Integer estado,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            HttpSession session) {
        try {
            String modificadoPor = (String) session.getAttribute("nombreUsuario");
            String perfilUsuarioActual = (String) session.getAttribute("perfilNombre");
            Usuario actualizado = usuarioService.actualizarUsuario(id, nombreUsuario, correoElectronico,
                    contrasena, idPerfil, estado, fotoFile, modificadoPor, perfilUsuarioActual);
            RespuestaUsuarioDTO respuesta = new RespuestaUsuarioDTO(
                    actualizado.getId(), actualizado.getNombreUsuario(), actualizado.getCorreoElectronico(),
                    actualizado.getPerfil().getNombre(), actualizado.getEstado(),
                    actualizado.getFechaCreacion(), actualizado.getFechaModificacion(), actualizado.getFoto()
            );
            return ResponseEntity.ok(respuesta);
        } catch (NegocioException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error al guardar la foto: " + e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error interno: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Long idUsuarioActual = (Long) session.getAttribute("idUsuario");
        String perfilUsuarioActual = (String) session.getAttribute("perfilNombre");
        usuarioService.eliminarUsuario(id, modificadoPor, idUsuarioActual, perfilUsuarioActual);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Void> restaurar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        usuarioService.restaurarUsuario(id, modificadoPor);
        return ResponseEntity.noContent().build();
    }
}