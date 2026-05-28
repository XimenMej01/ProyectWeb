package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Opcion;
public record OpcionDTO(Long id, String nombre, String rutaApi, String icono, Integer orden) {
    public OpcionDTO(Opcion op) {
        this(op.getId(), op.getNombre(), op.getRutaApi(), op.getIcono(), op.getOrden());
    }
}