package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Presentacion;
import java.math.BigDecimal;

public record RespuestaPresentacionDTO(
        Long id,
        String nombre,
        String sku,
        String codigoBarras,
        Integer cantidad,
        String unidadMedida,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        Integer porcentajeOferta,
        Integer stock,
        Integer stockMinimo,
        BigDecimal peso,
        Integer garantiaMeses,
        Boolean esPrincipal,
        Integer estado,
        String fotoUrl
) {
    public RespuestaPresentacionDTO(Presentacion pres) {
        this(
                pres.getId(),
                pres.getNombre(),
                pres.getSku(),
                pres.getCodigoBarras(),
                pres.getCantidad(),
                pres.getUnidadMedida(),
                pres.getPrecioCosto(),
                pres.getPrecioVenta(),
                pres.getPorcentajeOferta(),
                pres.getStock(),
                pres.getStockMinimo(),
                pres.getPeso(),
                pres.getGarantiaMeses(),
                pres.getEsPrincipal(),
                pres.getEstado(),
                pres.getFoto() != null ? "/uploads/presentaciones/" + pres.getFoto() : null
        );
    }
}