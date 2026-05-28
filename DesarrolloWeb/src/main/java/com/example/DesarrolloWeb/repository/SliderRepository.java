package com.example.DesarrolloWeb.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SliderRepository extends JpaRepository<Slider, Long> {
    List<Slider> findByActivoTrue(Sort sort);
}