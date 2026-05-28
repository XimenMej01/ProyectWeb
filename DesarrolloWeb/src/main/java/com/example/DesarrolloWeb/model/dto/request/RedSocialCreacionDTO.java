package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record RedSocialCreacionDTO(
        @NotBlank String nombre,
        @NotBlank @Pattern(regexp = "^(http|https)://.*$", message = "Debe ser una URL válida") String url,
        String icono,
        Boolean activo
) {}