package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Perfil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
    boolean existsByNombre(String nombre);
    Optional<Perfil> findByNombre(String nombre);
    Page<Perfil> findByNombreContainingAndEstadoNot(String nombre, Integer estadoNot, Pageable pageable);

}