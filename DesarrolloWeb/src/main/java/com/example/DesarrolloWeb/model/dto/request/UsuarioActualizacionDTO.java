package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
public record UsuarioActualizacionDTO(
        @Size(min = 3, max = 50) String nombreUsuario,
        @Email String correoElectronico,
        String contrasena,
        Long idPerfil,
        Integer estado
) {}