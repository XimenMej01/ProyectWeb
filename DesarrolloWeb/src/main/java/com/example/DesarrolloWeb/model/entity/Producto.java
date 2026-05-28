package com.example.DesarrolloWeb.model.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "productos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 100)
    private String marca;

    @Column(length = 100)
    private String modelo;

    @NotBlank
    @Column(unique = true, length = 50)
    private String sku;  // Stock Keeping Unit

    @Column(name = "codigo_barras", unique = true, length = 50)
    private String codigoBarras;  // Solo numérico, validado en servicio

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(name = "precio_costo", precision = 10, scale = 2)
    private BigDecimal precioCosto;

    @Column(name = "precio_venta", precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "porcentaje_oferta")
    private Integer porcentajeOferta = 0; // 0 a 100

    @Min(0)
    private Integer stock = 0;

    @Column(name = "stock_minimo")
    @Min(0)
    private Integer stockMinimo = 0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "presentacion_principal_id")
    private Presentacion presentacionPrincipal; // opcional

    @Column(precision = 10, scale = 2)
    private BigDecimal peso; // en kg

    @Column(name = "garantia_meses")
    private Integer garantiaMeses = 0;

    @Column(nullable = false)
    private Integer estado = 1; // 0=Inactivo, 1=Activo, 2=Eliminado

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

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estado == null) this.estado = 1;
        if (this.porcentajeOferta == null) this.porcentajeOferta = 0;
    }

    public void setAuditoria(String nombreUsuario, boolean esCreacion) {
        if (esCreacion) this.usuarioCreacion = nombreUsuario;
        this.usuarioModificacion = nombreUsuario;
    }
}