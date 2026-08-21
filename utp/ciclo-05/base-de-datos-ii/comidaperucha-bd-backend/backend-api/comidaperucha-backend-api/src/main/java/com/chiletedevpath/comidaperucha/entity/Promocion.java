package com.chiletedevpath.comidaperucha.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa la tabla promociones de la base central.
 */
@Getter
@Setter
@Entity
@Table(name = "promociones")
public class Promocion {

    @Id
    @Column(name = "promocion_id")
    private Long promocionId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "precio_promocional")
    private BigDecimal precioPromocional;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(name = "estado")
    private Boolean estado;
}
