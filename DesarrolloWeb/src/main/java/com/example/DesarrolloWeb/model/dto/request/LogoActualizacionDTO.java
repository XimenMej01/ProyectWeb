package com.example.DesarrolloWeb.model.dto.request;

import org.springframework.web.multipart.MultipartFile;

public record LogoActualizacionDTO (
        MultipartFile Imagen, Boolean activo
){}
