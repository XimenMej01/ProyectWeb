package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Presentacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PresentacionRepository extends JpaRepository<Presentacion, Long> {
    List<Presentacion> findByProductoIdAndEstado (Long productoId, Integer estado);
    boolean existsByProductoIdAndNombreAndEstadoNot(Long productoId, String nombre, Integer estadoNot);
}
