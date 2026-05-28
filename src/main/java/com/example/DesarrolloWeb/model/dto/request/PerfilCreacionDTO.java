package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilCreacionDTO(
        @NotBlank @Size(max = 50) String nombre,
        @Size(max = 255) String descripcion
) {}