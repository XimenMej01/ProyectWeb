package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaCreacionDTO (
  @NotBlank @Size(max = 100) String nombre,
  @Size(max=255) String descripcion
){}
