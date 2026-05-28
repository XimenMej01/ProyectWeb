package com.example.DesarrolloWeb.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "opciones")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Opcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "ruta", length = 200)
    private String rutaApi;

    @Column(length = 50)
    private String icono;

    private Integer orden;

    @Column(nullable = false)
    private Integer estado = 1;

    @PrePersist
    public void prePersist() {
        if (estado == null) estado = 1;
        if (orden == null) orden = 0;
    }
}