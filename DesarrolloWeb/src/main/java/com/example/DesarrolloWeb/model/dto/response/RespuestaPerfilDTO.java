package com.example.DesarrolloWeb.model.dto.response;

import java.time.LocalDateTime;
import java.util.List;
public record RespuestaPerfilDTO(
        Long id,
        String nombre,
        String descripcion,
        Integer estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        List<OpcionDTO> opciones
) {
    public RespuestaPerfilDTO(com.example.DesarrolloWeb.model.entity.Perfil p) {
        this(p.getId(), p.getNombre(), p.getDescripcion(), p.getEstado(),
                p.getFechaCreacion(), p.getFechaModificacion(),
                p.getOpcionesActivas().stream().map(OpcionDTO::new).toList());
    }
}