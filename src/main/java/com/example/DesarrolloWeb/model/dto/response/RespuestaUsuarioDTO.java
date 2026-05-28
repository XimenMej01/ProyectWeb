package com.example.DesarrolloWeb.model.dto.response;

import java.time.LocalDateTime;
public record RespuestaUsuarioDTO(
        Long id,
        String nombreUsuario,
        String correoElectronico,
        String nombrePerfil,
        Integer estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        String foto
) {}