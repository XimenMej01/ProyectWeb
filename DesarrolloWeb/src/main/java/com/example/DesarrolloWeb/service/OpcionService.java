package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.model.dto.response.OpcionDTO;
import com.example.DesarrolloWeb.repository.OpcionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class OpcionService {
    @Autowired private OpcionRepository opcionRepository;
    public List<OpcionDTO> listarOpcionesActivas() {
        return opcionRepository.findByEstadoOrderByOrdenAsc(1).stream()
                .map(OpcionDTO::new)
                .toList();
    }
}