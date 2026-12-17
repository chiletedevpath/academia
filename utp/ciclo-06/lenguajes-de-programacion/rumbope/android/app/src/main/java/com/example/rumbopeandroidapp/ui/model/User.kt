package com.example.rumbopeandroidapp.data.model

import java.util.Date
import java.util.UUID

data class User(
    val id: UUID,
    val email: String,
    val nombre: String,
    val apellido: String? = null,
    val dni: String? = null,
    val fechaNacimiento: String? = null,
    val fotoPerfilUrl: String? = null,
    val telefono: String? = null,
    val emailVerificado: Boolean = false,
    val activo: Boolean = true,
    val rol: String = "CLIENTE",
    val rolVerificado: Boolean = false,
    val calificacionPromedio: Double = 0.0,
    val ultimoLogin: Date? = null,
    val createdAt: Date? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val nombres: String,
    val apellidos: String? = null,
    val dni: String? = null,
    val fechaNacimiento: String? = null,
    val telefono: String? = null,
    val rol: String = "CLIENTE"
)

data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val user: User? = null,
    val token: String? = null,
    val rol: String? = null,
    val rolVerificado: Boolean = false,
    val esConductor: Boolean = false,
    val esCliente: Boolean = false,
    val destino: String? = null
)
