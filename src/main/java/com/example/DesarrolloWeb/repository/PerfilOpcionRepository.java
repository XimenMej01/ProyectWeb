package com.example.DesarrolloWeb.repository;

import com.example.DesarrolloWeb.model.entity.PerfilOpcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface PerfilOpcionRepository extends JpaRepository<PerfilOpcion, Long> {
    List<PerfilOpcion> findByPerfilId(Long perfilId);
    boolean existsByPerfilIdAndOpcionRutaApiAndEstado(Long perfilId, String rutaApi, Integer estado);
    @Modifying
    @Transactional
    @Query("DELETE FROM PerfilOpcion po WHERE po.perfil.id = ?1")
    void eliminarPorPerfilId(Long perfilId);
    List<PerfilOpcion> findByPerfilIdAndEstado(Long perfilId, Integer estado);

    boolean existsByPerfilIdAndOpcionId(Long perfilId, Long opcionId);

}