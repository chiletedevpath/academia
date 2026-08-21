package com.chiletedevpath.comidaperucha.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa la tabla categorias de la base central.
 */
@Getter
@Setter
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @Column(name = "categoria_id")
    private Long categoriaId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "estado")
    private Boolean estado;
}
