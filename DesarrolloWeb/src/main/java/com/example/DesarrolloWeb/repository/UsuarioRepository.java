package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Autenticación: buscar por nombre de usuario y estado != 2 (no eliminado)
    Optional<Usuario> findByNombreUsuarioAndEstadoNot(String nombreUsuario, Integer estadoNot);

    // Verificar existencia
    boolean existsByNombreUsuario(String nombreUsuario);
    boolean existsByCorreoElectronico(String correoElectronico);

    // Listado paginado con búsqueda, excluyendo eliminados
    Page<Usuario> findByNombreUsuarioContainingOrCorreoElectronicoContainingAndEstadoNot(
            String nombreUsuario, String correoElectronico, Integer estadoNot, Pageable pageable);

    // Contar usuarios activos/no eliminados por perfil
    long countByPerfilIdAndEstadoNot(Long perfilId, Integer estadoNot);
}