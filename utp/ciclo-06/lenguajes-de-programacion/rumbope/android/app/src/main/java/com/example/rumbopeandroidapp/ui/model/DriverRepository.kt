package com.example.rumbopeandroidapp.ui.model

import com.example.rumbopeandroidapp.data.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.jan.supabase.postgrest.query.Order

class DriverRepository(
    private val supabase: SupabaseClient,
    private val authRepository: AuthRepository
) {

    suspend fun setOnline(isOnline: Boolean, lat: Double? = null, lng: Double? = null) {
        try {
            val userId = authRepository.getCurrentUser()?.id ?: return

            supabase.from("conductores").upsert(
                mapOf(
                    "usuario_id" to userId,
                    "online" to isOnline,
                    "disponible" to isOnline,
                    "latitud_actual" to lat,
                    "longitud_actual" to lng
                )
            ) {
                onConflict = "usuario_id"
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            android.util.Log.e("RUMBOPE", "Error en setOnline: ${e.message}", e)
        }
    }
    suspend fun aceptarViaje(viajeId: String): Viaje? {
        return try {

            val result = supabase.postgrest.rpc(
                function = "aceptar_viaje",
                parameters = mapOf("p_viaje_id" to viajeId)
            ).decodeAs<Viaje>()

            result
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            android.util.Log.e("RUMBOPE", "Excepción en aceptarViaje: ${e.message}", e)
            null
        }
    }
    suspend fun consultarViajeDemo(): Viaje? =
        supabase.from("viajes").select {
            filter { isIn("estado", listOf("ACEPTADO", "EN_CAMINO")) }
            order("fecha_solicitud", Order.DESCENDING)
            limit(1)
        }.decodeList<Viaje>().firstOrNull()

    suspend fun marcarLlegada(viajeId: String): Viaje =
        supabase.from("viajes")
            .update({ set("estado", "EN_CAMINO") }) {
                select()
                filter {
                    eq("id", viajeId)
                    eq("estado", "ACEPTADO")
                }
            }.decodeSingle<Viaje>()

    suspend fun cancelarViaje(viajeId: String) {
        supabase.from("viajes")
            .update({
                set("estado", "CANCELADO")
                set("conductor_id", null as String?)
            }) {
                filter { eq("id", viajeId) }
            }
    }



    suspend fun finalizarViaje(viajeId: String, costo: Double) {
        supabase.from("viajes")
            .update({
                set("estado", "FINALIZADO")
                set("fecha_fin", "now()")
                set("costo_final", costo)
            }) {
                filter { eq("id", viajeId) }
            }
    }

    suspend fun getGananciasHoy(conductorId: String): Double {
        return try {
            val hoy = java.time.LocalDate.now().toString()
            val result = supabase.from("viajes")
                .select(Columns.list("costo_final")) {
                    filter {
                        eq("conductor_id", conductorId)
                        eq("estado", "FINALIZADO")
                        gte("fecha_fin", "$hoy 00:00:00")
                    }
                }
                .decodeList<Map<String, Double?>>()

            result.sumOf { it["costo_final"] ?: 0.0 }
        } catch (e: Exception) {
            0.0
        }
    }




    fun listenToPendingViajes(): Flow<Viaje> = channelFlow {
        val channel = supabase.realtime.channel("viajes-${UUID.randomUUID()}")
        try {
            val cambios = channel.postgresChangeFlow<PostgresAction.Insert>("public") {
                table = "viajes"
            }.map { it.decodeRecord<Viaje>() }
            launch(start = CoroutineStart.UNDISPATCHED) {
                cambios.collect { send(it) }
            }
            channel.subscribe(blockUntilSubscribed = true)
            awaitCancellation()
        } finally {
            withContext(NonCancellable) { supabase.realtime.removeChannel(channel) }
        }
    }
}
