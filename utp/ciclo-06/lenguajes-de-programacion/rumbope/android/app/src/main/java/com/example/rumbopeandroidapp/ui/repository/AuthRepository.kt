package com.example.rumbopeandroidapp.data.repository

import android.util.Log
import com.example.rumbopeandroidapp.BuildConfig
import com.example.rumbopeandroidapp.data.model.AuthResponse
import com.example.rumbopeandroidapp.data.model.LoginRequest
import com.example.rumbopeandroidapp.data.model.RegisterRequest
import com.example.rumbopeandroidapp.data.model.User
import com.example.rumbopeandroidapp.ui.model.UsuarioDto
import com.example.rumbopeandroidapp.data.supabase.SupabaseClientConfig
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AuthRepository {

    private val client = SupabaseClientConfig.client
    private val auth = client.auth
    private val postgrest = client.postgrest
    private val storage = client.storage

    private val TAG = "AuthRepository"

    companion object {
        private const val AVATARS_BUCKET = "imagenesperfil"
    }

    // LOGIN

    suspend fun login(request: LoginRequest): AuthResponse {

        return withContext(Dispatchers.IO) {

            val sesionAnterior = auth.currentSessionOrNull()
            var autenticado = false
            try {

                // 1. Autenticar con Supabase Auth
                auth.signInWith(Email) {
                    email = request.email
                    password = request.password
                }
                autenticado = true

                // 2. Obtener usuario autenticado
                val currentUser =
                    auth.currentUserOrNull()

                val userId =
                    currentUser?.id

                if (userId.isNullOrEmpty()) {
                    auth.clearSession()

                    Log.e(
                        TAG,
                        "No se pudo obtener usuario autenticado"
                    )

                    return@withContext AuthResponse(
                        success = false,
                        message = "Credenciales inválidas"
                    )
                }

                // 3. Obtener perfil
                val userResult =
                    postgrest
                        .from("usuarios")
                        .select {
                            filter {
                                eq(
                                    "id",
                                    userId
                                )
                            }
                        }
                        .decodeList<UsuarioDto>()

                if (userResult.isEmpty()) {
                    auth.clearSession()

                    Log.e(
                        TAG,
                        "Perfil no encontrado"
                    )

                    return@withContext AuthResponse(
                        success = false,
                        message = "Perfil de usuario no encontrado"
                    )
                }

                val userData =
                    userResult.first()

                val userRol =
                    when (
                        userData.rol.uppercase()
                    ) {

                        "CONDUCTOR" ->
                            "CONDUCTOR"

                        else ->
                            "CLIENTE"
                    }

                val rolVerificado =
                    userData.rolVerificado

                Log.d(
                    TAG,
                    "Perfil encontrado"
                )

                Log.d(
                    TAG,
                    "Rol: $userRol"
                )

                // 4. Actualizar último login
                try {

                    postgrest
                        .from("usuarios")
                        .update(
                            buildJsonObject {

                                put(
                                    "ultimo_login",
                                    obtenerFechaActual()
                                )
                            }
                        ) {

                            filter {
                                eq(
                                    "id",
                                    userId
                                )
                            }
                        }

                    Log.d(
                        TAG,
                        "Último login actualizado"
                    )

                } catch (e: Exception) {

                    Log.e(
                        TAG,
                        "No se pudo actualizar último login",
                        e
                    )
                }

                // 5. Registrar login
                registrarLogLogin(
                    usuarioId = userId,
                    email = request.email,
                    exitoso = true
                )

                // 6. Convertir DTO → User
                val user =
                    mapDtoToUser(userData)

                // 7. Determinar destino
                val destino =
                    when (userRol) {

                        "CONDUCTOR" ->
                            "DASHBOARD_CONDUCTOR"

                        else ->
                            "DASHBOARD_CLIENTE"
                    }

                AuthResponse(
                    success = true,
                    message = "Login exitoso",
                    user = user,
                    token =
                        auth.currentSessionOrNull()
                            ?.accessToken,
                    rol = userRol,
                    rolVerificado =
                        rolVerificado,
                    esConductor =
                        userRol == "CONDUCTOR",
                    esCliente =
                        userRol == "CLIENTE",
                    destino = destino
                )

            } catch (e: Exception) {
                if (autenticado || auth.currentSessionOrNull() != sesionAnterior) {
                    withContext(NonCancellable) { auth.clearSession() }
                }
                if (e is CancellationException) throw e
                Log.w(TAG, "No se pudo completar el inicio de sesión.")

                registrarLogLogin(
                    usuarioId = "",
                    email = request.email,
                    exitoso = false
                )

                AuthResponse(
                    success = false,
                    message = when {

                        e.message?.contains(
                            "Invalid login credentials",
                            ignoreCase = true
                        ) == true ->
                            "Credenciales inválidas"

                        e.message?.contains(
                            "Email not confirmed",
                            ignoreCase = true
                        ) == true ->
                            "Debes confirmar tu correo electrónico"

                        else ->
                            "No se pudo iniciar sesión. Inténtalo nuevamente."
                    }
                )
            }
        }
    }

    // REGISTRO

    suspend fun registerUser(
        request: RegisterRequest,
        imagenPerfil: ByteArray? = null
    ): AuthResponse {
        if (BuildConfig.RUMBOPE_DEMO) {
            return AuthResponse(false, "El registro no está disponible en la demostración. Usa una cuenta de prueba ya preparada.")
        }

        return withContext(Dispatchers.IO) {

            var registroIniciado = false
            try {
                val fechaSupabase = convertirFechaParaSupabase(request.fechaNacimiento)
                if (!request.fechaNacimiento.isNullOrBlank() && fechaSupabase == null) {
                    return@withContext AuthResponse(false, "La fecha de nacimiento no es válida")
                }

                // ROL

                val rolFinal =
                    when (
                        request.rol.uppercase()
                    ) {

                        "CONDUCTOR" ->
                            "CONDUCTOR"

                        else ->
                            "CLIENTE"
                    }

                Log.d(
                    TAG,
                    "Rol seleccionado: $rolFinal"
                )

                // 1. CREAR USUARIO EN SUPABASE AUTH
                registroIniciado = true

                auth.signUpWith(Email) {

                    email =
                        request.email

                    password =
                        request.password
                }

                // 2. OBTENER USUARIO CREADO

                val currentUser =
                    auth.currentUserOrNull()

                val userId =
                    currentUser?.id

                if (userId.isNullOrEmpty()) {

                    Log.e(
                        TAG,
                        "Supabase no devolvió usuario"
                    )

                    return@withContext AuthResponse(
                        success = false,
                        message = "No se pudo crear la cuenta. Verifica la configuración de confirmación de correo."
                    )
                }

                Log.d(
                    TAG,
                    "✉️ Email confirmado: ${
                        currentUser.emailConfirmedAt != null
                    }"
                )

                // 3. SUBIR FOTO

                var fotoUrl: String? = null

                if (
                    imagenPerfil != null &&
                    imagenPerfil.isNotEmpty()
                ) {

                    try {


                        val fileName = "perfil/$userId.jpg"

                        storage
                            .from(AVATARS_BUCKET)
                            .upload(
                                path = fileName,
                                data = imagenPerfil
                            )

                        fotoUrl =
                            "${SupabaseClientConfig.supabaseUrl}/storage/v1/object/public/imagenesperfil/$fileName"

                        Log.d(
                            TAG,
                            "📸 Foto subida correctamente"
                        )

                    } catch (e: Exception) {

                        Log.e(
                            TAG,
                            "Error subiendo foto",
                            e
                        )

                        /*
                         * Si falla la foto,
                         * el registro continúa.
                         */
                    }
                }

                // 5. ACTUALIZAR PERFIL

                val perfil =
                    buildJsonObject {

                        put(
                            "nombre",
                            request.nombres
                        )

                        put(
                            "apellido",
                            request.apellidos ?: ""
                        )

                        put(
                            "dni",
                            request.dni ?: ""
                        )

                        put(
                            "fecha_nacimiento",
                            fechaSupabase ?: ""
                        )

                        put(
                            "telefono",
                            request.telefono ?: ""
                        )

                        put(
                            "foto_perfil_url",
                            fotoUrl ?: ""
                        )

                        put(
                            "rol",
                            rolFinal
                        )

                        put(
                            "rol_verificado",
                            false
                        )

                        put(
                            "email_verificado",
                            currentUser.emailConfirmedAt != null
                        )
                    }

                Log.d(
                    TAG,
                    "📤 Actualizando perfil en usuarios..."
                )

                val perfilGuardado = postgrest
                    .from("usuarios")
                    .update(perfil) {
                        select()

                        filter {
                            eq(
                                "id",
                                userId
                            )
                        }
                    }.decodeList<UsuarioDto>().singleOrNull()

                auth.clearSession()
                if (perfilGuardado?.id != userId || perfilGuardado.rol != rolFinal) {
                    return@withContext AuthResponse(
                        success = false,
                        message = "No se pudo confirmar el perfil de la cuenta."
                    )
                }

                Log.d(
                    TAG,
                    "Perfil actualizado"
                )

                // 6. REGISTRO COMPLETADO

                Log.d(
                    TAG,
                    "Registro completado correctamente"
                )

                AuthResponse(
                    success = true,
                    message = "Cuenta creada correctamente. Inicia sesión para continuar."
                )

            } catch (e: Exception) {
                if (registroIniciado) withContext(NonCancellable) { auth.clearSession() }
                if (e is CancellationException) throw e
                Log.w(TAG, "No se pudo completar el registro.")

                AuthResponse(
                    success = false,
                    message = when {

                        e.message?.contains(
                            "User already registered",
                            ignoreCase = true
                        ) == true ->
                            "El email ya está registrado"

                        e.message?.contains(
                            "already registered",
                            ignoreCase = true
                        ) == true ->
                            "El email ya está registrado"

                        else ->
                            "No se pudo completar el registro. Inténtalo nuevamente."
                    }
                )
            }
        }
    }

    // OBTENER USUARIO

    suspend fun getUserById(
        userId: String
    ): User? {

        return withContext(Dispatchers.IO) {

            try {

                val result =
                    postgrest
                        .from("usuarios")
                        .select {
                            filter {
                                eq(
                                    "id",
                                    userId
                                )
                            }
                        }
                        .decodeList<UsuarioDto>()

                if (result.isEmpty()) {

                    Log.e(
                        TAG,
                        "No se encontró el perfil de la sesión"
                    )

                    return@withContext null
                }

                mapDtoToUser(
                    result.first()
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Error obteniendo usuario",
                    e
                )

                null
            }
        }
    }

    // LOGOUT

    suspend fun logout(): Boolean {

        return withContext(Dispatchers.IO) {

            try {

                auth.signOut()

                Log.d(
                    TAG,
                    "Sesión cerrada"
                )

                true

            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w(TAG, "No se pudo cerrar la sesión.")

                false
            }
        }
    }

    // SESIÓN ACTUAL

    suspend fun getCurrentUser(): User? {

        return withContext(Dispatchers.IO) {

            try {

                val currentUser =
                    auth.currentUserOrNull()

                if (currentUser != null) {

                    getUserById(
                        currentUser.id
                    )

                } else {

                    null
                }

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Error verificando sesión",
                    e
                )

                null
            }
        }
    }

    // DTO → USER

    private fun mapDtoToUser(
        data: UsuarioDto
    ): User {

        return User(

            id = UUID.fromString(
                data.id
            ),

            email = data.email,

            nombre = data.nombre,

            apellido = data.apellido,

            dni = data.dni,

            fechaNacimiento =
                data.fechaNacimiento,

            fotoPerfilUrl =
                data.fotoPerfilUrl,

            telefono =
                data.telefono,

            emailVerificado =
                data.emailVerificado,

            activo =
                data.activo,

            rol =
                when (
                    data.rol.uppercase()
                ) {

                    "CONDUCTOR" ->
                        "CONDUCTOR"

                    else ->
                        "CLIENTE"
                },

            rolVerificado =
                data.rolVerificado,

            calificacionPromedio =
                data.calificacionPromedio,

            ultimoLogin =
                parseDate(
                    data.ultimoLogin
                ),

            createdAt =
                parseDate(
                    data.createdAt
                )
        )
    }

    // REGISTRAR LOG DE LOGIN

    private suspend fun registrarLogLogin(
        usuarioId: String,
        email: String,
        exitoso: Boolean
    ) {

        if (usuarioId.isEmpty()) {
            return
        }

        try {

            val log =
                buildJsonObject {

                    put(
                        "usuario_id",
                        usuarioId
                    )

                    put(
                        "email",
                        email
                    )

                    put(
                        "ip",
                        "0.0.0.0"
                    )

                    put(
                        "user_agent",
                        "Rumbope Android App"
                    )

                    put(
                        "exitoso",
                        exitoso
                    )
                }

            postgrest
                .from("logs_login")
                .insert(log)

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Error registrando log",
                e
            )
        }
    }

    // FECHA ACTUAL

    private fun obtenerFechaActual(): String {

        return SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.US
        ).apply {

            timeZone =
                java.util.TimeZone.getTimeZone("UTC")

        }.format(Date())
    }

    // CONVERTIR FECHA
    // DD/MM/YYYY → YYYY-MM-DD

    private fun convertirFechaParaSupabase(
        fecha: String?
    ): String? {

        if (fecha.isNullOrBlank()) {
            return null
        }

        return try {

            val parser =
                SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.US
                )

            parser.isLenient = false

            val date =
                parser.parse(fecha)

            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).format(date!!)

        } catch (e: Exception) {

            Log.e(
                TAG,
                "No se pudo convertir la fecha"
            )

            null
        }
    }

    // STRING → DATE

    private fun parseDate(
        value: String?
    ): Date? {

        if (value.isNullOrBlank()) {
            return null
        }

        return try {

            SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
                Locale.US
            ).parse(value)

        } catch (_: Exception) {

            try {

                SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX",
                    Locale.US
                ).parse(value)

            } catch (_: Exception) {

                null
            }
        }
    }
}
