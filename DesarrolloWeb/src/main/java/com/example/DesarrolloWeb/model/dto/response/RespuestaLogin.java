package com.example.DesarrolloWeb.model.dto.response;

public record RespuestaLogin(
        Long id,
        String nombreUsuario,
        String correoElectronico,
        RespuestaPerfilDTO perfil
) {}