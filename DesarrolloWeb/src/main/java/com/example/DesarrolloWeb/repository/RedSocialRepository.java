package com.example.DesarrolloWeb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RedSocialRepository extends JpaRepository<RedSocial, Long> {
    List<RedSocial> findByActivoTrueOrderByNombre();
}