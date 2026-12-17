package com.example.rumbopeandroidapp.ui.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rumbopeandroidapp.R
import com.example.rumbopeandroidapp.data.model.LoginRequest
import com.example.rumbopeandroidapp.data.repository.AuthRepository
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.DashboardConductorActivity
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.jvm.java


// LOGIN ACTIVITY

class LoginFormActivity : ComponentActivity() {

    private val authRepository = AuthRepository()
    private var loginJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            RumbopeAndroidAppTheme {

                LoginFormScreen(

                    onLoginClick = { email, password ->
                        handleLogin(email, password)
                    },

                    onGoogleLoginClick = {

                        Toast.makeText(
                            this,
                            "Google Login - Próximamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    },

                    onForgotPasswordClick = {

                        Toast.makeText(
                            this,
                            "Revisa tu correo para recuperar contraseña",
                            Toast.LENGTH_SHORT
                        ).show()
                    },

                    onRegisterClick = {
                        finish()
                    }
                )
            }
        }
    }


    // LOGIN + REDIRECCIÓN SEGÚN ROL

    private fun handleLogin(
        email: String,
        password: String
    ) {

        if (loginJob?.isActive == true) return

        loginJob = lifecycleScope.launch {

            val result = try {

                authRepository.login(
                    LoginRequest(
                        email = email,
                        password = password
                    )
                )

            } catch (e: Exception) {
                if (e is CancellationException) throw e

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@LoginFormActivity,
                        "No se pudo iniciar sesión. Inténtalo nuevamente.",
                        Toast.LENGTH_LONG
                    ).show()
                }

                return@launch
            }


            withContext(Dispatchers.Main) {

                if (result.success) {

                    val user = result.user


                    // VERIFICAR USUARIO

                    Toast.makeText(
                        this@LoginFormActivity,
                        "Login correcto\nUsuario: ${user?.nombre}",
                        Toast.LENGTH_LONG
                    ).show()


                    // OBTENER Y NORMALIZAR ROL

                    val rol = user?.rol
                        ?.trim()
                        ?.uppercase()


                    // MOSTRAR ROL DETECTADO

                    Toast.makeText(
                        this@LoginFormActivity,
                        "🔎 ROL DETECTADO:\n[$rol]",
                        Toast.LENGTH_LONG
                    ).show()


                    // REDIRECCIÓN POR ROL

                    when (rol) {


                        // CLIENTE

                        "CLIENTE" -> {

                            Toast.makeText(
                                this@LoginFormActivity,
                                "ABRIENDO DASHBOARD CLIENTE",
                                Toast.LENGTH_LONG
                            ).show()


                            val intent = Intent(
                                this@LoginFormActivity,
                                DashboardActivity::class.java
                            )


                            startActivity(intent)


                            // Evita volver al Login
                            finish()
                        }


                        // CONDUCTOR

                        "CONDUCTOR" -> {

                            Toast.makeText(
                                this@LoginFormActivity,
                                "🚗 ABRIENDO DASHBOARD CONDUCTOR",
                                Toast.LENGTH_LONG
                            ).show()


                            val intent = Intent(
                                this@LoginFormActivity,
                                DashboardConductorActivity::class.java
                            )


                            startActivity(intent)


                            // Evita volver al Login
                            finish()
                        }


                        // ROL DESCONOCIDO

                        else -> {

                            Toast.makeText(
                                this@LoginFormActivity,
                                "ROL NO RECONOCIDO\nRol recibido: [$rol]",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }


                } else {

                    Toast.makeText(
                        this@LoginFormActivity,
                        "${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}


// LOGIN SCREEN

@Composable
fun LoginFormScreen(

    onLoginClick: (
        email: String,
        password: String
    ) -> Unit = { _, _ -> },

    onGoogleLoginClick: () -> Unit = {},

    onForgotPasswordClick: () -> Unit = {},

    onRegisterClick: () -> Unit = {},

    isLoading: Boolean = false,

    errorMessage: String? = null

) {

    var isVisible by remember {
        mutableStateOf(false)
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }


    LaunchedEffect(Unit) {
        isVisible = true
    }


    // ANIMACIÓN PRINCIPAL

    val infiniteTransition =
        rememberInfiniteTransition(
            label = "backgroundAnimations"
        )


    // BURBUJA 1

    val bubble1X by infiniteTransition.animateFloat(
        initialValue = -60f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1X"
    )

    val bubble1Y by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1Y"
    )

    val bubble1Scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble1Scale"
    )


    // BURBUJA 2

    val bubble2X by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2X"
    )

    val bubble2Y by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = -40f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2Y"
    )

    val bubble2Scale by infiniteTransition.animateFloat(
        initialValue = 1.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble2Scale"
    )


    // BURBUJA 3

    val bubble3X by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble3X"
    )

    val bubble3Y by infiniteTransition.animateFloat(
        initialValue = 25f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble3Y"
    )

    val bubble3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble3Alpha"
    )


    // BURBUJA 4

    val bubble4X by infiniteTransition.animateFloat(
        initialValue = -70f,
        targetValue = 70f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                7000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble4X"
    )

    val bubble4Y by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                8000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble4Y"
    )


    // BURBUJA 5

    val bubble5X by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -45f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble5X"
    )

    val bubble5Y by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble5Y"
    )

    val bubble5Scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble5Scale"
    )


    // BURBUJA 6

    val bubble6X by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble6X"
    )

    val bubble6Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                6000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble6Y"
    )

    val bubble6Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble6Alpha"
    )


    // BURBUJA 7

    val bubble7X by infiniteTransition.animateFloat(
        initialValue = 25f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble7X"
    )

    val bubble7Y by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble7Y"
    )

    val bubble7Scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble7Scale"
    )


    // BURBUJA 8

    val bubble8X by infiniteTransition.animateFloat(
        initialValue = -80f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                9000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble8X"
    )

    val bubble8Y by infiniteTransition.animateFloat(
        initialValue = 70f,
        targetValue = -70f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                10000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble8Y"
    )


    // BURBUJA 9

    val bubble9X by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble9X"
    )

    val bubble9Y by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble9Y"
    )

    val bubble9Alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble9Alpha"
    )


    // BURBUJA 10

    val bubble10X by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble10X"
    )

    val bubble10Y by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble10Y"
    )

    val bubble10Scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble10Scale"
    )


    // BURBUJA 11

    val bubble11X by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble11X"
    )

    val bubble11Y by infiniteTransition.animateFloat(
        initialValue = -55f,
        targetValue = 55f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                4000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble11Y"
    )

    val bubble11Alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2100,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble11Alpha"
    )


    // BURBUJA 12

    val bubble12X by infiniteTransition.animateFloat(
        initialValue = 55f,
        targetValue = -55f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble12X"
    )

    val bubble12Y by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -45f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble12Y"
    )

    val bubble12Scale by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                3200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble12Scale"
    )


    // GLOW DEL LOGO

    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                2200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )


    // BLOBS DEL FONDO

    val blob1Y by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                6000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1Y"
    )

    val blob1X by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                8000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1X"
    )

    val blob2Y by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                7000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob2Y"
    )

    val blob2X by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                9000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob2X"
    )

    val blob3Y by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                5200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob3Y"
    )

    val blob1Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                6500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1Scale"
    )

    val blob2Scale by infiniteTransition.animateFloat(
        initialValue = 1.05f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                7400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob2Scale"
    )

    val backgroundShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                9000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "backgroundShift"
    )


    // ANIMACIÓN DEL LOGO

    val logoScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            600,
            easing = FastOutSlowInEasing
        ),
        label = "logoAlpha"
    )


    // SHAKE PARA ERRORES

    val shakeOffset = remember {
        Animatable(0f)
    }

    LaunchedEffect(errorMessage) {

        if (errorMessage != null) {

            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {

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


    val isFormValid =
        email.isNotBlank() &&
                password.isNotBlank()


    // INTERFAZ

    WelcomeTheme {

        Box(

            modifier = Modifier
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


            // BURBUJA 1 - ROSA

            Box(

                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.TopStart)
                    .offset(
                        x = (20f + bubble1X).dp,
                        y = (40f + bubble1Y).dp
                    )
                    .scale(bubble1Scale)
                    .graphicsLayer {
                        alpha = 0.50f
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


            // BURBUJA 2 - MORADA

            Box(

                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.BottomEnd)
                    .offset(
                        x = (-60f + bubble2X).dp,
                        y = (-70f + bubble2Y).dp
                    )
                    .scale(bubble2Scale)
                    .graphicsLayer {
                        alpha = 0.45f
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


            // BURBUJA 3 - AMARILLA

            Box(

                modifier = Modifier
                    .size(60.dp)
                    .align(Alignment.Center)
                    .offset(
                        x = (100f + bubble3X).dp,
                        y = (-60f + bubble3Y).dp
                    )
                    .graphicsLayer {
                        alpha = bubble3Alpha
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


            // BURBUJA 4 - VERDE

            Box(

                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.CenterStart)
                    .offset(
                        x = (-40f + bubble4X).dp,
                        y = (30f + bubble4Y).dp
                    )
                    .graphicsLayer {
                        alpha = 0.35f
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


            // BURBUJA 5 - NARANJA

            Box(

                modifier = Modifier
                    .size(75.dp)
                    .align(Alignment.TopEnd)
                    .offset(
                        x = (-80f + bubble5X).dp,
                        y = (60f + bubble5Y).dp
                    )
                    .scale(bubble5Scale)
                    .graphicsLayer {
                        alpha = 0.55f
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


            // BURBUJA 6 - AZUL

            Box(

                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.BottomStart)
                    .offset(
                        x = (60f + bubble6X).dp,
                        y = (-60f + bubble6Y).dp
                    )
                    .graphicsLayer {
                        alpha = bubble6Alpha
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


            // BURBUJA 7 - ROJA

            Box(

                modifier = Modifier
                    .size(55.dp)
                    .align(Alignment.CenterEnd)
                    .offset(
                        x = (-90f + bubble7X).dp,
                        y = (-30f + bubble7Y).dp
                    )
                    .scale(bubble7Scale)
                    .graphicsLayer {
                        alpha = 0.60f
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF4757),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BURBUJA 8 - MORADA CLARA

            Box(

                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.Center)
                    .offset(
                        x = (-60f + bubble8X).dp,
                        y = (100f + bubble8Y).dp
                    )
                    .graphicsLayer {
                        alpha = 0.25f
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFA29BFE),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BURBUJA 9 - CELESTE

            Box(

                modifier = Modifier
                    .size(65.dp)
                    .align(Alignment.TopCenter)
                    .offset(
                        x = (40f + bubble9X).dp,
                        y = (140f + bubble9Y).dp
                    )
                    .graphicsLayer {
                        alpha = bubble9Alpha
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF74B9FF),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BURBUJA 10 - VERDE LIMA

            Box(

                modifier = Modifier
                    .size(70.dp)
                    .align(Alignment.BottomCenter)
                    .offset(
                        x = (50f + bubble10X).dp,
                        y = (-120f + bubble10Y).dp
                    )
                    .scale(bubble10Scale)
                    .graphicsLayer {
                        alpha = 0.45f
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFA8E6CF),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BURBUJA 11 - FUCSIA

            Box(

                modifier = Modifier
                    .size(50.dp)
                    .align(Alignment.TopCenter)
                    .offset(
                        x = (-60f + bubble11X).dp,
                        y = (110f + bubble11Y).dp
                    )
                    .graphicsLayer {
                        alpha = bubble11Alpha
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE056A0),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BURBUJA 12 - TURQUESA

            Box(

                modifier = Modifier
                    .size(85.dp)
                    .align(Alignment.BottomEnd)
                    .offset(
                        x = (-90f + bubble12X).dp,
                        y = (-50f + bubble12Y).dp
                    )
                    .scale(bubble12Scale)
                    .graphicsLayer {
                        alpha = 0.40f
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF1DD1A1),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )


            // BLOBS ORIGINALES

            Box(

                modifier = Modifier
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

                modifier = Modifier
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


            Box(

                modifier = Modifier
                    .size(120.dp)
                    .align(Alignment.CenterEnd)
                    .offset(
                        x = 40.dp,
                        y = blob3Y.dp
                    )
                    .graphicsLayer {
                        alpha = 0.10f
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


            // CONTENIDO PRINCIPAL

            Column(

                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(horizontal = 28.dp)
                    .padding(
                        top = 56.dp,
                        bottom = 24.dp
                    ),

                horizontalAlignment = Alignment.CenterHorizontally

            ) {


                // LOGO

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Box(

                        modifier = Modifier
                            .size(96.dp)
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

                        modifier = Modifier
                            .size(76.dp)
                            .scale(logoScale)
                            .graphicsLayer {
                                alpha = logoAlpha
                            }
                            .background(
                                WhiteFull,
                                CircleShape
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        Image(

                            painter = androidx.compose.ui.res
                                .painterResource(
                                    id = R.drawable.logo
                                ),

                            contentDescription = "Logo Rumbope",

                            modifier = Modifier.size(48.dp)
                        )
                    }
                }


                Spacer(
                    modifier = Modifier.height(20.dp)
                )


                // TITULO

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
                            text = "Bienvenido de nuevo",

                            style =
                                MaterialTheme.typography
                                    .headlineLarge,

                            color = WhiteFull,

                            textAlign =
                                TextAlign.Center
                        )

                        Spacer(
                            modifier = Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Inicia sesión para continuar tu ruta",

                            style =
                                MaterialTheme.typography
                                    .bodyLarge,

                            color = White70,

                            textAlign =
                                TextAlign.Center
                        )
                    }
                }


                Spacer(
                    modifier = Modifier.height(36.dp)
                )


                // TARJETA DEL LOGIN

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

                        modifier = Modifier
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
                                Alignment.Start

                        ) {


                            // EMAIL

                            OutlinedTextField(

                                value = email,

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
                                    OutlinedTextFieldDefaults
                                        .colors(

                                            focusedBorderColor =
                                                RumbopeBlue,

                                            focusedLabelColor =
                                                RumbopeBlue,

                                            cursorColor =
                                                RumbopeBlue
                                        )
                            )


                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )


                            // CONTRASEÑA

                            OutlinedTextField(

                                value = password,

                                onValueChange = {
                                    password = it
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                label = {
                                    Text(
                                        "Contraseña"
                                    )
                                },

                                placeholder = {
                                    Text(
                                        "••••••••"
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
                                                if (passwordVisible)
                                                    Icons.Filled.VisibilityOff
                                                else
                                                    Icons.Filled.Visibility,

                                            contentDescription =
                                                if (passwordVisible)
                                                    "Ocultar contraseña"
                                                else
                                                    "Mostrar contraseña"
                                        )
                                    }
                                },

                                singleLine = true,

                                visualTransformation =
                                    if (passwordVisible)
                                        VisualTransformation.None
                                    else
                                        PasswordVisualTransformation(),

                                keyboardOptions =
                                    KeyboardOptions(
                                        keyboardType =
                                            KeyboardType.Password
                                    ),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    OutlinedTextFieldDefaults
                                        .colors(

                                            focusedBorderColor =
                                                RumbopeBlue,

                                            focusedLabelColor =
                                                RumbopeBlue,

                                            cursorColor =
                                                RumbopeBlue
                                        )
                            )


                            // ERROR

                            AnimatedVisibility(
                                visible =
                                    errorMessage != null
                            ) {

                                Text(

                                    text =
                                        errorMessage ?: "",

                                    style =
                                        MaterialTheme.typography
                                            .bodyMedium,

                                    color =
                                        RumbopeError,

                                    modifier =
                                        Modifier.padding(
                                            top = 10.dp
                                        )
                                )
                            }


                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )


                            // OLVIDASTE CONTRASEÑA

                            TextButton(

                                onClick =
                                    onForgotPasswordClick,

                                modifier =
                                    Modifier.align(
                                        Alignment.End
                                    ),

                                contentPadding =
                                    PaddingValues(0.dp)

                            ) {

                                Text(

                                    text =
                                        "¿Olvidaste tu contraseña?",

                                    style =
                                        MaterialTheme.typography
                                            .bodyMedium,

                                    color =
                                        RumbopeBlue
                                )
                            }


                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )


                            // BOTÓN LOGIN

                            Button(

                                onClick = {

                                    onLoginClick(
                                        email,
                                        password
                                    )
                                },

                                enabled =
                                    isFormValid &&
                                            !isLoading,

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    ButtonDefaults
                                        .buttonColors(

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
                                    ButtonDefaults
                                        .buttonElevation(
                                            defaultElevation = 4.dp,
                                            pressedElevation = 1.dp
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
                                            "Iniciar sesión",

                                        style =
                                            MaterialTheme.typography
                                                .labelLarge
                                    )
                                }
                            }


                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )


                            // GOOGLE

                            OutlinedButton(

                                onClick =
                                    onGoogleLoginClick,

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),

                                shape =
                                    RoundedCornerShape(14.dp),

                                colors =
                                    ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor =
                                                RumbopeNavyDark
                                        ),

                                border =
                                    ButtonDefaults
                                        .outlinedButtonBorder
                                        .copy(

                                            width = 1.5.dp,

                                            brush =
                                                Brush.horizontalGradient(
                                                    colors =
                                                        listOf(
                                                            Color(
                                                                0xFF4285F4
                                                            ),

                                                            Color(
                                                                0xFF34A853
                                                            )
                                                        )
                                                )
                                        )

                            ) {

                                Row(

                                    horizontalArrangement =
                                        Arrangement.Center,

                                    verticalAlignment =
                                        Alignment.CenterVertically

                                ) {

                                    Text(

                                        text = "G",

                                        style =
                                            MaterialTheme.typography
                                                .titleLarge
                                                .copy(

                                                    fontWeight =
                                                        FontWeight.Bold,

                                                    color =
                                                        Color(
                                                            0xFF4285F4
                                                        )
                                                ),

                                        modifier =
                                            Modifier.padding(
                                                end = 8.dp
                                            )
                                    )

                                    Text(

                                        text =
                                            "Iniciar sesión con Google",

                                        style =
                                            MaterialTheme.typography
                                                .labelLarge
                                                .copy(

                                                    fontWeight =
                                                        FontWeight.Medium
                                                )
                                    )
                                }
                            }


                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )


                            // SEPARADOR

                            Row(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.Center,

                                verticalAlignment =
                                    Alignment.CenterVertically

                            ) {

                                HorizontalDivider(

                                    modifier =
                                        Modifier.weight(1f),

                                    color =
                                        Color.LightGray,

                                    thickness =
                                        1.dp
                                )

                                Text(

                                    text = "  o  ",

                                    style =
                                        MaterialTheme.typography
                                            .bodyMedium,

                                    color =
                                        Color.Gray
                                )

                                HorizontalDivider(

                                    modifier =
                                        Modifier.weight(1f),

                                    color =
                                        Color.LightGray,

                                    thickness =
                                        1.dp
                                )
                            }
                        }
                    }
                }


                Spacer(
                    modifier = Modifier.height(24.dp)
                )


                // REGISTRO

                AnimatedVisibility(

                    visible = isVisible,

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
                                "¿No tienes cuenta? ",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium,

                            color =
                                White70
                        )

                        Text(

                            text =
                                "Regístrate",

                            style =
                                MaterialTheme.typography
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
                                        onRegisterClick
                                )
                        )
                    }
                }
            }
        }
    }
}


// PREVIEW

@Preview(
    showBackground = true
)
@Composable
fun PreviewLoginScreen() {

    WelcomeTheme {

        LoginFormScreen()
    }
}


// PREVIEW CON ERROR

@Preview(
    showBackground = true,
    name = "Login - con error"
)
@Composable
fun PreviewLoginScreenError() {

    WelcomeTheme {

        LoginFormScreen(
            errorMessage =
                "Correo o contraseña incorrectos"
        )
    }
}
