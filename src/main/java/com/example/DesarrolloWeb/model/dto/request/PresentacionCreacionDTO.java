package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record PresentacionCreacionDTO(
        @NotBlank(message = "El nombre de la presentación es obligatorio")
        String nombre,

        @NotBlank(message = "El SKU es obligatorio")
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
        Boolean esPrincipal
) {}