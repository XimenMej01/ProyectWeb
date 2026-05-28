package com.example.DesarrolloWeb.model.dto.request;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record LogoCreacionDTO (
        @NotNull MultipartFile imagen
        ){}
