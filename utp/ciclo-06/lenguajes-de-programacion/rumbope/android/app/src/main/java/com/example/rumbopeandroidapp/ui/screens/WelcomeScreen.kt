package com.example.rumbopeandroidapp.ui.screens.welcome

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.rumbopeandroidapp.R
import com.example.rumbopeandroidapp.data.repository.AuthRepository
import com.example.rumbopeandroidapp.data.model.User
import com.example.rumbopeandroidapp.ui.theme.welcome.*
import com.example.rumbopeandroidapp.ui.screens.LoginFormActivity
import com.example.rumbopeandroidapp.ui.screens.RegisterFormActivity
import com.example.rumbopeandroidapp.ui.screens.DashboardActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.DashboardConductorActivity
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {}
) {

    val context = LocalContext.current
    val authRepository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    var isVisible by remember {
        mutableStateOf(false)
    }

    var currentUser by remember {
        mutableStateOf<User?>(null)
    }

    var loadingUser by remember {
        mutableStateOf(true)
    }

    // OBTENER USUARIO LOGUEADO

    LaunchedEffect(Unit) {

        isVisible = true

        currentUser =
            authRepository.getCurrentUser()

        loadingUser = false
    }

    // ANIMACIÓN GLOW

    val infiniteTransition =
        rememberInfiniteTransition(
            label = "glowPulse"
        )

    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec =
            infiniteRepeatable(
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
        animationSpec =
            infiniteRepeatable(
                animation = tween(
                    2200,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
        label = "glowAlpha"
    )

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

    WelcomeTheme {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors =
                            listOf(
                                RumbopeNavyDark,
                                RumbopeNavy,
                                RumbopeBlue
                            )
                    )
                )
        ) {

            // DECORACIÓN

            Box(
                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.TopEnd)
                    .offset(
                        x = 90.dp,
                        y = (-90).dp
                    )
                    .background(
                        White08,
                        CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .align(Alignment.BottomStart)
                    .offset(
                        x = (-60).dp,
                        y = 60.dp
                    )
                    .background(
                        White08,
                        CircleShape
                    )
            )

            // CONTENIDO

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.Center
            ) {

                // USUARIO LOGUEADO

                if (!loadingUser && currentUser != null) {

                    val user = currentUser!!

                    Box(
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .scale(glowScale)
                                .graphicsLayer {
                                    alpha = glowAlpha
                                }
                                .background(
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                RumbopeAccentSoft,
                                                Color.Transparent
                                            )
                                    ),
                                    CircleShape
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .background(
                                    WhiteFull,
                                    CircleShape
                                ),
                            contentAlignment =
                                Alignment.Center
                        ) {

                            if (
                                !user.fotoPerfilUrl
                                    .isNullOrBlank()
                            ) {

                                AsyncImage(
                                    model =
                                        user.fotoPerfilUrl,
                                    contentDescription =
                                        "Foto de perfil",
                                    modifier =
                                        Modifier
                                            .size(104.dp)
                                            .background(
                                                WhiteFull,
                                                CircleShape
                                            ),
                                    contentScale =
                                        ContentScale.Crop
                                )

                            } else {

                                Image(
                                    painter =
                                        painterResource(
                                            id = R.drawable.logo
                                        ),
                                    contentDescription =
                                        "Logo Rumbope",
                                    modifier =
                                        Modifier.size(72.dp)
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(28.dp)
                    )

                    AnimatedVisibility(
                        visible = isVisible,
                        enter =
                            fadeIn(
                                tween(
                                    600,
                                    delayMillis = 150
                                )
                            ) +
                                    slideInVertically(
                                        animationSpec =
                                            tween(
                                                600,
                                                delayMillis = 150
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
                                text =
                                    "¡Hola, ${user.nombre}!",
                                style =
                                    MaterialTheme
                                        .typography
                                        .displaySmall,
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
                                    when (
                                        user.rol.uppercase()
                                    ) {
                                        "CONDUCTOR" ->
                                            "Conductor"
                                        else ->
                                            "Cliente"
                                    },
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge,
                                color =
                                    White70,
                                textAlign =
                                    TextAlign.Center
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(56.dp)
                    )

                    AnimatedVisibility(
                        visible = isVisible,
                        enter =
                            fadeIn(
                                tween(
                                    600,
                                    delayMillis = 350
                                )
                            ) +
                                    slideInVertically(
                                        animationSpec =
                                            tween(
                                                600,
                                                delayMillis = 350
                                            ),
                                        initialOffsetY = {
                                            it / 3
                                        }
                                    )
                    ) {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Button(
                                onClick = {

                                    // REDIRECCIÓN SEGÚN ROL

                                    val intent =
                                        if (
                                            currentUser?.rol
                                                ?.trim()
                                                ?.uppercase() == "CONDUCTOR"
                                        ) {

                                            Intent(
                                                context,
                                                DashboardConductorActivity::class.java
                                            )

                                        } else {

                                            Intent(
                                                context,
                                                DashboardActivity::class.java
                                            )
                                        }

                                    context.startActivity(intent)
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                shape =
                                    RoundedCornerShape(
                                        16.dp
                                    ),
                                colors =
                                    ButtonDefaults
                                        .buttonColors(
                                            containerColor =
                                                WhiteFull,
                                            contentColor =
                                                RumbopeNavyDark
                                        ),
                                elevation =
                                    ButtonDefaults
                                        .buttonElevation(
                                            defaultElevation =
                                                6.dp,
                                            pressedElevation =
                                                2.dp
                                        )
                            ) {

                                Text(
                                    text =
                                        "Continuar",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .labelLarge
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            OutlinedButton(
                                onClick = {

                                    scope.launch {

                                        if (authRepository.logout()) {
                                            currentUser = null
                                        } else {
                                            android.widget.Toast.makeText(
                                                context,
                                                "No se pudo cerrar la sesión. Inténtalo nuevamente.",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                shape =
                                    RoundedCornerShape(
                                        16.dp
                                    ),
                                colors =
                                    ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor =
                                                WhiteFull
                                        ),
                                border =
                                    ButtonDefaults
                                        .outlinedButtonBorder
                                        .copy(
                                            brush =
                                                Brush.horizontalGradient(
                                                    colors =
                                                        listOf(
                                                            RumbopeAccent,
                                                            RumbopeAccentSoft
                                                        )
                                                ),
                                            width = 1.5.dp
                                        )
                            ) {

                                Text(
                                    text =
                                        "Cerrar sesión",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .labelLarge
                                )
                            }
                        }
                    }

                } else {

                    // USUARIO NO LOGUEADO

                    Box(
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .scale(glowScale)
                                .graphicsLayer {
                                    alpha = glowAlpha
                                }
                                .background(
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                RumbopeAccentSoft,
                                                Color.Transparent
                                            )
                                    ),
                                    CircleShape
                                )
                        )

                        Box(
                            modifier = Modifier
                                .size(112.dp)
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
                                        id = R.drawable.logo
                                    ),
                                contentDescription =
                                    "Logo Rumbope",
                                modifier =
                                    Modifier.size(72.dp)
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(28.dp)
                    )

                    AnimatedVisibility(
                        visible = isVisible,
                        enter =
                            fadeIn(
                                tween(
                                    600,
                                    delayMillis = 150
                                )
                            ) +
                                    slideInVertically(
                                        animationSpec =
                                            tween(
                                                600,
                                                delayMillis = 150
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
                                text = "Rumbope",
                                style =
                                    MaterialTheme
                                        .typography
                                        .displayLarge,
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
                                    "Viaja con confianza.",
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge,
                                color =
                                    White70,
                                textAlign =
                                    TextAlign.Center
                            )
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(56.dp)
                    )

                    AnimatedVisibility(
                        visible = isVisible,
                        enter =
                            fadeIn(
                                tween(
                                    600,
                                    delayMillis = 350
                                )
                            ) +
                                    slideInVertically(
                                        animationSpec =
                                            tween(
                                                600,
                                                delayMillis = 350
                                            ),
                                        initialOffsetY = {
                                            it / 3
                                        }
                                    )
                    ) {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Button(
                                onClick = {

                                    val intent =
                                        Intent(
                                            context,
                                            LoginFormActivity::class.java
                                        )

                                    context.startActivity(
                                        intent
                                    )
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                shape =
                                    RoundedCornerShape(
                                        16.dp
                                    ),
                                colors =
                                    ButtonDefaults
                                        .buttonColors(
                                            containerColor =
                                                WhiteFull,
                                            contentColor =
                                                RumbopeNavyDark
                                        ),
                                elevation =
                                    ButtonDefaults
                                        .buttonElevation(
                                            defaultElevation =
                                                6.dp,
                                            pressedElevation =
                                                2.dp
                                        )
                            ) {

                                Text(
                                    text =
                                        "Iniciar sesión",
                                    style =
                                        MaterialTheme
                                            .typography
                                            .labelLarge
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(14.dp)
                            )

                            OutlinedButton(
                                onClick = {

                                    val intent =
                                        Intent(
                                            context,
                                            RegisterFormActivity::class.java
                                        )

                                    context.startActivity(
                                        intent
                                    )
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                shape =
                                    RoundedCornerShape(
                                        16.dp
                                    ),
                                colors =
                                    ButtonDefaults
                                        .outlinedButtonColors(
                                            contentColor =
                                                WhiteFull
                                        ),
                                border =
                                    ButtonDefaults
                                        .outlinedButtonBorder
                                        .copy(
                                            brush =
                                                Brush.horizontalGradient(
                                                    colors =
                                                        listOf(
                                                            RumbopeAccent,
                                                            RumbopeAccentSoft
                                                        )
                                                ),
                                            width = 1.5.dp
                                        )
                            ) {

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

            AnimatedVisibility(
                visible = isVisible,
                enter =
                    fadeIn(
                        tween(
                            600,
                            delayMillis = 550
                        )
                    ),
                modifier =
                    Modifier
                        .align(
                            Alignment.BottomCenter
                        )
                        .padding(
                            bottom = 20.dp
                        )
            ) {

                Text(
                    text = "v1.0.0",
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,
                    color = White40
                )
            }
        }
    }
}
