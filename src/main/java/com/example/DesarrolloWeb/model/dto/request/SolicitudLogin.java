package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;
public record SolicitudLogin(@NotBlank String nombreUsuario, @NotBlank String contrasena) {}
