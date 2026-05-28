package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Producto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RespuestaProductoDTO(
        Long id,
        String nombre,
        String descripcion,
        String marca,
        String modelo,
        String sku,
        String codigoBarras,
        RespuestaCategoriaDTO categoria,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        Integer porcentajeOferta,
        Integer stock,
        Integer stockMinimo,
        RespuestaPresentacionDTO presentacionPrincipal,
        BigDecimal peso,
        Integer garantiaMeses,
        Integer estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        List<RespuestaPresentacionDTO> presentaciones
) {
    public RespuestaProductoDTO(Producto p, List<RespuestaPresentacionDTO> pres) {
        this(p.getId(), p.getNombre(), p.getDescripcion(), p.getMarca(), p.getModelo(),
                p.getSku(), p.getCodigoBarras(),
                p.getCategoria() != null ? new RespuestaCategoriaDTO(p.getCategoria()) : null,
                p.getPrecioCosto(), p.getPrecioVenta(), p.getPorcentajeOferta(),
                p.getStock(), p.getStockMinimo(),
                p.getPresentacionPrincipal() != null ? new RespuestaPresentacionDTO(p.getPresentacionPrincipal()) : null,
                p.getPeso(), p.getGarantiaMeses(), p.getEstado(),
                p.getFechaCreacion(), p.getFechaModificacion(), pres);
    }
}
