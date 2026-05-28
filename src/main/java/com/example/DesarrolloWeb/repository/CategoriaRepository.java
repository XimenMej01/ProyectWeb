package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByNombreAndEstadoNot(String nombre, Integer estadoNot);

    Page<Categoria> findByNombreContainingAndEstadoNot(String nombre, Integer estadoNot, Pageable pageable);
    boolean existsByNombreAndEstadoNot(String nombre, Integer estadoNot);
    List<Categoria> findByEstado(Integer estado);

}