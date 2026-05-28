package com.example.DesarrolloWeb.model.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "perfiles_opciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilOpcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_perfil", nullable = false)
    private Perfil perfil;

    @ManyToOne
    @JoinColumn(name = "id_opcion", nullable = false)
    private Opcion opcion;

    @Column(nullable = false)
    private Integer estado = 1;
}