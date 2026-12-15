package com.chiletedevpath.comidaperucha.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa la tabla locales de la base central.
 */
@Getter
@Setter
@Entity
@Table(name = "locales")
public class Local {

    @Id
    @Column(name = "local_id")
    private Long localId;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "distrito")
    private String distrito;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "codigo_nodo")
    private String codigoNodo;

    @JsonIgnore
    @Column(name = "nombre_base_datos")
    private String nombreBaseDatos;

    @Column(name = "estado")
    private Boolean estado;
}
