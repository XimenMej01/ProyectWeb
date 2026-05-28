package com.example.DesarrolloWeb.model.dto.response;

import java.time.LocalDateTime;

public record RespuestaRedSocialDTO (
        Long id,
        String nombre,
        String url,
        String icono,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion
){
    public RespuestaRedSocialDTO(RedSocial r){
        this(r.getId(), r.getNombre(), r.getUrl(), r.getIcono(), r.getActivo(),
                r.getFechaCreacion(),r.getFechaModificacion());
    }
}
