package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Categoria;

import java.time.LocalDateTime;

public record RespuestaCategoriaDTO(
   Long id,
   String nombre,
   String descripcion,
   Integer estado,
   LocalDateTime fechaCreacion,
   LocalDateTime fechaModificacion
) {
    public RespuestaCategoriaDTO(Categoria c){
        this(c.getId(), c.getNombre(), c.getDescripcion(),
                c.getEstado(), c.getFechaCreacion(), c.getFechaModificacion());
    }
}
