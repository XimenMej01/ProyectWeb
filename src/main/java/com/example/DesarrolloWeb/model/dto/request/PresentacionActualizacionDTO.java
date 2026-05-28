package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record PresentacionActualizacionDTO(
        String nombre,
        String sku,
        String codigoBarras,
        @Min(1) Integer cantidad,
        String unidadMedida,
        BigDecimal precioCosto,
        BigDecimal precioVenta,
        @Min(0) Integer porcentajeOferta,
        @Min(0) Integer stock,
        @Min(0) Integer stockMinimo,
        BigDecimal peso,
        @Min(0) Integer garantiaMeses,
        Boolean esPrincipal,
        Integer estado
) {}