package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Size;

public record PerfilActualizacionDTO(
        @Size(max = 50) String nombre,
        @Size(max = 255) String descripcion,
        Integer estado
) {}