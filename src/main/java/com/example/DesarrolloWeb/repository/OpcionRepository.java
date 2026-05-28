package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Opcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;   // ← IMPORTAR Optional

public interface OpcionRepository extends JpaRepository<Opcion, Long> {
    List<Opcion> findByEstadoOrderByOrdenAsc(Integer estado);
    Optional<Opcion> findByRutaApi(String rutaApi);
}