package com.example.DesarrolloWeb.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "redes_sociales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RedSocial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 255)
    private String url;

    @Column(length = 50)
    private String icono;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_modificacion", length = 50)
    private String usuarioModificacion;

    @PrePersist
    public void prePersist(){
        this.fechaCreacion = LocalDateTime.now();
        if(this.activo == null) this.activo=true;
    }

    public void  setAuditoria(String nombreUsuaio, boolean esCreacion){
        if (esCreacion) this.usuarioCreacion = nombreUsuaio;
        this.usuarioModificacion = nombreUsuaio;
    }


}
