package com.example.DesarrolloWeb.model.dto.response;

import com.example.DesarrolloWeb.model.entity.Producto;
import java.time.LocalDateTime;
import java.util.List;

public record RespuestaProductoDTO(
        Long id,
        String nombre,
        String descripcion,
        String fotoUrl,
        String principioActivo,
        String concentracion,
        String registroSanitario,
        String laboratorio,
        String formaFarmaceutica,
        RespuestaCategoriaDTO categoria,
        RespuestaPresentacionDTO presentacionPrincipal,
        List<RespuestaPresentacionDTO> presentaciones,
        Integer estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion
) {
    //Constructor que recibe el producto y la lista de presentaciones activas.
    public RespuestaProductoDTO(Producto p, List<RespuestaPresentacionDTO> pres) {
        this(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getFoto() != null ? "/uploads/productos/" + p.getFoto() : null,
                p.getPrincipioActivo(),
                p.getConcentracion(),
                p.getRegistroSanitario(),
                p.getLaboratorio(),
                p.getFormaFarmaceutica(),
                p.getCategoria() != null ? new RespuestaCategoriaDTO(p.getCategoria()) : null,
                p.getPresentacionPrincipal() != null ? new RespuestaPresentacionDTO(p.getPresentacionPrincipal()) : null,
                pres,
                p.getEstado(),
                p.getFechaCreacion(),
                p.getFechaModificacion()
        );
    }
}