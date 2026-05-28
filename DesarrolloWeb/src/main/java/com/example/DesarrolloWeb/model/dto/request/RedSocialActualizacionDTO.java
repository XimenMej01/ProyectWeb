package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Pattern;
public record RedSocialActualizacionDTO(
        String nombre,
        @Pattern(regexp = "^(http|https)://.*$", message = "URL inválida") String url,
        String icono,
        Boolean activo
) {}