package com.example.DesarrolloWeb.model.dto.request;

public record ProductoActualizacionDTO(
        String nombre,
        String descripcion,
        String principioActivo,
        String concentracion,
        String registroSanitario,
        String laboratorio,
        String formaFarmaceutica,
        Long idCategoria,
        Integer estado
) {}