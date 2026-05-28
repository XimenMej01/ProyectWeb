package com.example.DesarrolloWeb.model.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "presentaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Presentacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de la presentación es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El SKU es obligatorio")
    @Column(unique = true, length = 50)
    private String sku;

    @Column(name = "codigo_barras", unique = true, length = 50)
    private String codigoBarras;

    @Min(1)
    private Integer cantidad;
    private String unidadMedida;

    @Column(name = "precio_costo", precision = 10, scale = 2)
    private BigDecimal precioCosto;

    @Column(name = "precio_venta", precision = 10, scale = 2)
    private BigDecimal precioVenta;

    @Column(name = "porcentaje_oferta")
    private Integer porcentajeOferta = 0;

    @Min(0)
    private Integer stock = 0;

    @Column(name = "stock_minimo")
    @Min(0)
    private Integer stockMinimo = 0;

    @Column(precision = 10, scale = 2)
    private BigDecimal peso;

    @Column(name = "garantia_meses")
    private Integer garantiaMeses = 0;

    // imagen propia de la presentación ---
    @Column(length = 255)
    private String foto;  // nombre del archivo de imagen

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "es_principal")
    private Boolean esPrincipal = false;

    @Column(nullable = false)
    private Integer estado = 1;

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
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estado == null) this.estado = 1;
        if (this.porcentajeOferta == null) this.porcentajeOferta = 0;
        if (this.esPrincipal == null) this.esPrincipal = false;
    }

    public void setAuditoria(String nombreUsuario, boolean esCreacion) {
        if (esCreacion) this.usuarioCreacion = nombreUsuario;
        this.usuarioModificacion = nombreUsuario;
    }
}
