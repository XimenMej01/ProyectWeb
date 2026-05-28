package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Presentacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PresentacionRepository extends JpaRepository<Presentacion, Long> {
    List<Presentacion> findByProductoIdAndEstado(Long productoId, int estado);
    Optional<Presentacion> findBySku(String sku);
    Optional<Presentacion> findByCodigoBarras(String codigoBarras);
    boolean existsByProductoIdAndNombreAndEstadoNot(Long productoId, String nombre, int estadoNot);

    // contar presentaciones activas (no eliminadas) de un producto
    long countByProductoIdAndEstadoNot(Long productoId, int estadoNot);

    // listar todas las presentaciones activas para el selector dinámico
    List<Presentacion> findAllByEstado(int estado);

    // Obtener todas las presentaciones no eliminadas lógicamente (estado != 2)
    List<Presentacion> findAllByEstadoNot(int estadoNot);

    // Obtener presentaciones de un producto que no estén eliminadas lógicamente
    List<Presentacion> findByProductoIdAndEstadoNot(Long productoId, int estadoNot);

    // Métodos añadidos para reactivación y validación de unicidad sobre activas
    Optional<Presentacion> findBySkuAndEstado(String sku, int estado);
    Optional<Presentacion> findByCodigoBarrasAndEstado(String codigoBarras, int estado);
    Optional<Presentacion> findByProductoIdAndNombreAndEstado(Long productoId, String nombre, int estado);
}