package com.example.rumbopeandroidapp.ui.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UsuarioDto(
    val id: String,
    val email: String,
    val nombre: String = "Usuario",
    val apellido: String? = null,
    val dni: String? = null,

    @SerialName("fecha_nacimiento")
    val fechaNacimiento: String? = null,

    @SerialName("foto_perfil_url")
    val fotoPerfilUrl: String? = null,

    val telefono: String? = null,

    @SerialName("email_verificado")
    val emailVerificado: Boolean = false,

    val activo: Boolean = true,

    val rol: String = "CLIENTE",

    @SerialName("rol_verificado")
    val rolVerificado: Boolean = false,

    @SerialName("calificacion_promedio")
    val calificacionPromedio: Double = 0.0,

    @SerialName("ultimo_login")
    val ultimoLogin: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)