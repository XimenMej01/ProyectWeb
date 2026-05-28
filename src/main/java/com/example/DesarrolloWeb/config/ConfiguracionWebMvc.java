package com.example.DesarrolloWeb.config;

import com.example.DesarrolloWeb.interceptor.InterceptorSesion;
import com.example.DesarrolloWeb.interceptor.InterceptorAutorizacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracionWebMvc implements WebMvcConfigurer {

    @Autowired private InterceptorSesion interceptorSesion;
    @Autowired private InterceptorAutorizacion interceptorAutorizacion;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptorAutorizacion)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/login",
                        "/api/logout",
                        "/api/yo",
                        "/api/me/menu",
                        "/api/usuarios/**",
                        "/api/perfiles/**",
                        "/api/opciones",
                        "/api/productos/**",
                        "/api/categorias/**",
                        "/api/presentaciones/**"
                );
    }
}