package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RedSocialService {

    @Autowired private RedSocialRepository redSocialRepository;

    public List<RespuestaRedSocialDTO> listarTodas() {
        return redSocialRepository.findAll().stream().map(RespuestaRedSocialDTO::new).toList();
    }

    public List<RespuestaRedSocialDTO> listarActivas() {
        return redSocialRepository.findByActivoTrueOrderByNombre().stream()
                .map(RespuestaRedSocialDTO::new).toList();
    }

    @Transactional
    public RespuestaRedSocialDTO crear(RedSocialCreacionDTO dto, String creadoPor) {
        RedSocial red = RedSocial.builder()
                .nombre(dto.nombre())
                .url(dto.url())
                .icono(dto.icono())
                .activo(dto.activo() != null ? dto.activo() : true)
                .build();
        red.setAuditoria(creadoPor, true);
        RedSocial guardado = redSocialRepository.save(red);
        return new RespuestaRedSocialDTO(guardado);
    }

    @Transactional
    public RespuestaRedSocialDTO actualizar(Long id, RedSocialActualizacionDTO dto, String modificadoPor) {
        RedSocial red = redSocialRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Red social no encontrada"));
        if (dto.nombre() != null) red.setNombre(dto.nombre());
        if (dto.url() != null) red.setUrl(dto.url());
        if (dto.icono() != null) red.setIcono(dto.icono());
        if (dto.activo() != null) red.setActivo(dto.activo());
        red.setAuditoria(modificadoPor, false);
        RedSocial actualizado = redSocialRepository.save(red);
        return new RespuestaRedSocialDTO(actualizado);
    }

    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        if (!redSocialRepository.existsById(id)) {
            throw new NegocioException("Red social no encontrada");
        }
        redSocialRepository.deleteById(id);   // eliminación física
    }
}