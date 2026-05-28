package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE " +
            "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%')) " +
            "OR LOWER(p.principioActivo) LIKE LOWER(CONCAT('%', :busqueda, '%')) " +
            "OR LOWER(p.registroSanitario) LIKE LOWER(CONCAT('%', :busqueda, '%')) " +
            "OR LOWER(p.laboratorio) LIKE LOWER(CONCAT('%', :busqueda, '%'))) " +
            "AND p.estado != :estadoNot")
    Page<Producto> buscar(@Param("busqueda") String busqueda,
                          @Param("estadoNot") int estadoNot,
                          Pageable pageable);

    Page<Producto> findByEstadoNot(Integer estadoNot, Pageable pageable);

    boolean existsByCategoriaIdAndEstadoNot(Long categoriaId, Integer estadoNot);

    Optional<Producto> findByRegistroSanitario(String registroSanitario);

    @Query("SELECT COUNT(p) > 0 FROM Producto p WHERE p.registroSanitario = :rs AND p.id <> :id")
    boolean existsByRegistroSanitarioAndIdNot(@Param("rs") String registroSanitario, @Param("id") Long id);

    // Métodos añadidos para reactivación
    Optional<Producto> findByRegistroSanitarioAndEstado(String registroSanitario, int estado);
    Optional<Producto> findByNombreAndEstado(String nombre, int estado);
}