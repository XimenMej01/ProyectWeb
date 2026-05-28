package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
public class LogoService {

    @Autowired private LogoRepository logoRepository;
    @Autowired private ArchivoService archivoService;

    public List<RespuestaLogoDTO> listarTodos() {
        return logoRepository.findAll().stream().map(RespuestaLogoDTO::new).toList();
    }

    public RespuestaLogoDTO obtenerLogoActivo() {
        Logo logo = logoRepository.findByActivoTrue().orElse(null);
        return logo != null ? new RespuestaLogoDTO(logo) : null;
    }

    @Transactional
    public RespuestaLogoDTO crear(LogoCreacionDTO dto, String creadoPor) throws IOException {
        String rutaImagen = archivoService.guardarImagen(dto.imagen());
        Logo logo = Logo.builder()
                .rutaImagen(rutaImagen)
                .activo(false)   // por defecto inactivo, luego se puede activar
                .build();
        logo.setAuditoria(creadoPor, true);
        Logo guardado = logoRepository.save(logo);
        return new RespuestaLogoDTO(guardado);
    }

    @Transactional
    public RespuestaLogoDTO actualizar(Long id, LogoActualizacionDTO dto, String modificadoPor) throws IOException {
        Logo logo = logoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Logo no encontrado"));
        if (dto.Imagen() != null && !dto.Imagen().isEmpty()) {
            // Eliminar imagen anterior
            archivoService.eliminarImagen(logo.getRutaImagen());
            String nuevaRuta = archivoService.guardarImagen(dto.Imagen());
            logo.setRutaImagen(nuevaRuta);
        }
        if (dto.activo() != null) {
            if (dto.activo()) {
                // Desactivar cualquier otro logo activo
                logoRepository.findByActivoTrue().ifPresent(activo -> {
                    activo.setActivo(false);
                    logoRepository.save(activo);
                });
            }
            logo.setActivo(dto.activo());
        }
        logo.setAuditoria(modificadoPor, false);
        Logo actualizado = logoRepository.save(logo);
        return new RespuestaLogoDTO(actualizado);
    }

    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        Logo logo = logoRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Logo no encontrado"));
        archivoService.eliminarImagen(logo.getRutaImagen());
        logoRepository.delete(logo);   // eliminación física (opcional, se puede lógica)
    }
}