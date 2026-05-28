package com.example.DesarrolloWeb.controller;

import com.example.DesarrolloWeb.model.dto.request.AsignarOpcionesDTO;
import com.example.DesarrolloWeb.model.dto.request.PerfilCreacionDTO;
import com.example.DesarrolloWeb.model.dto.request.PerfilActualizacionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaPerfilDTO;
import com.example.DesarrolloWeb.model.entity.Perfil;
import com.example.DesarrolloWeb.service.PerfilService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/perfiles")
public class PerfilController {

    @Autowired private PerfilService perfilService;

    @GetMapping
    public ResponseEntity<Page<RespuestaPerfilDTO>> listar(
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamano) {
        return ResponseEntity.ok(perfilService.listarTodos(busqueda, PageRequest.of(pagina, tamano)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaPerfilDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(perfilService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<RespuestaPerfilDTO> crear(@Valid @RequestBody PerfilCreacionDTO dto, HttpSession session) {
        String creadoPor = (String) session.getAttribute("nombreUsuario");
        Perfil perfil = perfilService.crearPerfil(dto, creadoPor);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RespuestaPerfilDTO(perfil));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaPerfilDTO> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody PerfilActualizacionDTO dto,
                                                         HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Long idPerfilUsuarioActual = (Long) session.getAttribute("idPerfil"); // guardado en el login
        Perfil perfil = perfilService.actualizarPerfil(id, dto, modificadoPor, idPerfilUsuarioActual);
        return ResponseEntity.ok(new RespuestaPerfilDTO(perfil));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Long idUsuarioActual = (Long) session.getAttribute("idUsuario");
        Long idPerfilUsuarioActual = (Long) session.getAttribute("idPerfil");
        perfilService.eliminarPerfil(id, modificadoPor, idUsuarioActual, idPerfilUsuarioActual);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/opciones")
    public ResponseEntity<Void> asignarOpciones(@PathVariable Long id,
                                                @Valid @RequestBody AsignarOpcionesDTO dto,
                                                HttpSession session) {
        String modificadoPor = (String) session.getAttribute("nombreUsuario");
        Long idPerfilUsuarioActual = (Long) session.getAttribute("idPerfil");
        perfilService.asignarOpciones(id, dto, modificadoPor, idPerfilUsuarioActual);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/opciones")
    public ResponseEntity<List<Long>> obtenerOpcionesAsignadas(@PathVariable Long id) {
        return ResponseEntity.ok(perfilService.obtenerOpcionesAsignadas(id));
    }
}