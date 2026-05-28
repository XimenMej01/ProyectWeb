package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.*;
public record UsuarioCreacionDTO(
        @NotBlank @Size(min = 3, max = 50) String nombreUsuario,
        @NotBlank @Email String correoElectronico,
        @NotBlank String contrasena,
        @NotNull Long idPerfil
) {}
