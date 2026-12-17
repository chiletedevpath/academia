package com.example.rumbopeandroidapp

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.rumbopeandroidapp.data.model.LoginRequest
import com.example.rumbopeandroidapp.data.model.RegisterRequest
import com.example.rumbopeandroidapp.data.repository.AuthRepository
import com.example.rumbopeandroidapp.data.supabase.SupabaseClientConfig
import com.example.rumbopeandroidapp.ui.model.DriverRepository
import com.example.rumbopeandroidapp.ui.model.Viaje
import com.example.rumbopeandroidapp.ui.screens.decodificarFotoPerfil
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
class ViajeDashboardTest {
    private fun requiereSupabaseLocal() {
        assumeTrue(
            "Requiere una instancia Supabase local",
            Regex("""http://127\.0\.0\.1:\d{1,5}""").matches(BuildConfig.RUMBOPE_SUPABASE_URL)
        )
    }

    @Test
    fun cancelaCanalRealtimeAlTerminarLaColecta() = runBlocking {
        requiereSupabaseLocal()
        val client = SupabaseClientConfig.client
        val realtime = client.realtime
        val previos = realtime.subscriptions.keys.toSet()
        repeat(2) {
            val job = launch { DriverRepository(client, AuthRepository()).listenToPendingViajes().collect {} }
            try {
                withTimeout(10000) {
                    while (realtime.subscriptions.none { (tema, canal) ->
                        tema !in previos && canal.status.value == RealtimeChannel.Status.SUBSCRIBED
                    }) delay(50)
                }
                assertEquals(1, (realtime.subscriptions.keys - previos).size)
            } finally {
                job.cancelAndJoin()
            }
            assertEquals(previos, realtime.subscriptions.keys.toSet())
        }
    }

    @Test
    fun limitaFotoGrandeYRechazaContenidoInvalido() {
        val contenido = ByteArrayOutputStream().use { salida ->
            val original = Bitmap.createBitmap(3000, 1500, Bitmap.Config.ARGB_8888)
            try {
                check(original.compress(Bitmap.CompressFormat.PNG, 100, salida))
                salida.toByteArray()
            } finally {
                original.recycle()
            }
        }
        val foto = decodificarFotoPerfil { contenido.inputStream() }
        try {
            assertEquals(1024, foto.width)
            assertEquals(512, foto.height)
        } finally {
            foto.recycle()
        }
        assertThrows(IllegalArgumentException::class.java) {
            decodificarFotoPerfil { byteArrayOf(1, 2, 3).inputStream() }
        }
    }

    @Test
    fun modoDemoNoAnunciaRegistroExitoso() = runBlocking {
        assumeTrue("Requiere la variante de demostración", BuildConfig.RUMBOPE_DEMO)
        val respuesta = AuthRepository().registerUser(
            RegisterRequest("registro@rumbope.test", "solo-fixture-sin-envio", "Registro de prueba")
        )
        assertEquals(false, respuesta.success)
        assertEquals(
            "El registro no está disponible en la demostración. Usa una cuenta de prueba ya preparada.",
            respuesta.message
        )
    }

    @Test
    fun perfilAusenteNoDejaSesionYConductorPuedeCerrarSesion() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        requiereSupabaseLocal()
        val auth = SupabaseClientConfig.client.auth
        val repo = AuthRepository()
        fun credenciales(cuenta: String) = LoginRequest(
            requireNotNull(args.getString("${cuenta}Email")),
            requireNotNull(args.getString("${cuenta}Password"))
        )
        try {
            val sinPerfil = repo.login(credenciales("admin"))
            assertEquals(false, sinPerfil.success)
            assertEquals("Perfil de usuario no encontrado", sinPerfil.message)
            assertNull(auth.currentSessionOrNull())

            val conductor = repo.login(credenciales("conductor"))
            assertEquals(true, conductor.success)
            assertEquals("CONDUCTOR", conductor.user?.rol)
            assertEquals(true, repo.logout())
            assertNull(auth.currentSessionOrNull())
        } finally {
            if (auth.currentSessionOrNull() != null) auth.clearSession()
        }
    }

    @Test
    fun conductorActualizaViajeYDashboardLoConsulta() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        requiereSupabaseLocal()
        val viajeId = requireNotNull(args.getString("viajeId"))
        val client = SupabaseClientConfig.client
        suspend fun entrar(cuenta: String) {
            client.auth.signInWith(Email) {
                email = requireNotNull(args.getString("${cuenta}Email"))
                password = requireNotNull(args.getString("${cuenta}Password"))
            }
        }
        try {
            entrar("conductor")
            try {
                val perfil = requireNotNull(AuthRepository().getCurrentUser())
                assertEquals("CONDUCTOR", perfil.rol)
                val inicial = client.from("viajes").select {
                    filter { eq("id", viajeId) }
                }.decodeSingle<Viaje>()
                assertEquals("El fixture debe ser nuevo o estar en ACEPTADO", "ACEPTADO", inicial.estado)
                assertEquals(false, client.postgrest.rpc("dashboard_access").decodeAs<Boolean>())
                DriverRepository(client, AuthRepository()).marcarLlegada(viajeId)
            } finally {
                client.auth.signOut()
            }
            entrar("admin")
            assertEquals(true, client.postgrest.rpc("dashboard_access").decodeAs<Boolean>())
            var pagina = 0
            var viaje: JsonObject? = null
            do {
                val result = client.postgrest.rpc(
                    "dashboard_list", buildJsonObject {
                        put("p_resource", "viajes")
                        put("p_page", pagina)
                    }
                ).decodeAs<JsonObject>()
                viaje = result.getValue("rows").jsonArray
                    .map { it.jsonObject }
                    .singleOrNull { it["id"]?.jsonPrimitive?.content == viajeId }
                pagina++
            } while (viaje == null && pagina * 25L < result.getValue("total").jsonPrimitive.long)
            checkNotNull(viaje) { "El panel no devolvió el viaje de prueba" }
            assertEquals("EN_CAMINO", viaje.getValue("estado").jsonPrimitive.content)
        } finally {
            if (client.auth.currentSessionOrNull() != null) client.auth.signOut()
        }
    }
}
