package com.example.DesarrolloWeb.model.dto.request;

import java.time.LocalDateTime;

public record RespuestaLogoDTO (
        Long id,
        String rutaImagen,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion
){
    public RespuestaLogoDTO(Logo l){
        this(l.getId(),l.getRutaImagen(), l.getActivo(), l.getFechaCreacion(), l.getFechaModificacion());
    }
}
