package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Size;

public record CategoriaActualizacionDTO (
        @Size(max = 100) String nombre,
        @Size(max = 255) String descripcion,
        Integer estado
){}
