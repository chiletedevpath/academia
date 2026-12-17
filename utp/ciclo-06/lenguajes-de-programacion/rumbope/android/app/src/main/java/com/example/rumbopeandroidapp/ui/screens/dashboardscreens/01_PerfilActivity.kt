package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.screens.decodificarFotoPerfil
import com.example.rumbopeandroidapp.ui.theme.welcome.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class PerfilActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {
                PerfilScreen(
                    onBack = {
                        finish()
                    }
                )
            }
        }
    }
}


@Composable
fun PerfilScreen(
    onBack: () -> Unit
) {

    val context = LocalContext.current

    // DATOS TEMPORALES

    var nombre by remember {
        mutableStateOf("Jhonatan")
    }

    var apellido by remember {
        mutableStateOf("Vargas Cutimbo")
    }

    val dni = "********"
    val fechaNacimiento = "No disponible"
    val correo = "correo@ejemplo.com"
    val telefono = "No registrado"

    var rol by remember {
        mutableStateOf("CLIENTE")
    }

    val estadoActivo = true
    val emailVerificado = true
    val rolVerificado = false
    val calificacion = 0.0

    // ESTADO DE EDICIÓN

    var modoEdicion by remember {
        mutableStateOf(false)
    }

    var nombreOriginal by remember {
        mutableStateOf(nombre)
    }

    var apellidoOriginal by remember {
        mutableStateOf(apellido)
    }

    var rolOriginal by remember {
        mutableStateOf(rol)
    }

    var imagenPerfil by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var imagenOriginal by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val scopeFoto = rememberCoroutineScope()
    var trabajoFoto by remember { mutableStateOf<Job?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {

            trabajoFoto?.cancel()
            trabajoFoto = scopeFoto.launch {
                try {
                    imagenPerfil = withContext(Dispatchers.IO) {
                        decodificarFotoPerfil { context.contentResolver.openInputStream(uri) }
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Toast.makeText(context, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ANIMACIONES DEL FONDO
    // MISMO ESTILO DEL LOGIN

    val infiniteTransition =
        rememberInfiniteTransition(
            label = "perfil_bubbles"
        )

    val backgroundShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(
                9000,
                easing = FastOutSlowInEasing
            ),
            RepeatMode.Reverse
        ),
        label = "backgroundShift"
    )

    val bubble1X by infiniteTransition.animateFloat(
        initialValue = -60f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            tween(4000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble1X"
    )

    val bubble1Y by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            tween(5000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble1Y"
    )

    val bubble1Scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            tween(3000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble1Scale"
    )

    val bubble2X by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            tween(4500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble2X"
    )

    val bubble2Y by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = -40f,
        animationSpec = infiniteRepeatable(
            tween(5500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble2Y"
    )

    val bubble2Scale by infiniteTransition.animateFloat(
        initialValue = 1.3f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            tween(3500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble2Scale"
    )

    val bubble3X by infiniteTransition.animateFloat(
        initialValue = -35f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            tween(3000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble3X"
    )

    val bubble3Y by infiniteTransition.animateFloat(
        initialValue = 25f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            tween(3500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble3Y"
    )

    val bubble3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble3Alpha"
    )

    val bubble4X by infiniteTransition.animateFloat(
        initialValue = -70f,
        targetValue = 70f,
        animationSpec = infiniteRepeatable(
            tween(7000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble4X"
    )

    val bubble4Y by infiniteTransition.animateFloat(
        initialValue = 50f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            tween(8000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble4Y"
    )

    val bubble5X by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -45f,
        animationSpec = infiniteRepeatable(
            tween(4800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble5X"
    )

    val bubble5Y by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            tween(4200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble5Y"
    )

    val bubble5Scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble5Scale"
    )

    val bubble6X by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            tween(5200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble6X"
    )

    val bubble6Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            tween(6000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble6Y"
    )

    val bubble6Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            tween(2500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble6Alpha"
    )

    val bubble7X by infiniteTransition.animateFloat(
        initialValue = 25f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            tween(2500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble7X"
    )

    val bubble7Y by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble7Y"
    )

    val bubble7Scale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble7Scale"
    )

    val bubble8X by infiniteTransition.animateFloat(
        initialValue = -80f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            tween(9000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble8X"
    )

    val bubble8Y by infiniteTransition.animateFloat(
        initialValue = 70f,
        targetValue = -70f,
        animationSpec = infiniteRepeatable(
            tween(10000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble8Y"
    )

    val bubble9X by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            tween(3800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble9X"
    )

    val bubble9Y by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            tween(3200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble9Y"
    )

    val bubble9Alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble9Alpha"
    )

    val bubble10X by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            tween(4600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble10X"
    )

    val bubble10Y by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            tween(5000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble10Y"
    )

    val bubble10Scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            tween(3000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble10Scale"
    )

    val bubble11X by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            tween(3500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble11X"
    )

    val bubble11Y by infiniteTransition.animateFloat(
        initialValue = -55f,
        targetValue = 55f,
        animationSpec = infiniteRepeatable(
            tween(4000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble11Y"
    )

    val bubble11Alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            tween(2100, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble11Alpha"
    )

    val bubble12X by infiniteTransition.animateFloat(
        initialValue = 55f,
        targetValue = -55f,
        animationSpec = infiniteRepeatable(
            tween(5000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble12X"
    )

    val bubble12Y by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -45f,
        animationSpec = infiniteRepeatable(
            tween(5500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble12Y"
    )

    val bubble12Scale by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            tween(3200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bubble12Scale"
    )

    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "glowScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            tween(2200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val blob1Y by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            tween(6000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob1Y"
    )

    val blob1X by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            tween(8000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob1X"
    )

    val blob2Y by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            tween(7000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob2Y"
    )

    val blob2X by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(
            tween(9000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob2X"
    )

    val blob3Y by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            tween(5200, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob3Y"
    )

    val blob1Scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            tween(6500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob1Scale"
    )

    val blob2Scale by infiniteTransition.animateFloat(
        initialValue = 1.05f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            tween(7400, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "blob2Scale"
    )

    // FONDO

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

        // BURBUJAS

        PerfilBubble(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.TopStart)
                .offset(
                    x = (20f + bubble1X).dp,
                    y = (40f + bubble1Y).dp
                )
                .scale(bubble1Scale),
            color = Color(0xFFFF6B9D),
            alpha = 0.50f
        )

        PerfilBubble(
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.BottomEnd)
                .offset(
                    x = (-60f + bubble2X).dp,
                    y = (-70f + bubble2Y).dp
                )
                .scale(bubble2Scale),
            color = Color(0xFF9B59B6),
            alpha = 0.45f
        )

        PerfilBubble(
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.Center)
                .offset(
                    x = (100f + bubble3X).dp,
                    y = (-60f + bubble3Y).dp
                ),
            color = Color(0xFFFFD93D),
            alpha = bubble3Alpha
        )

        PerfilBubble(
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterStart)
                .offset(
                    x = (-40f + bubble4X).dp,
                    y = (30f + bubble4Y).dp
                ),
            color = Color(0xFF2ECC71),
            alpha = 0.35f
        )

        PerfilBubble(
            modifier = Modifier
                .size(75.dp)
                .align(Alignment.TopEnd)
                .offset(
                    x = (-80f + bubble5X).dp,
                    y = (60f + bubble5Y).dp
                )
                .scale(bubble5Scale),
            color = Color(0xFFFF9F43),
            alpha = 0.55f
        )

        PerfilBubble(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.BottomStart)
                .offset(
                    x = (60f + bubble6X).dp,
                    y = (-60f + bubble6Y).dp
                ),
            color = Color(0xFF54A0FF),
            alpha = bubble6Alpha
        )

        PerfilBubble(
            modifier = Modifier
                .size(55.dp)
                .align(Alignment.CenterEnd)
                .offset(
                    x = (-90f + bubble7X).dp,
                    y = (-30f + bubble7Y).dp
                )
                .scale(bubble7Scale),
            color = Color(0xFFFF4757),
            alpha = 0.60f
        )

        PerfilBubble(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.Center)
                .offset(
                    x = (-60f + bubble8X).dp,
                    y = (100f + bubble8Y).dp
                ),
            color = Color(0xFFA29BFE),
            alpha = 0.25f
        )

        PerfilBubble(
            modifier = Modifier
                .size(65.dp)
                .align(Alignment.TopCenter)
                .offset(
                    x = (40f + bubble9X).dp,
                    y = (140f + bubble9Y).dp
                ),
            color = Color(0xFF74B9FF),
            alpha = bubble9Alpha
        )

        PerfilBubble(
            modifier = Modifier
                .size(70.dp)
                .align(Alignment.BottomCenter)
                .offset(
                    x = (50f + bubble10X).dp,
                    y = (-120f + bubble10Y).dp
                )
                .scale(bubble10Scale),
            color = Color(0xFFA8E6CF),
            alpha = 0.45f
        )

        PerfilBubble(
            modifier = Modifier
                .size(50.dp)
                .align(Alignment.TopCenter)
                .offset(
                    x = (-60f + bubble11X).dp,
                    y = (110f + bubble11Y).dp
                ),
            color = Color(0xFFE056A0),
            alpha = bubble11Alpha
        )

        PerfilBubble(
            modifier = Modifier
                .size(85.dp)
                .align(Alignment.BottomEnd)
                .offset(
                    x = (-90f + bubble12X).dp,
                    y = (-50f + bubble12Y).dp
                )
                .scale(bubble12Scale),
            color = Color(0xFF1DD1A1),
            alpha = 0.40f
        )

        // BLOBS DEL LOGIN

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

        // CONTENIDO

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 22.dp,
                    vertical = 30.dp
                )
        ) {

            // CABECERA

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBack
                ) {

                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = WhiteFull
                    )
                }

                Text(
                    text = "Mi perfil",
                    color = WhiteFull,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (!modoEdicion) {

                    IconButton(
                        onClick = {

                            nombreOriginal = nombre
                            apellidoOriginal = apellido
                            rolOriginal = rol
                            imagenOriginal = imagenPerfil

                            modoEdicion = true
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = WhiteFull
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // TARJETA PRINCIPAL

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = WhiteFull
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 10.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp)
                ) {

                    // FOTO

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            contentAlignment = Alignment.BottomEnd
                        ) {

                            if (imagenPerfil != null) {

                                Image(
                                    bitmap = imagenPerfil!!.asImageBitmap(),
                                    contentDescription = "Foto de perfil",
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .border(
                                            4.dp,
                                            RumbopeBlue,
                                            CircleShape
                                        )
                                )

                            } else {

                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(
                                            RumbopeBlue
                                        )
                                        .border(
                                            4.dp,
                                            RumbopeAccentSoft,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        text = (
                                                nombre.take(1) +
                                                        apellido.take(1)
                                                ).uppercase(),
                                        color = WhiteFull,
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (modoEdicion) {

                                SmallFloatingActionButton(
                                    onClick = {
                                        imagePicker.launch("image/*")
                                    },
                                    containerColor = RumbopeBlue,
                                    contentColor = WhiteFull
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Cambiar foto"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "$nombre $apellido",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = RumbopeNavyDark
                    )

                    Text(
                        text = if (rol == "CONDUCTOR") {
                            "Conductor"
                        } else {
                            "Cliente"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    // DATOS PERSONALES

                    PerfilTitle(
                        text = "Datos personales"
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    PerfilEditableField(
                        label = "Nombres",
                        value = nombre,
                        enabled = modoEdicion,
                        onValueChange = {
                            nombre = it
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    PerfilEditableField(
                        label = "Apellidos",
                        value = apellido,
                        enabled = modoEdicion,
                        onValueChange = {
                            apellido = it
                        }
                    )

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    // ROL

                    PerfilTitle(
                        text = "Tipo de usuario"
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        PerfilRoleButton(
                            text = "Cliente",
                            selected = rol == "CLIENTE",
                            enabled = modoEdicion,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                rol = "CLIENTE"
                            }
                        )

                        PerfilRoleButton(
                            text = "Conductor",
                            selected = rol == "CONDUCTOR",
                            enabled = modoEdicion,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                rol = "CONDUCTOR"
                            }
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )

                    // INFORMACIÓN NO EDITABLE

                    PerfilTitle(
                        text = "Información de cuenta"
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    PerfilReadOnlyField(
                        icon = Icons.Default.Badge,
                        label = "DNI",
                        value = dni
                    )

                    PerfilReadOnlyField(
                        icon = Icons.Default.Cake,
                        label = "Fecha de nacimiento",
                        value = fechaNacimiento
                    )

                    PerfilReadOnlyField(
                        icon = Icons.Default.Email,
                        label = "Correo electrónico",
                        value = correo
                    )

                    PerfilReadOnlyField(
                        icon = Icons.Default.Phone,
                        label = "Teléfono",
                        value = telefono
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    // ESTADOS

                    PerfilStatusRow(
                        icon = Icons.Default.CheckCircle,
                        title = "Estado de cuenta",
                        value = if (estadoActivo) {
                            "Activo"
                        } else {
                            "Inactivo"
                        }
                    )

                    PerfilStatusRow(
                        icon = Icons.Default.Email,
                        title = "Correo electrónico",
                        value = if (emailVerificado) {
                            "Verificado"
                        } else {
                            "No verificado"
                        }
                    )

                    PerfilStatusRow(
                        icon = Icons.Default.VerifiedUser,
                        title = "Rol",
                        value = if (rolVerificado) {
                            "Verificado"
                        } else {
                            "Pendiente de verificación"
                        }
                    )

                    PerfilStatusRow(
                        icon = Icons.Default.Star,
                        title = "Calificación",
                        value = if (calificacion > 0) {
                            "%.1f / 5.0".format(calificacion)
                        } else {
                            "Sin calificaciones"
                        }
                    )

                    // BOTONES

                    if (modoEdicion) {

                        Spacer(
                            modifier = Modifier.height(24.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            OutlinedButton(
                                onClick = {
                                    trabajoFoto?.cancel()

                                    nombre = nombreOriginal
                                    apellido = apellidoOriginal
                                    rol = rolOriginal
                                    imagenPerfil = imagenOriginal

                                    modoEdicion = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {

                                Text(
                                    text = "Cancelar",
                                    color = RumbopeNavyDark
                                )
                            }

                            Button(
                                onClick = {
                                    trabajoFoto?.cancel()

                                    // POR AHORA NO GUARDA EN SUPABASE

                                    Toast.makeText(
                                        context,
                                        "El perfil es una vista de demostración. No se guardaron cambios.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    modoEdicion = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RumbopeBlue,
                                    contentColor = WhiteFull
                                )
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(6.dp)
                                )

                                Text(
                                    text = "Guardar"
                                )
                            }
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}


// BURBUJA

@Composable
private fun PerfilBubble(
    modifier: Modifier,
    color: Color,
    alpha: Float
) {

    Box(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
            }
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        color,
                        Color.Transparent
                    )
                ),
                CircleShape
            )
    )
}


// TÍTULO DE SECCIÓN

@Composable
private fun PerfilTitle(
    text: String
) {

    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = RumbopeNavyDark
    )
}


// CAMPO EDITABLE

@Composable
private fun PerfilEditableField(
    label: String,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(label)
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RumbopeBlue,
            focusedLabelColor = RumbopeBlue,
            cursorColor = RumbopeBlue,
            disabledTextColor = Color.Gray,
            disabledBorderColor = Color.LightGray,
            disabledLabelColor = Color.Gray
        )
    )
}


// CAMPO NO EDITABLE

@Composable
private fun PerfilReadOnlyField(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {

    OutlinedTextField(
        value = value,
        onValueChange = {},
        enabled = false,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        label = {
            Text(label)
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            disabledTextColor = Color.Gray,
            disabledBorderColor = Color.LightGray,
            disabledLabelColor = Color.Gray,
            disabledLeadingIconColor = Color.Gray
        )
    )
}


// BOTÓN DE ROL

@Composable
private fun PerfilRoleButton(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                RumbopeBlue
            } else {
                Color.LightGray.copy(alpha = 0.45f)
            },
            contentColor = if (selected) {
                WhiteFull
            } else {
                RumbopeNavyDark
            },
            disabledContainerColor = if (selected) {
                RumbopeBlue.copy(alpha = 0.55f)
            } else {
                Color.LightGray.copy(alpha = 0.30f)
            },
            disabledContentColor = if (selected) {
                WhiteFull.copy(alpha = 0.8f)
            } else {
                Color.Gray
            }
        )
    ) {

        Text(
            text = text,
            fontWeight = if (selected) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}


// FILA DE ESTADO

@Composable
private fun PerfilStatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F7FA)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RumbopeBlue
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = RumbopeNavyDark
                )
            }
        }
    }
}
