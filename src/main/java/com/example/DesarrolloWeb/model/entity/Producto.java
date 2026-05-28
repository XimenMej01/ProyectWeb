package com.example.DesarrolloWeb.model.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Datos generales
    @NotBlank(message = "El nombre comercial es obligatorio")
    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 255)
    private String foto;  // Ruta o URL de la imagen

    // Campos según DIGEMID (obligatorios para medicamentos)
    @NotBlank(message = "El principio activo es obligatorio")
    @Column(name = "principio_activo", length = 200)
    private String principioActivo;  // Denominación Común Internacional (DCI)

    @NotBlank(message = "La concentración es obligatoria")
    @Column(length = 50)
    private String concentracion;

    @NotBlank(message = "El registro sanitario es obligatorio")
    @Column(name = "registro_sanitario", length = 20, unique = true)
    private String registroSanitario; // Código DIGEMID

    @NotBlank(message = "El laboratorio fabricante es obligatorio")
    @Column(length = 100)
    private String laboratorio;      // Fabricante o titular (reemplaza a 'marca')

    @NotBlank(message = "La forma farmacéutica es obligatoria")
    @Column(name = "forma_farmaceutica", length = 100)
    private String formaFarmaceutica; // Tableta, Cápsula, Jarabe, Crema, etc.

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;     // Categoría dinámica (solo activas aparecen en formulario)

    // --- Lista de presentaciones comerciales (variantes)
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Presentacion> presentaciones = new ArrayList<>();

    // --- Estado y auditoría ---
    @Column(nullable = false)
    private Integer estado = 1;      // 0=Inactivo, 1=Activo, 2=Eliminado

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "fecha_eliminacion")
    private LocalDateTime fechaEliminacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_modificacion", length = 50)
    private String usuarioModificacion;

    //  Métodos de ciclo de vida
    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estado == null) this.estado = 1;
    }

    public void setAuditoria(String nombreUsuario, boolean esCreacion) {
        if (esCreacion) this.usuarioCreacion = nombreUsuario;
        this.usuarioModificacion = nombreUsuario;
    }

    // Métodos helpers para manejar presentaciones
    public void addPresentacion(Presentacion presentacion) {
        presentaciones.add(presentacion);
        presentacion.setProducto(this);
    }

    public void removePresentacion(Presentacion presentacion) {
        presentaciones.remove(presentacion);
        presentacion.setProducto(null);
    }

    // Obtiene la presentación marcada como principal (si existe).
     //Útil para mostrar un precio/stock por defecto en listados.

    public Presentacion getPresentacionPrincipal() {
        return presentaciones.stream()
                .filter(Presentacion::getEsPrincipal)
                .findFirst()
                .orElse(null);
    }
}
