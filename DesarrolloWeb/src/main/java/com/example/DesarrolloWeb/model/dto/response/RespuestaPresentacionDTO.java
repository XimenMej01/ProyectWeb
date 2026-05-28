package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Presentacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RespuestaPresentacionDTO (
        Long id,
        String nombre,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        Integer estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion
){
    public RespuestaPresentacionDTO(Presentacion p) {
        this(p.getId(), p.getNombre(), p.getPrecioCosto(), p.getPrecioVenta(),
                p.getEstado(), p.getFechaCreacion(), p.getFechaModificacion());
    }
}
