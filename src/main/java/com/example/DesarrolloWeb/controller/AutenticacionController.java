package com.example.DesarrolloWeb.controller;


import com.example.DesarrolloWeb.exception.AccesoDenegadoException;
import com.example.DesarrolloWeb.model.dto.request.SolicitudLogin;
import com.example.DesarrolloWeb.model.dto.response.OpcionDTO;
import com.example.DesarrolloWeb.model.dto.response.RespuestaLogin;
import com.example.DesarrolloWeb.model.dto.response.RespuestaPerfilDTO;
import com.example.DesarrolloWeb.model.entity.Usuario;
import com.example.DesarrolloWeb.service.OpcionService;
import com.example.DesarrolloWeb.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AutenticacionController {

    @Autowired private UsuarioService usuarioService;
    @Autowired private OpcionService opcionService;

    @PostMapping("/login")
    public ResponseEntity<RespuestaLogin> login(@Valid @RequestBody SolicitudLogin solicitud, HttpSession session) {
        Usuario usuario = usuarioService.autenticar(solicitud.nombreUsuario(), solicitud.contrasena());
        session.setAttribute("idUsuario", usuario.getId());
        session.setAttribute("nombreUsuario", usuario.getNombreUsuario());
        session.setAttribute("idPerfil", usuario.getPerfil().getId());
        session.setAttribute("perfilNombre", usuario.getPerfil().getNombre());

        RespuestaLogin respuesta = new RespuestaLogin(
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getCorreoElectronico(),
                new RespuestaPerfilDTO(usuario.getPerfil())
        );
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/yo")
    public ResponseEntity<RespuestaLogin> obtenerUsuarioActual(HttpSession session) {
        Long idUsuario = (Long) session.getAttribute("idUsuario");
        if (idUsuario == null) throw new AccesoDenegadoException("No autenticado");
        Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
        RespuestaLogin respuesta = new RespuestaLogin(
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getCorreoElectronico(),
                new RespuestaPerfilDTO(usuario.getPerfil())
        );
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/me/menu")
    public ResponseEntity<List<OpcionDTO>> obtenerMenu(HttpSession session) {
        Long idPerfil = (Long) session.getAttribute("idPerfil");
        if (idPerfil == null) throw new AccesoDenegadoException("No autenticado");
        return ResponseEntity.ok(opcionService.listarOpcionesPorPerfil(idPerfil));
    }
}