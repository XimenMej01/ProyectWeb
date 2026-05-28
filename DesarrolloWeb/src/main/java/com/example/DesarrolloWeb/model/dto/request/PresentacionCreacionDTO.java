package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record PresentacionCreacionDTO (
        @NotBlank String nombre,
        @NotBlank BigDecimal precioCosto,
        @NotBlank BigDecimal precioVenta
        ){}
