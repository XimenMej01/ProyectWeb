package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
public class SliderService {

    @Autowired private SliderRepository sliderRepository;
    @Autowired private ArchivoService archivoService;

    public List<RespuestaSliderDTO> listarTodos() {
        return sliderRepository.findAll(Sort.by(Sort.Direction.ASC, "orden")).stream()
                .map(RespuestaSliderDTO::new).toList();
    }

    public List<RespuestaSliderDTO> listarActivos() {
        return sliderRepository.findByActivoTrue(Sort.by(Sort.Direction.ASC, "orden")).stream()
                .map(RespuestaSliderDTO::new).toList();
    }

    @Transactional
    public RespuestaSliderDTO crear(SliderCreacionDTO dto, String creadoPor) throws IOException {
        String rutaImagen = archivoService.guardarImagen(dto.imagen());
        Slider slider = Slider.builder()
                .nombre(dto.nombre())
                .rutaImagen(rutaImagen)
                .orden(dto.orden() != null ? dto.orden() : 0)
                .activo(dto.activo() != null ? dto.activo() : true)
                .build();
        slider.setAuditoria(creadoPor, true);
        Slider guardado = sliderRepository.save(slider);
        return new RespuestaSliderDTO(guardado);
    }

    @Transactional
    public RespuestaSliderDTO actualizar(Long id, SliderActualizacionDTO dto, String modificadoPor) throws IOException {
        Slider slider = sliderRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Slider no encontrado"));
        if (dto.nombre() != null) slider.setNombre(dto.nombre());
        if (dto.imagen() != null && !dto.imagen().isEmpty()) {
            archivoService.eliminarImagen(slider.getRutaImagen());
            String nuevaRuta = archivoService.guardarImagen(dto.imagen());
            slider.setRutaImagen(nuevaRuta);
        }
        if (dto.orden() != null) slider.setOrden(dto.orden());
        if (dto.activo() != null) slider.setActivo(dto.activo());
        slider.setAuditoria(modificadoPor, false);
        Slider actualizado = sliderRepository.save(slider);
        return new RespuestaSliderDTO(actualizado);
    }

    @Transactional
    public void eliminar(Long id, String modificadoPor) {
        Slider slider = sliderRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Slider no encontrado"));
        archivoService.eliminarImagen(slider.getRutaImagen());
        sliderRepository.delete(slider);  // eliminación física (opcional)
    }
}