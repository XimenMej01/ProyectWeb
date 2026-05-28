package com.example.DesarrolloWeb.model.dto.request;

import java.math.BigDecimal;

public record PresentacionActualizacionDTO (
  String nombre,
  BigDecimal precioCosto,
  BigDecimal precioVenta,
  Integer estado
){}
