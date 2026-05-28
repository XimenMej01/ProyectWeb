package com.example.DesarrolloWeb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/fotos/**")
                .addResourceLocations("file:" + uploadDir + "/usuarios/");

        registry.addResourceHandler("/uploads/productos/**")
                .addResourceLocations("file:" + uploadDir + "/productos/");

        registry.addResourceHandler("/uploads/presentaciones/**")
                .addResourceLocations("file:" + uploadDir + "/presentaciones/");


    }
}