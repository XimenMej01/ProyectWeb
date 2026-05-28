package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findBySkuAndEstadoNot(String sku, Integer estadoNot);
    Optional<Producto> findByCodigoBarrasAndEstadoNot(String codigoBarras, Integer estadoNot);
    Page<Producto> findByNombreContainingOrSkuContainingAndEstadoNot(String nombre, String sku, Integer estadoNot, Pageable pageable);
    boolean existsByCategoriaIdAndEstadoNot(Long categoriaId, Integer estadoNot);
}
