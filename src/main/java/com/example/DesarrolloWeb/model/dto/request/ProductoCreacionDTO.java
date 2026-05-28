package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ProductoCreacionDTO(
        @NotBlank(message = "El nombre comercial es obligatorio")
        String nombre,

        String descripcion,

        @NotBlank(message = "El principio activo es obligatorio")
        String principioActivo,

        @NotBlank(message = "La concentración es obligatoria")
        String concentracion,

        @NotBlank(message = "El registro sanitario es obligatorio")
        String registroSanitario,

        @NotBlank(message = "El laboratorio fabricante es obligatorio")
        String laboratorio,

        @NotBlank(message = "La forma farmacéutica es obligatoria")
        String formaFarmaceutica,

        Long idCategoria,
        Integer estado
) {}
