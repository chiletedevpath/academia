// RUMBOPE - REGISTER FORM
// Funcionalidad arriba
// Diseño abajo

package com.example.rumbopeandroidapp.ui.screens

// 1. IMPORTS

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.delay

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext

import com.example.rumbopeandroidapp.R
import com.example.rumbopeandroidapp.BuildConfig
import com.example.rumbopeandroidapp.data.model.RegisterRequest
import com.example.rumbopeandroidapp.data.repository.AuthRepository

import com.example.rumbopeandroidapp.ui.theme.welcome.*

import kotlinx.coroutines.launch

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.Calendar

private const val LADO_MAXIMO_FOTO = 1024

internal fun decodificarFotoPerfil(abrir: () -> InputStream?): Bitmap {
    val dimensiones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    abrir()?.use { BitmapFactory.decodeStream(it, null, dimensiones) }
    require(dimensiones.outWidth > 0 && dimensiones.outHeight > 0) { "Imagen inválida" }

    var muestra = 1
    while (maxOf(dimensiones.outWidth, dimensiones.outHeight) / muestra > LADO_MAXIMO_FOTO * 2) {
        muestra *= 2
    }
    val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
    val bitmap = abrir()?.use { BitmapFactory.decodeStream(it, null, opciones) }
        ?: throw IllegalArgumentException("Imagen inválida")
    return limitarFotoPerfil(bitmap)
}

private fun limitarFotoPerfil(bitmap: Bitmap): Bitmap {
    val lado = maxOf(bitmap.width, bitmap.height)
    if (lado <= LADO_MAXIMO_FOTO) return bitmap
    val factor = LADO_MAXIMO_FOTO.toDouble() / lado
    return Bitmap.createScaledBitmap(
        bitmap, (bitmap.width * factor).toInt().coerceAtLeast(1),
        (bitmap.height * factor).toInt().coerceAtLeast(1), true
    )
}


// 2. FUNCIONALIDAD

/**
 * Activity encargada de conectar el formulario
 * con AuthRepository y Supabase.
 */
class RegisterFormActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            var isLoading by remember {
                mutableStateOf(false)
            }

            var errorMessage by remember {
                mutableStateOf<String?>(null)
            }

            RegisterFormScreen(

                isLoading = isLoading,

                errorMessage = if (BuildConfig.RUMBOPE_DEMO) {
                    "El registro no está disponible en la demostración. Usa una cuenta de prueba."
                } else errorMessage,
                registroDisponible = !BuildConfig.RUMBOPE_DEMO,

                // BOTÓN CREAR CUENTA

                onRegisterClick = { data ->

                    errorMessage = null
                    isLoading = true

                    lifecycleScope.launch {

                        try {

                            val request = RegisterRequest(

                                email = data.email.trim(),

                                password = data.password,

                                nombres = data.nombres.trim(),

                                apellidos = data.apellidos.trim(),

                                dni = data.dni.trim(),

                                fechaNacimiento = data.fechaNacimiento,

                                telefono = null,

                                rol = when (data.rol.uppercase()) {

                                    "CONDUCTOR" -> "CONDUCTOR"

                                    else -> "CLIENTE"
                                }
                            )

                            val response =
                                authRepository.registerUser(
                                    request = request,
                                    imagenPerfil = data.imagenPerfil
                                )

                            if (response.success) {

                                isLoading = false

                                // Mostrar mensaje de registro exitoso
                                Toast.makeText(
                                    this@RegisterFormActivity,
                                    "¡Registro exitoso!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                // Mini espera antes de volver al Login
                                delay(1200)

                                finish()

                            } else {



                                isLoading = false

                                errorMessage =
                                    response.message
                                        ?: "No se pudo crear la cuenta."
                            }

                        } catch (e: Exception) {
                            if (e is CancellationException) throw e

                            isLoading = false

                            errorMessage = "No se pudo completar el registro. Inténtalo nuevamente."
                        }
                    }
                },

                // IR AL LOGIN

                onLoginClick = {

                    finish()
                }
            )
        }
    }
}


// DATOS DEL FORMULARIO

data class RegisterFormData(

    val nombres: String,

    val apellidos: String,

    val dni: String,

    val fechaNacimiento: String,

    val email: String,

    val password: String,

    val rol: String,

    val imagenPerfil: ByteArray? = null
)


// 3. DISEÑO

@Composable
fun RegisterFormScreen(

    onRegisterClick: (RegisterFormData) -> Unit = {},

    onLoginClick: () -> Unit = {},

    isLoading: Boolean = false,

    errorMessage: String? = null,
    registroDisponible: Boolean = true

) {

    // ESTADOS

    var isVisible by remember {
        mutableStateOf(false)
    }

    var nombres by remember {
        mutableStateOf("")
    }

    var apellidos by remember {
        mutableStateOf("")
    }

    var dni by remember {
        mutableStateOf("")
    }

    var fechaNacimiento by remember {
        mutableStateOf("")
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    // ROL

    var rolSeleccionado by remember {
        mutableStateOf("CLIENTE")
    }

    // IMAGEN

    var imagenPerfil by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val context = LocalContext.current
    val scopeFoto = rememberCoroutineScope()
    var trabajoFoto by remember { mutableStateOf<Job?>(null) }
    var procesandoFoto by remember { mutableStateOf(false) }
    var errorFoto by remember { mutableStateOf<String?>(null) }
    var bytesFoto by remember { mutableStateOf<ByteArray?>(null) }

    fun prepararFoto(cargar: () -> Bitmap) {
        trabajoFoto?.cancel()
        procesandoFoto = true
        errorFoto = null
        trabajoFoto = scopeFoto.launch {
            try {
                val (bitmap, bytes) = withContext(Dispatchers.IO) {
                    val foto = limitarFotoPerfil(cargar())
                    val contenido = ByteArrayOutputStream().use { salida ->
                        check(foto.compress(Bitmap.CompressFormat.JPEG, 80, salida))
                        salida.toByteArray()
                    }
                    foto to contenido
                }
                imagenPerfil = bitmap
                bytesFoto = bytes
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                errorFoto = "No se pudo leer la foto. Selecciona otra imagen."
            } finally {
                if (coroutineContext[Job]?.isCancelled != true) procesandoFoto = false
            }
        }
    }

    // GALERÍA

    val galleryLauncher =
        rememberLauncherForActivityResult(

            contract = ActivityResultContracts.GetContent()

        ) { uri: Uri? ->

            uri?.let { seleccion ->
                prepararFoto {
                    decodificarFotoPerfil { context.contentResolver.openInputStream(seleccion) }
                }
            }
        }

    // CÁMARA

    val takePictureLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.TakePicturePreview()

        ) { bitmap: Bitmap? ->

            bitmap?.let {

                prepararFoto { it }
            }
        }

    // ANIMACIÓN INICIAL

    LaunchedEffect(Unit) {

        isVisible = true
    }

    // ANIMACIÓN DE FONDO

    val infiniteTransition =
        rememberInfiniteTransition(
            label = "bubbles"
        )

    val bubble1X by infiniteTransition.animateFloat(
        initialValue = -60f,
        targetValue = 60f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    4000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble1X"
    )

    val bubble1Y by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    5000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble1Y"
    )

    val bubble1Scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.4f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    3000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble1Scale"
    )

    val bubble2X by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    4500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble2X"
    )

    val bubble2Y by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = -40f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    5500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble2Y"
    )

    val bubble2Scale by infiniteTransition.animateFloat(
        initialValue = 1.3f,
        targetValue = 0.6f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    3500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble2Scale"
    )

    val bubble3X by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    3000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble3X"
    )

    val bubble3Y by infiniteTransition.animateFloat(
        initialValue = 25f,
        targetValue = -25f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    3500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble3Y"
    )

    val bubble3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    2000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble3Alpha"
    )

    val bubble4X by infiniteTransition.animateFloat(
        initialValue = -70f,
        targetValue = 70f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    7000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble4X"
    )

    val bubble4Y by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    8000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble4Y"
    )

    val bubble5X by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -45f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    4800,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble5X"
    )

    val bubble5Y by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    4200,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble5Y"
    )

    val bubble5Scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    2800,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble5Scale"
    )

    val bubble6X by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    5200,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble6X"
    )

    val bubble6Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    6000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble6Y"
    )

    val bubble6Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    2500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "bubble6Alpha"
    )

    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    2200,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "glowScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    2200,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "glowAlpha"
    )

    val blob1Y by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    6000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob1Y"
    )

    val blob1X by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    8000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob1X"
    )

    val blob2Y by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = -20f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    7000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob2Y"
    )

    val blob2X by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = -14f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    9000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob2X"
    )

    val blob1Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    6500,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob1Scale"
    )

    val blob2Scale by infiniteTransition.animateFloat(
        initialValue = 1.05f,
        targetValue = 0.92f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    7400,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "blob2Scale"
    )

    val backgroundShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                tween(
                    9000,
                    easing = FastOutSlowInEasing
                ),
                RepeatMode.Reverse
            ),
        label = "backgroundShift"
    )

    // LOGO

    val logoScale by animateFloatAsState(
        targetValue =
            if (isVisible) 1f else 0.4f,
        animationSpec =
            spring(
                dampingRatio =
                    Spring.DampingRatioMediumBouncy,
                stiffness =
                    Spring.StiffnessLow
            ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue =
            if (isVisible) 1f else 0f,
        animationSpec =
            tween(
                600,
                easing = FastOutSlowInEasing
            ),
        label = "logoAlpha"
    )

    // SHAKE ERROR

    val shakeOffset =
        remember {
            Animatable(0f)
        }

    LaunchedEffect(errorMessage) {

        if (errorMessage != null) {

            shakeOffset.animateTo(

                targetValue = 0f,

                animationSpec =
                    keyframes {

                        durationMillis = 400

                        0f at 0
                        -12f at 80
                        12f at 160
                        -8f at 240
                        8f at 320
                        0f at 400
                    }
            )
        }
    }

    // VALIDACIÓN PASSWORD

    val hasMinLength =
        password.length >= 12

    val hasUppercase =
        password.any {
            it.isUpperCase()
        }

    val hasLowercase =
        password.any {
            it.isLowerCase()
        }

    val hasSpecialChar =
        password.any {
            !it.isLetterOrDigit()
        }

    val passwordIsStrong =
        hasMinLength &&
                hasUppercase &&
                hasLowercase &&
                hasSpecialChar

    val passwordsMatch =
        confirmPassword.isNotEmpty() &&
                confirmPassword == password

    // FORMULARIO VÁLIDO

    val isFormValid =

        nombres.isNotBlank() &&

                apellidos.isNotBlank() &&

                dni.length == 8 &&

                fechaNacimiento.isNotBlank() &&

                email.isNotBlank() &&
                email.contains("@") &&

                passwordIsStrong &&

                passwordsMatch

    // DATE PICKER

    val calendar =
        remember {
            Calendar.getInstance()
        }

    val datePickerDialog =
        remember {

            DatePickerDialog(

                context,

                { _, year, month, dayOfMonth ->

                    fechaNacimiento =
                        "%02d/%02d/%04d".format(

                            dayOfMonth,

                            month + 1,

                            year
                        )
                },

                calendar.get(Calendar.YEAR) - 18,

                calendar.get(Calendar.MONTH),

                calendar.get(Calendar.DAY_OF_MONTH)

            ).apply {

                datePicker.maxDate =
                    System.currentTimeMillis()
            }
        }

    // BITMAP → BYTE ARRAY

    // UI PRINCIPAL

    WelcomeTheme {

        Box(

            modifier =
                Modifier
                    .fillMaxSize()
                    .background(

                        Brush.verticalGradient(

                            colors = listOf(

                                RumbopeNavyDark,

                                lerp(
                                    RumbopeNavy,
                                    RumbopeBlue,
                                    backgroundShift * 0.3f
                                ),

                                RumbopeBlue
                            )
                        )
                    )
        ) {

            // BURBUJAS

            Box(
                modifier =
                    Modifier
                        .size(100.dp)
                        .align(Alignment.TopStart)
                        .offset(
                            x = (20f + bubble1X).dp,
                            y = (40f + bubble1Y).dp
                        )
                        .scale(bubble1Scale)
                        .graphicsLayer {
                            alpha = 0.35f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFFFF6B9D),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(80.dp)
                        .align(Alignment.BottomEnd)
                        .offset(
                            x = (-60f + bubble2X).dp,
                            y = (-70f + bubble2Y).dp
                        )
                        .scale(bubble2Scale)
                        .graphicsLayer {
                            alpha = 0.32f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFF9B59B6),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(60.dp)
                        .align(Alignment.TopCenter)
                        .offset(
                            x = (100f + bubble3X).dp,
                            y = (60f + bubble3Y).dp
                        )
                        .graphicsLayer {
                            alpha =
                                bubble3Alpha * 0.5f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFFFFD93D),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(120.dp)
                        .align(Alignment.CenterStart)
                        .offset(
                            x = (-40f + bubble4X).dp,
                            y = (30f + bubble4Y).dp
                        )
                        .graphicsLayer {
                            alpha = 0.22f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFF2ECC71),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(75.dp)
                        .align(Alignment.TopEnd)
                        .offset(
                            x = (-80f + bubble5X).dp,
                            y = (60f + bubble5Y).dp
                        )
                        .scale(bubble5Scale)
                        .graphicsLayer {
                            alpha = 0.35f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFFFF9F43),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(90.dp)
                        .align(Alignment.BottomStart)
                        .offset(
                            x = (60f + bubble6X).dp,
                            y = (-60f + bubble6Y).dp
                        )
                        .graphicsLayer {
                            alpha =
                                bubble6Alpha * 0.5f
                        }
                        .background(

                            Brush.radialGradient(

                                colors = listOf(
                                    Color(0xFF54A0FF),
                                    Color.Transparent
                                )
                            ),

                            CircleShape
                        )
            )

            // BLOBS

            Box(
                modifier =
                    Modifier
                        .size(220.dp)
                        .align(Alignment.TopEnd)
                        .offset(
                            x = (80f + blob1X).dp,
                            y = (-80f + blob1Y).dp
                        )
                        .scale(blob1Scale)
                        .background(
                            White08,
                            CircleShape
                        )
            )

            Box(
                modifier =
                    Modifier
                        .size(160.dp)
                        .align(Alignment.BottomStart)
                        .offset(
                            x = (-50f + blob2X).dp,
                            y = (50f + blob2Y).dp
                        )
                        .scale(blob2Scale)
                        .background(
                            White08,
                            CircleShape
                        )
            )

            // CONTENIDO

            Column(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(
                            horizontal = 28.dp
                        )
                        .padding(
                            top = 48.dp,
                            bottom = 24.dp
                        ),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                // LOGO

                Box(
                    contentAlignment =
                        Alignment.Center
                ) {

                    Box(

                        modifier =
                            Modifier
                                .size(84.dp)
                                .scale(glowScale)
                                .graphicsLayer {
                                    alpha = glowAlpha
                                }
                                .background(

                                    Brush.radialGradient(

                                        colors = listOf(
                                            RumbopeAccentSoft,
                                            Color.Transparent
                                        )
                                    ),

                                    CircleShape
                                )
                    )

                    Box(

                        modifier =
                            Modifier
                                .size(66.dp)
                                .scale(logoScale)
                                .graphicsLayer {
                                    alpha = logoAlpha
                                }
                                .background(
                                    WhiteFull,
                                    CircleShape
                                ),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Image(

                            painter =
                                painterResource(
                                    id =
                                        R.drawable.logo
                                ),

                            contentDescription =
                                "Logo Rumbope",

                            modifier =
                                Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )

                // TÍTULO

                AnimatedVisibility(

                    visible = isVisible,

                    enter =
                        fadeIn(
                            tween(
                                600,
                                delayMillis = 100
                            )
                        ) +
                                slideInVertically(

                                    animationSpec =
                                        tween(
                                            600,
                                            delayMillis = 100
                                        ),

                                    initialOffsetY = {
                                        it / 3
                                    }
                                )
                ) {

                    Column(

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(

                            text = "Crea tu cuenta",

                            style =
                                MaterialTheme.typography.headlineLarge,

                            color =
                                WhiteFull,

                            textAlign =
                                TextAlign.Center
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(

                            text =
                                "Regístrate para empezar a usar Rumbope",

                            style =
                                MaterialTheme.typography.bodyLarge,

                            color =
                                White70,

                            textAlign =
                                TextAlign.Center
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )

                // TARJETA

                AnimatedVisibility(

                    visible = isVisible,

                    enter =
                        fadeIn(
                            tween(
                                600,
                                delayMillis = 250
                            )
                        ) +
                                slideInVertically(

                                    animationSpec =
                                        tween(
                                            600,
                                            delayMillis = 250
                                        ),

                                    initialOffsetY = {
                                        it / 3
                                    }
                                )
                ) {

                    Card(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationX =
                                        shakeOffset.value
                                },

                        shape =
                            RoundedCornerShape(24.dp),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    WhiteFull
                            ),

                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 12.dp
                            )
                    ) {

                        Column(

                            modifier =
                                Modifier.padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            // FOTO

                            Column(

                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Text(

                                    text =
                                        "Foto de perfil",

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    color =
                                        RumbopeNavyDark,

                                    modifier =
                                        Modifier.padding(
                                            bottom = 8.dp
                                        )
                                )

                                Box(

                                    modifier =
                                        Modifier
                                            .size(100.dp)
                                            .clip(CircleShape)
                                            .border(
                                                2.dp,
                                                RumbopeBlue,
                                                CircleShape
                                            )
                                            .clickable {

                                                galleryLauncher
                                                    .launch("image/*")
                                            },

                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    if (imagenPerfil != null) {

                                        Image(

                                            bitmap =
                                                imagenPerfil!!
                                                    .asImageBitmap(),

                                            contentDescription =
                                                "Foto de perfil",

                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .clip(
                                                        CircleShape
                                                    )
                                        )

                                    } else {

                                        Column(

                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {

                                            Icon(

                                                imageVector =
                                                    Icons.Filled.Person,

                                                contentDescription =
                                                    "Agregar foto",

                                                modifier =
                                                    Modifier.size(
                                                        48.dp
                                                    ),

                                                tint =
                                                    Color.Gray
                                            )

                                            Text(

                                                text =
                                                    "Agregar foto",

                                                fontSize =
                                                    10.sp,

                                                color =
                                                    Color.Gray
                                            )
                                        }
                                    }
                                }

                                Row(

                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp),

                                    modifier =
                                        Modifier.padding(
                                            top = 8.dp
                                        )
                                ) {

                                    TextButton(

                                        onClick = {
                                            galleryLauncher
                                                .launch("image/*")
                                        },

                                        modifier =
                                            Modifier.height(36.dp)
                                    ) {

                                        Icon(
                                            Icons.Filled.PhotoLibrary,
                                            contentDescription =
                                                "Galería",
                                            modifier =
                                                Modifier.size(16.dp)
                                        )

                                        Spacer(
                                            modifier =
                                                Modifier.width(4.dp)
                                        )

                                        Text(
                                            "Galería",
                                            fontSize = 12.sp
                                        )
                                    }

                                    TextButton(

                                        onClick = {
                                            takePictureLauncher
                                                .launch(null)
                                        },

                                        modifier =
                                            Modifier.height(36.dp)
                                    ) {

                                        Icon(
                                            Icons.Filled.CameraAlt,
                                            contentDescription =
                                                "Cámara",
                                            modifier =
                                                Modifier.size(16.dp)
                                        )

                                        Spacer(
                                            modifier =
                                                Modifier.width(4.dp)
                                        )

                                        Text(
                                            "Cámara",
                                            fontSize = 12.sp
                                        )
                                    }

                                    if (imagenPerfil != null) {

                                        TextButton(

                                            onClick = {

                                                imagenPerfil = null
                                                trabajoFoto?.cancel()
                                                procesandoFoto = false
                                                bytesFoto = null
                                                errorFoto = null
                                            },

                                            modifier =
                                                Modifier.height(36.dp)
                                        ) {

                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription =
                                                    "Eliminar",
                                                modifier =
                                                    Modifier.size(16.dp),
                                                tint =
                                                    RumbopeError
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.width(4.dp)
                                            )

                                            Text(
                                                "Eliminar",
                                                fontSize = 12.sp,
                                                color =
                                                    RumbopeError
                                            )
                                        }
                                    }
                                }

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                HorizontalDivider()

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )
                            }

                            // ROL

                            Column(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalAlignment =
                                    Alignment.Start
                            ) {

                                Text(

                                    text =
                                        "Tipo de cuenta",

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    color =
                                        RumbopeNavyDark,

                                    modifier =
                                        Modifier.padding(
                                            bottom = 8.dp
                                        )
                                )

                                Row(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    // CLIENTE

                                    Card(

                                        modifier =
                                            Modifier
                                                .weight(1f)
                                                .clickable {

                                                    rolSeleccionado =
                                                        "CLIENTE"
                                                },

                                        shape =
                                            RoundedCornerShape(12.dp),

                                        colors =
                                            CardDefaults.cardColors(

                                                containerColor =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CLIENTE"
                                                    ) {

                                                        RumbopeBlue.copy(
                                                            alpha = 0.15f
                                                        )

                                                    } else {

                                                        Color.White
                                                    }
                                            ),

                                        border =

                                            if (
                                                rolSeleccionado ==
                                                "CLIENTE"
                                            ) {

                                                CardDefaults
                                                    .outlinedCardBorder()
                                                    .copy(

                                                        brush =
                                                            Brush.horizontalGradient(

                                                                colors =
                                                                    listOf(
                                                                        RumbopeBlue,
                                                                        RumbopeAccentSoft
                                                                    )
                                                            ),

                                                        width = 2.dp
                                                    )

                                            } else {

                                                CardDefaults
                                                    .outlinedCardBorder()
                                            }
                                    ) {

                                        Column(

                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),

                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {

                                            Icon(

                                                Icons.Filled.Person,

                                                contentDescription =
                                                    "Cliente",

                                                modifier =
                                                    Modifier.size(32.dp),

                                                tint =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CLIENTE"
                                                    ) {

                                                        RumbopeBlue

                                                    } else {

                                                        Color.Gray
                                                    }
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.height(4.dp)
                                            )

                                            Text(

                                                text =
                                                    "Cliente",

                                                fontWeight =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CLIENTE"
                                                    ) {

                                                        FontWeight.Bold

                                                    } else {

                                                        FontWeight.Normal
                                                    },

                                                color =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CLIENTE"
                                                    ) {

                                                        RumbopeBlue

                                                    } else {

                                                        Color.Gray
                                                    }
                                            )

                                            Text(

                                                text =
                                                    "Solicitar viajes",

                                                fontSize =
                                                    10.sp,

                                                color =
                                                    Color.Gray
                                            )
                                        }
                                    }

                                    // CONDUCTOR

                                    Card(

                                        modifier =
                                            Modifier
                                                .weight(1f)
                                                .clickable {

                                                    rolSeleccionado =
                                                        "CONDUCTOR"
                                                },

                                        shape =
                                            RoundedCornerShape(12.dp),

                                        colors =
                                            CardDefaults.cardColors(

                                                containerColor =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CONDUCTOR"
                                                    ) {

                                                        RumbopeAccentSoft.copy(
                                                            alpha = 0.15f
                                                        )

                                                    } else {

                                                        Color.White
                                                    }
                                            ),

                                        border =

                                            if (
                                                rolSeleccionado ==
                                                "CONDUCTOR"
                                            ) {

                                                CardDefaults
                                                    .outlinedCardBorder()
                                                    .copy(

                                                        brush =
                                                            Brush.horizontalGradient(

                                                                colors =
                                                                    listOf(
                                                                        RumbopeAccent,
                                                                        RumbopeAccentSoft
                                                                    )
                                                            ),

                                                        width = 2.dp
                                                    )

                                            } else {

                                                CardDefaults
                                                    .outlinedCardBorder()
                                            }
                                    ) {

                                        Column(

                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),

                                            horizontalAlignment =
                                                Alignment.CenterHorizontally
                                        ) {

                                            Icon(

                                                Icons.Filled.DirectionsCar,

                                                contentDescription =
                                                    "Conductor",

                                                modifier =
                                                    Modifier.size(32.dp),

                                                tint =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CONDUCTOR"
                                                    ) {

                                                        RumbopeAccent

                                                    } else {

                                                        Color.Gray
                                                    }
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.height(4.dp)
                                            )

                                            Text(

                                                text =
                                                    "Conductor",

                                                fontWeight =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CONDUCTOR"
                                                    ) {

                                                        FontWeight.Bold

                                                    } else {

                                                        FontWeight.Normal
                                                    },

                                                color =

                                                    if (
                                                        rolSeleccionado ==
                                                        "CONDUCTOR"
                                                    ) {

                                                        RumbopeAccent

                                                    } else {

                                                        Color.Gray
                                                    }
                                            )

                                            Text(

                                                text =
                                                    "Recibir solicitudes",

                                                fontSize =
                                                    10.sp,

                                                color =
                                                    Color.Gray
                                            )
                                        }
                                    }
                                }

                                // INFORMACIÓN ROL

                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )

                                Card(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    colors =
                                        CardDefaults.cardColors(

                                            containerColor =

                                                if (
                                                    rolSeleccionado ==
                                                    "CONDUCTOR"
                                                ) {

                                                    Color(0xFFFFF3E0)

                                                } else {

                                                    Color(0xFFE3F2FD)
                                                }
                                        ),

                                    shape =
                                        RoundedCornerShape(8.dp)
                                ) {

                                    Text(

                                        text =

                                            if (
                                                rolSeleccionado ==
                                                "CONDUCTOR"
                                            ) {

                                                "🚗 Como conductor, podrás recibir solicitudes de viaje y ganar dinero. Deberás subir documentos para verificación."

                                            } else {

                                                "Como cliente, podrás solicitar viajes, calificar conductores y gestionar tus viajes."
                                            },

                                        fontSize =
                                            11.sp,

                                        color =

                                            if (
                                                rolSeleccionado ==
                                                "CONDUCTOR"
                                            ) {

                                                Color(0xFFE65100)

                                            } else {

                                                Color(0xFF0D47A1)
                                            },

                                        modifier =
                                            Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            HorizontalDivider()

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            // NOMBRES

                            OutlinedTextField(

                                value =
                                    nombres,

                                onValueChange = {
                                    nombres = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text("Nombres")
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription =
                                            null
                                    )
                                },

                                singleLine = true,

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // APELLIDOS

                            OutlinedTextField(

                                value =
                                    apellidos,

                                onValueChange = {
                                    apellidos = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text("Apellidos")
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription =
                                            null
                                    )
                                },

                                singleLine = true,

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // DNI

                            OutlinedTextField(

                                value =
                                    dni,

                                onValueChange = { newValue ->

                                    if (
                                        newValue.length <= 8 &&
                                        newValue.all {
                                            it.isDigit()
                                        }
                                    ) {

                                        dni = newValue
                                    }
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text("DNI")
                                },

                                placeholder = {
                                    Text("8 dígitos")
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Badge,
                                        contentDescription =
                                            null
                                    )
                                },

                                singleLine = true,

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Number
                                    ),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // FECHA NACIMIENTO

                            OutlinedTextField(

                                value =
                                    fechaNacimiento,

                                onValueChange = {},

                                readOnly = true,

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {

                                            datePickerDialog.show()
                                        },

                                label = {
                                    Text(
                                        "Fecha de nacimiento"
                                    )
                                },

                                placeholder = {
                                    Text(
                                        "DD/MM/AAAA"
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Cake,
                                        contentDescription =
                                            null
                                    )
                                },

                                singleLine = true,

                                enabled = false,

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        disabledBorderColor =
                                            MaterialTheme
                                                .colorScheme
                                                .outline,

                                        disabledLabelColor =
                                            MaterialTheme
                                                .colorScheme
                                                .onSurfaceVariant,

                                        disabledTextColor =
                                            RumbopeOnSurface,

                                        disabledLeadingIconColor =
                                            RumbopeOnSurfaceMuted,

                                        disabledPlaceholderColor =
                                            RumbopeOnSurfaceMuted
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // EMAIL

                            OutlinedTextField(

                                value =
                                    email,

                                onValueChange = {
                                    email = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text(
                                        "Correo electrónico"
                                    )
                                },

                                placeholder = {
                                    Text(
                                        "tucorreo@ejemplo.com"
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Email,
                                        contentDescription =
                                            null
                                    )
                                },

                                singleLine = true,

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Email
                                    ),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // PASSWORD

                            OutlinedTextField(

                                value =
                                    password,

                                onValueChange = {

                                    password = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text("Contraseña")
                                },

                                placeholder = {
                                    Text(
                                        "••••••••••••"
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription =
                                            null
                                    )
                                },

                                trailingIcon = {

                                    IconButton(

                                        onClick = {

                                            passwordVisible =
                                                !passwordVisible
                                        }
                                    ) {

                                        Icon(

                                            imageVector =

                                                if (
                                                    passwordVisible
                                                ) {

                                                    Icons.Filled.VisibilityOff

                                                } else {

                                                    Icons.Filled.Visibility
                                                },

                                            contentDescription =

                                                if (
                                                    passwordVisible
                                                ) {

                                                    "Ocultar contraseña"

                                                } else {

                                                    "Mostrar contraseña"
                                                }
                                        )
                                    }
                                },

                                singleLine = true,

                                visualTransformation =

                                    if (
                                        passwordVisible
                                    ) {

                                        VisualTransformation.None

                                    } else {

                                        PasswordVisualTransformation()
                                    },

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Password
                                    ),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue
                                    )
                            )

                            // REQUISITOS

                            Column(

                                modifier =
                                    Modifier.padding(
                                        top = 10.dp,
                                        start = 4.dp
                                    )
                            ) {

                                PasswordRequirementRow(
                                    "Mínimo 12 caracteres",
                                    hasMinLength
                                )

                                PasswordRequirementRow(
                                    "Al menos una mayúscula",
                                    hasUppercase
                                )

                                PasswordRequirementRow(
                                    "Al menos una minúscula",
                                    hasLowercase
                                )

                                PasswordRequirementRow(
                                    "Un símbolo especial (!@#$%...)",
                                    hasSpecialChar
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            // CONFIRMAR PASSWORD

                            OutlinedTextField(

                                value =
                                    confirmPassword,

                                onValueChange = {
                                    confirmPassword = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text(
                                        "Confirmar contraseña"
                                    )
                                },

                                placeholder = {
                                    Text(
                                        "••••••••••••"
                                    )
                                },

                                leadingIcon = {

                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription =
                                            null
                                    )
                                },

                                trailingIcon = {

                                    IconButton(

                                        onClick = {

                                            confirmPasswordVisible =
                                                !confirmPasswordVisible
                                        }
                                    ) {

                                        Icon(

                                            imageVector =

                                                if (
                                                    confirmPasswordVisible
                                                ) {

                                                    Icons.Filled.VisibilityOff

                                                } else {

                                                    Icons.Filled.Visibility
                                                },

                                            contentDescription =

                                                if (
                                                    confirmPasswordVisible
                                                ) {

                                                    "Ocultar contraseña"

                                                } else {

                                                    "Mostrar contraseña"
                                                }
                                        )
                                    }
                                },

                                singleLine = true,

                                isError =

                                    confirmPassword.isNotEmpty() &&
                                            !passwordsMatch,

                                visualTransformation =

                                    if (
                                        confirmPasswordVisible
                                    ) {

                                        VisualTransformation.None

                                    } else {

                                        PasswordVisualTransformation()
                                    },

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Password
                                    ),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults.colors(

                                        focusedBorderColor =
                                            RumbopeBlue,

                                        focusedLabelColor =
                                            RumbopeBlue,

                                        cursorColor =
                                            RumbopeBlue,

                                        errorBorderColor =
                                            RumbopeError,

                                        errorLabelColor =
                                            RumbopeError
                                    )
                            )

                            // ERROR PASSWORD

                            AnimatedVisibility(

                                visible =
                                    confirmPassword.isNotEmpty() &&
                                            !passwordsMatch
                            ) {

                                Text(

                                    text =
                                        "Las contraseñas no coinciden",

                                    style =
                                        MaterialTheme.typography.bodyMedium,

                                    color =
                                        RumbopeError,

                                    modifier =
                                        Modifier.padding(
                                            top = 6.dp,
                                            start = 4.dp
                                        )
                                )
                            }

                            // ERROR BACKEND

                            AnimatedVisibility(

                                visible =
                                    errorFoto != null || errorMessage != null
                            ) {

                                Text(

                                    text =
                                        errorFoto ?: errorMessage.orEmpty(),

                                    style =
                                        MaterialTheme.typography.bodyMedium,

                                    color =
                                        RumbopeError,

                                    modifier =
                                        Modifier.padding(
                                            top = 10.dp
                                        )
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(18.dp)
                            )

                            // BOTÓN CREAR CUENTA

                            Button(

                                onClick = {

                                    onRegisterClick(

                                        RegisterFormData(

                                            nombres =
                                                nombres,

                                            apellidos =
                                                apellidos,

                                            dni =
                                                dni,

                                            fechaNacimiento =
                                                fechaNacimiento,

                                            email =
                                                email,

                                            password =
                                                password,

                                            rol =
                                                rolSeleccionado,

                                            imagenPerfil =
                                                bytesFoto
                                        )
                                    )
                                },

                                enabled =
                                    isFormValid &&
                                            !isLoading && !procesandoFoto && registroDisponible,

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    ButtonDefaults.buttonColors(

                                        containerColor =
                                            RumbopeBlue,

                                        contentColor =
                                            WhiteFull,

                                        disabledContainerColor =
                                            RumbopeBlue.copy(
                                                alpha = 0.4f
                                            ),

                                        disabledContentColor =
                                            WhiteFull.copy(
                                                alpha = 0.7f
                                            )
                                    ),

                                elevation =
                                    ButtonDefaults.buttonElevation(

                                        defaultElevation =
                                            4.dp,

                                        pressedElevation =
                                            1.dp
                                    )
                            ) {

                                if (isLoading) {

                                    CircularProgressIndicator(

                                        modifier =
                                            Modifier.size(22.dp),

                                        color =
                                            WhiteFull,

                                        strokeWidth =
                                            2.5.dp
                                    )

                                } else {

                                    Text(

                                        text =
                                            "Crear cuenta",

                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                // LOGIN

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )

                AnimatedVisibility(

                    visible =
                        isVisible,

                    enter =
                        fadeIn(
                            tween(
                                600,
                                delayMillis = 400
                            )
                        )
                ) {

                    Row(

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(

                            text =
                                "¿Ya tienes cuenta? ",

                            style =
                                MaterialTheme.typography.bodyMedium,

                            color =
                                White70
                        )

                        Text(

                            text =
                                "Inicia sesión",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                                    .copy(
                                        fontWeight =
                                            FontWeight.SemiBold
                                    ),

                            color =
                                RumbopeAccentSoft,

                            modifier =
                                Modifier.clickable(
                                    onClick =
                                        onLoginClick
                                )
                        )
                    }
                }
            }
        }
    }
}


// 4. COMPONENTE PASSWORD

@Composable
private fun PasswordRequirementRow(

    text: String,

    isMet: Boolean

) {

    val color by animateColorAsState(

        targetValue =

            if (isMet) {

                RumbopeSuccess

            } else {

                RumbopeError
            },

        animationSpec =
            tween(300),

        label =
            "requirementColor"
    )

    Row(

        verticalAlignment =
            Alignment.CenterVertically,

        modifier =
            Modifier.padding(
                vertical = 2.dp
            )
    ) {

        Icon(

            imageVector =

                if (isMet) {

                    Icons.Filled.Check

                } else {

                    Icons.Filled.Close
                },

            contentDescription =
                null,

            tint =
                color,

            modifier =
                Modifier.size(16.dp)
        )

        Spacer(
            modifier =
                Modifier.width(6.dp)
        )

        Text(

            text =
                text,

            fontSize =
                12.sp,

            color =
                color
        )
    }
}


// 5. PREVIEWS

@Preview(
    showBackground = true
)
@Composable
fun PreviewRegisterScreen() {

    RegisterFormScreen()
}


@Preview(
    showBackground = true,
    name = "Registro - con error"
)
@Composable
fun PreviewRegisterScreenError() {

    RegisterFormScreen(

        errorMessage =
            "El DNI ingresado ya está registrado"
    )
}
