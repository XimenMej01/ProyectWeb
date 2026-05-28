package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductoCreacionDTO(
        @NotBlank String nombre,
        String descripcion,
        String marca,
        String modelo,
        @NotBlank String sku,
        String codigoBarras,
        Long idCategoria,
        @NotNull BigDecimal precioCosto,
        @NotNull BigDecimal precioVenta,
        @Min(0) @Max(100) Integer porcentajeOferta,
        @Min(0) Integer stock,
        @Min(0) Integer stockMinimo,
        Long idPresentacionPrincipal,
        BigDecimal peso,
        @Min(0) Integer garantiaMeses,
        Integer estado

) {}
