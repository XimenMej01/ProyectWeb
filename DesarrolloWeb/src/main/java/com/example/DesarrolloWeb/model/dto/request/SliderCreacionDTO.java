package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record SliderCreacionDTO (
        @NotBlank String nombre,
        @NotNull MultipartFile imagen,
        Integer orden,
        Boolean activo
        ){}
