package com.chiletedevpath.comidaperucha.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Entidad que representa la tabla productos de la base central.
 * Esta tabla pertenece a la base comidaperucha_central_db.
 */
@Getter
@Setter
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "categoria_id")
    private Long categoriaId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "precio")
    private BigDecimal precio;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(name = "destacado")
    private Boolean destacado;

    @Column(name = "estado")
    private Boolean estado;
}
