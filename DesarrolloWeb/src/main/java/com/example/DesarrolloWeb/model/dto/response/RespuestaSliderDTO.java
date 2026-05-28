package com.example.DesarrolloWeb.model.dto.response;

import java.time.LocalDateTime;

public record RespuestaSliderDTO (
  Long id,
  String nombre,
  String rutaImagen,
  Integer orden,
  Boolean activo,
  LocalDateTime fechaCreacion,
  LocalDateTime fechaModificacion
){
    public RespuestaSliderDTO(Slider s){
        this(s.getId(), s.getNombre(),s.getRutaImagen(), s.getOrden(),s.getActivo(),
                s.getFechaCreacion(),s.getFechaModificacion());
    }
}
