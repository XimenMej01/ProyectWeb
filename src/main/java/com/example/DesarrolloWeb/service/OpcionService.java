package com.example.DesarrolloWeb.service;

import com.example.DesarrolloWeb.model.dto.response.OpcionDTO;
import com.example.DesarrolloWeb.repository.OpcionRepository;
import com.example.DesarrolloWeb.repository.PerfilOpcionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OpcionService {
    @Autowired private OpcionRepository opcionRepository;
    public List<OpcionDTO> listarOpcionesActivas() {
        return opcionRepository.findByEstadoOrderByOrdenAsc(1).stream()
                .map(OpcionDTO::new)
                .toList();
    }

    @Autowired private PerfilOpcionRepository perfilOpcionRepository;

    public List<OpcionDTO> listarOpcionesPorPerfil(Long idPerfil) {
        return perfilOpcionRepository.findByPerfilIdAndEstado(idPerfil, 1)
                .stream()
                .map(po -> new OpcionDTO(po.getOpcion()))
                .sorted(Comparator.comparing(OpcionDTO::orden))
                .collect(Collectors.toList());
    }
}