package com.example.rumbopeandroidapp.ui.model

import kotlinx.serialization.Serializable

@Serializable
data class Viaje(
    val id: String,
    val cliente_id: String,
    val conductor_id: String? = null,
    val origen_lat: Double,
    val origen_lng: Double,
    val origen_direccion: String? = null,
    val destino_lat: Double? = null,
    val destino_lng: Double? = null,
    val destino_direccion: String? = null,
    val costo_estimado: Double? = null,
    val estado: String,          // "SOLICITADO", "EN_CAMINO", etc.
    val fecha_solicitud: String? = null
)