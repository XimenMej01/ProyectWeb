package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductoActualizacionDTO(
        String nombre,
        String descripcion,
        String marca,
        String modelo,
        String sku,
        String codigoBarras,
        Long idCategoria,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        @Min(0) @Max(100) Integer porcentajeOferta,
        @Min(0) Integer stock,
        @Min(0) Integer stockMinimo,
        Long idPresentacionPrincipal,
        BigDecimal peso,
        @Min(0) Integer garantiaMeses,
        Integer estado
) {}