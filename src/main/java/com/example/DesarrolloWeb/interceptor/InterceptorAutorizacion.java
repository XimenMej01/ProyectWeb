package com.example.DesarrolloWeb.interceptor;

import com.example.DesarrolloWeb.exception.AccesoDenegadoException;
import com.example.DesarrolloWeb.repository.PerfilOpcionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Component
public class InterceptorAutorizacion implements HandlerInterceptor {
    @Autowired private PerfilOpcionRepository perfilOpcionRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Long idPerfil = (Long) session.getAttribute("idPerfil");
        String ruta = request.getRequestURI();

        String rutaNormalizada = ruta.replaceAll("/\\d+$", "");

        boolean tienePermiso = perfilOpcionRepository.existsByPerfilIdAndOpcionRutaApiAndEstado(idPerfil, rutaNormalizada, 1);
        if (!tienePermiso) {
            tienePermiso = perfilOpcionRepository.existsByPerfilIdAndOpcionRutaApiAndEstado(idPerfil, ruta, 1);
        }
        if (!tienePermiso) {
            throw new AccesoDenegadoException("No tiene permiso para acceder a este recurso");
        }
        return true;
    }


}