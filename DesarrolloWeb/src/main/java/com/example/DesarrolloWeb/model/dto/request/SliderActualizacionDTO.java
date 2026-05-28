package com.example.DesarrolloWeb.model.dto.request;

import org.springframework.web.multipart.MultipartFile;

public record SliderActualizacionDTO (
  String nombre,
  MultipartFile imagen,
  Integer orden,
  Boolean activo
){}
