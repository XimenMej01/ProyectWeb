package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuarioAndEstadoNot(String nombreUsuario, Integer estadoNot);

    // verifica existencia ignorando usuarios eliminados (estado = 2)
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Usuario u WHERE u.nombreUsuario = :nombreUsuario AND u.estado != 2")
    boolean existsByNombreUsuario(@Param("nombreUsuario") String nombreUsuario);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM Usuario u WHERE u.correoElectronico = :correo AND u.estado != 2")
    boolean existsByCorreoElectronico(@Param("correo") String correoElectronico);
    Optional<Usuario> findByCorreoElectronico(String correo);

    long countByPerfilIdAndEstadoNot(Long perfilId, Integer estadoNot);

    @Query("SELECT u FROM Usuario u WHERE (u.nombreUsuario LIKE %:busqueda% OR u.correoElectronico LIKE %:busqueda%) AND u.estado != 2")
    Page<Usuario> buscarTodosExcluyendoEliminados(@Param("busqueda") String busqueda, Pageable pageable);

    Optional<Usuario> findByNombreUsuarioAndEstado(String nombreUsuario, Integer estado);
    Optional<Usuario> findByCorreoElectronicoAndEstado(String correoElectronico, Integer estado);

}