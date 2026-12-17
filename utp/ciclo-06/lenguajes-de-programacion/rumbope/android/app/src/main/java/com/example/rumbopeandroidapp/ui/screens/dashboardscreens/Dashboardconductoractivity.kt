package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.lifecycleScope
import com.example.rumbopeandroidapp.data.model.User
import com.example.rumbopeandroidapp.ui.model.Viaje
import com.example.rumbopeandroidapp.data.repository.AuthRepository
import com.example.rumbopeandroidapp.ui.model.DriverRepository
import com.example.rumbopeandroidapp.data.supabase.SupabaseClientConfig
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*
import com.example.rumbopeandroidapp.BuildConfig
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class DashboardConductorActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var currentUser by remember { mutableStateOf<User?>(null) }
                var loadingUser by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    currentUser = authRepository.getCurrentUser()
                    if (currentUser?.rol != "CONDUCTOR") finish()
                    loadingUser = false
                }

                if (loadingUser) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RumbopeBlue)
                    }
                } else if (currentUser?.rol == "CONDUCTOR") {
                    DashboardConductorScreen(
                        user = currentUser,
                        authRepository = authRepository,
                        onAcceptTripClick = {
                            // Aquí puedes abrir tu pantalla de viaje en curso
                        },
                        onMenuItemClick = { option ->
                            val intent = when (option) {
                                DashboardConductorMenuOption.PERFIL ->
                                    Intent(this@DashboardConductorActivity, PerfilActivity::class.java)
                                DashboardConductorMenuOption.HISTORIAL ->
                                    Intent(this@DashboardConductorActivity, HistorialActivity::class.java)
                                DashboardConductorMenuOption.CHAT ->
                                    Intent(this@DashboardConductorActivity, ChatActivity::class.java)
                                DashboardConductorMenuOption.GANANCIAS,
                                DashboardConductorMenuOption.VEHICULO -> null
                                DashboardConductorMenuOption.CONFIGURACION ->
                                    Intent(this@DashboardConductorActivity, ConfiguracionActivity::class.java)
                                DashboardConductorMenuOption.AYUDA ->
                                    Intent(this@DashboardConductorActivity, AyudaActivity::class.java)
                            }
                            if (intent != null) {
                                startActivity(intent)
                            } else {
                                android.widget.Toast.makeText(
                                    this@DashboardConductorActivity,
                                    "Esta sección aún no está disponible.",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onLogoutClick = {
                            lifecycleScope.launch {
                                if (authRepository.logout()) {
                                    finish()
                                } else {
                                    android.widget.Toast.makeText(
                                        this@DashboardConductorActivity,
                                        "No se pudo cerrar la sesión. Inténtalo nuevamente.",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

// MENÚ

enum class DashboardConductorMenuOption(
    val label: String,
    val description: String,
    val icon: ImageVector
) {
    PERFIL("Perfil", "Ver y editar tus datos", Icons.Filled.Person),
    HISTORIAL("Historial de viajes", "Ver todos tus viajes realizados", Icons.Filled.History),
    CHAT("Chat", "Mensajes con pasajeros", Icons.Filled.Chat),
    GANANCIAS("Ganancias", "Resumen de tus ingresos", Icons.Filled.AttachMoney),
    VEHICULO("Mi vehículo", "Datos y documentos del vehículo", Icons.Filled.DirectionsCar),
    CONFIGURACION("Configuración", "Ajustes de la aplicación", Icons.Filled.Settings),
    AYUDA("Ayuda y soporte", "Preguntas frecuentes y contacto", Icons.AutoMirrored.Filled.HelpOutline)
}

// DASHBOARD
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardConductorScreen(
    user: User? = null,
    authRepository: AuthRepository,
    userName: String = "Conductor",
    hasNotifications: Boolean = true,
    gananciasHoy: String = "S/ 0.00",
    viajesHoy: Int = 0,
    onAcceptTripClick: () -> Unit = {},
    onMenuItemClick: (DashboardConductorMenuOption) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var enLinea by remember { mutableStateOf(false) }
    var incomingViaje by remember { mutableStateOf<Viaje?>(null) }
    var solicitudes by remember { mutableStateOf<List<Viaje>>(emptyList()) }
    var viajeActual by remember { mutableStateOf<Viaje?>(null) }
    var cargandoCambio by remember { mutableStateOf(false) }
    var mensajeViaje by remember { mutableStateOf<String?>(null) }
    val demo = BuildConfig.RUMBOPE_DEMO
    val actividad = LocalContext.current as? LifecycleOwner

    val driverRepository = remember {
        DriverRepository(SupabaseClientConfig.client, authRepository)
    }

    val nombreCompleto = if (user != null) {
        listOf(user.nombre, user.apellido)
            .filter { !it.isNullOrBlank() }
            .joinToString(" ")
    } else {
        userName
    }

    LaunchedEffect(enLinea, actividad) {
        if (demo) {
            try {
                viajeActual = driverRepository.consultarViajeDemo()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                mensajeViaje = "No se pudo consultar el viaje de prueba."
            }
        } else if (enLinea) {
            actividad?.repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    driverRepository.setOnline(true)
                    driverRepository.listenToPendingViajes().collect { viaje ->
                        if (viaje.estado == "SOLICITADO" && viaje.conductor_id == null && viajeActual == null) {
                            incomingViaje = viaje
                            if (!solicitudes.any { it.id == viaje.id }) {
                                solicitudes = solicitudes + viaje
                            }
                        }
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    mensajeViaje = "No se pudieron recibir solicitudes de viaje."
                }
            }
        } else {
            driverRepository.setOnline(false)
            solicitudes = emptyList()
        }
    }

    // Diálogo de solicitud (solo si no hay viaje en curso)
    if (viajeActual == null) {
        incomingViaje?.let { viaje ->
            AlertDialog(
                onDismissRequest = { incomingViaje = null },
                title = { Text("Nueva solicitud") },
                text = { Text(viaje.origen_direccion ?: "Viaje cercano") },
                confirmButton = {
                    Button(onClick = {
                        scope.launch {
                            val aceptado = driverRepository.aceptarViaje(viaje.id)
                            if (aceptado != null) {
                                viajeActual = aceptado
                                solicitudes = emptyList()
                                incomingViaje = null
                            }
                        }
                    }) { Text("Aceptar") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        solicitudes = solicitudes.filter { it.id != viaje.id }
                        incomingViaje = null
                    }) { Text("Rechazar") }
                }
            )
        }
    }

    RumbopeAndroidAppTheme {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                DashboardConductorDrawerContent(
                    user = user,
                    userName = nombreCompleto,
                    onItemClick = { option ->
                        scope.launch { drawerState.close() }
                        onMenuItemClick(option)
                    },
                    onLogoutClick = {
                        scope.launch { drawerState.close() }
                        onLogoutClick()
                    }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    DashboardConductorTopBar(
                        user = user,
                        userName = nombreCompleto,
                        hasNotifications = solicitudes.isNotEmpty() && viajeActual == null,
                        enLinea = enLinea,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onNotificationsClick = {}
                    )
                },
                containerColor = RumbopeSurfaceMuted
            ) { paddingValues ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(Modifier.height(12.dp))

                    EstadoConductorBanner(
                        userName = nombreCompleto,
                        enLinea = enLinea,
                        gananciasHoy = gananciasHoy,
                        viajesHoy = viajesHoy,
                        onToggleEnLinea = {
                            if (demo) mensajeViaje = "La demostración usa únicamente viajes preasignados."
                            else enLinea = it
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    // VIAJE EN CURSO (BONITO)
                    if (demo) {
                        Text("Demostración: solo se puede iniciar un viaje preasignado.")
                    }
                    mensajeViaje?.let { Text(it, color = RumbopeOnSurfaceMuted) }
                    viajeActual?.let { viaje ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = WhiteFull),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Filled.DirectionsCar,
                                        contentDescription = null,
                                        tint = RumbopeBlue,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Viaje en curso",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = RumbopeBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                // Pasajero
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = RumbopeOnSurfaceMuted)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Pasajero",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RumbopeOnSurfaceMuted
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                // Origen
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = RumbopeBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Origen", style = MaterialTheme.typography.labelSmall, color = RumbopeOnSurfaceMuted)
                                        Text(
                                            viaje.origen_direccion ?: "Punto de recogida",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Spacer(Modifier.height(8.dp))

                                // Destino
                                viaje.destino_direccion?.let { destino ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Flag, contentDescription = null, tint = RumbopeSuccess)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Destino", style = MaterialTheme.typography.labelSmall, color = RumbopeOnSurfaceMuted)
                                            Text(destino, style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }

                                // Precio
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AttachMoney, contentDescription = null, tint = RumbopeBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "S/ ${viaje.costo_estimado ?: "--"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = RumbopeBlue
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                Row(Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            cargandoCambio = true
                                            scope.launch {
                                                try {
                                                    viajeActual = driverRepository.marcarLlegada(viaje.id)
                                                    mensajeViaje = null
                                                } catch (e: Exception) {
                                                    if (e is CancellationException) throw e
                                                    mensajeViaje = "No se pudo cambiar el estado del viaje."
                                                } finally {
                                                    cargandoCambio = false
                                                }
                                            }
                                        },
                                        enabled = viaje.estado == "ACEPTADO" && !cargandoCambio,
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = RumbopeSuccess)
                                    ) {
                                        Text(if (viaje.estado == "EN_CAMINO") "En camino" else "Ya llegué")
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    OutlinedButton(
                                        enabled = !demo && !cargandoCambio,
                                        onClick = {
                                            scope.launch {
                                                driverRepository.cancelarViaje(viaje.id)
                                                viajeActual = null
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancelar")
                                    }
                                }
                            }
                        }
                    }

                    // SOLICITUDES (solo si no hay viaje en curso)
                    if (viajeActual == null) {
                        if (solicitudes.isNotEmpty()) {
                            Text(
                                "Solicitudes (${solicitudes.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = RumbopeBlue,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            solicitudes.forEach { viaje ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    colors = CardDefaults.cardColors(containerColor = WhiteFull)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(viaje.origen_direccion ?: "Viaje cercano", fontWeight = FontWeight.Bold)
                                        Text("S/ ${viaje.costo_estimado ?: "--"}")
                                        Spacer(Modifier.height(8.dp))
                                        Row {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        val aceptado = driverRepository.aceptarViaje(viaje.id)
                                                        if (aceptado != null) {
                                                            viajeActual = aceptado
                                                            solicitudes = emptyList()
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Aceptar") }
                                            Spacer(Modifier.width(8.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    solicitudes = solicitudes.filter { it.id != viaje.id }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Rechazar") }
                                        }
                                    }
                                }
                            }
                        } else if (enLinea) {
                            Text(
                                "Buscando viajes cercanos...",
                                color = RumbopeOnSurfaceMuted,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        MapaConductorCard(
                            enLinea = enLinea,
                            onAcceptTripClick = onAcceptTripClick
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
// TOP BAR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardConductorTopBar(
    user: User?,
    userName: String,
    hasNotifications: Boolean,
    enLinea: Boolean,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.LocalTaxi,
                    contentDescription = null,
                    tint = RumbopeBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Rumbope Conductor",
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 17.sp),
                    color = RumbopeBlue
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(
                            if (enLinea) RumbopeSuccess else RumbopeOnSurfaceMuted,
                            CircleShape
                        )
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(RumbopeBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        user?.nombre?.firstOrNull()?.uppercase()
                            ?: userName.firstOrNull()?.uppercase()
                            ?: "C",
                        color = WhiteFull,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Box {
                IconButton(onClick = onNotificationsClick) {
                    Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones")
                }
                if (hasNotifications) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 10.dp)
                            .background(RumbopeError, CircleShape)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = WhiteFull,
            titleContentColor = RumbopeOnSurface
        )
    )
}

// BANNER

@Composable
private fun EstadoConductorBanner(
    userName: String,
    enLinea: Boolean,
    gananciasHoy: String,
    viajesHoy: Int,
    onToggleEnLinea: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteFull),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(RumbopeBlue, RumbopeNavy)
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (userName.isNotBlank()) "¡Hola, $userName!"
                        else "¡Hola, conductor!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 15.sp),
                        color = WhiteFull
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (enLinea) "Estás en línea, buscando viajes cercanos."
                        else "Estás desconectado. Actívate para recibir viajes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = White70
                    )
                }

                Switch(
                    checked = enLinea,
                    onCheckedChange = onToggleEnLinea,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = WhiteFull,
                        checkedTrackColor = RumbopeSuccess,
                        uncheckedThumbColor = WhiteFull,
                        uncheckedTrackColor = White15
                    )
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                EstadoMetric("Ganancias hoy", gananciasHoy, Modifier.weight(1f))
                EstadoMetric("Viajes hoy", viajesHoy.toString(), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EstadoMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = WhiteFull,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = White70
        )
    }
}

// TARJETA MAPA

@Composable
private fun MapaConductorCard(
    enLinea: Boolean,
    onAcceptTripClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MapaConductorPlaceholder(enLinea)

            if (enLinea) {
                ExtendedFloatingActionButton(
                    onClick = onAcceptTripClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp),
                    containerColor = RumbopeBlue,
                    contentColor = WhiteFull,
                    icon = { Icon(Icons.Filled.DirectionsCar, contentDescription = null) },
                    text = { Text("Aceptar viaje") }
                )
            }
        }
    }
}

// OPENSTREETMAP + GPS

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MapaConductorPlaceholder(enLinea: Boolean) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadsImagesAutomatically = true
                    blockNetworkImage = false
                    mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                }
                setBackgroundColor(android.graphics.Color.WHITE)

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)
                        android.util.Log.d("RUMBOPE_MAP", "Mapa cargado: $url")
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: android.webkit.WebResourceRequest,
                        error: android.webkit.WebResourceError
                    ) {
                        super.onReceivedError(view, request, error)
                        android.util.Log.e("RUMBOPE_MAP", "Error: ${error.description}")
                    }
                }

                webChromeClient = object : android.webkit.WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage): Boolean {
                        android.util.Log.e("RUMBOPE_MAP", "JS: ${consoleMessage.message()}")
                        return true
                    }
                }

                loadUrl(
                    "https://www.openstreetmap.org/export/embed.html?bbox=-77.08%2C-12.07%2C-77.00%2C-12.02&layer=mapnik&marker=-12.0464%2C-77.0428"
                )
            }
        }
    )
}

// DRAWER

@Composable
private fun DashboardConductorDrawerContent(
    user: User?,
    userName: String,
    onItemClick: (DashboardConductorMenuOption) -> Unit,
    onLogoutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = WhiteFull,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(RumbopeNavy, RumbopeBlue)))
                .padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(WhiteFull),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    user?.nombre?.firstOrNull()?.uppercase()
                        ?: userName.firstOrNull()?.uppercase()
                        ?: "C",
                    color = RumbopeBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(userName, style = MaterialTheme.typography.headlineSmall, color = WhiteFull)

            if (user != null) {
                Text(user.email, style = MaterialTheme.typography.bodyMedium, color = White70)
                Spacer(Modifier.height(2.dp))
                Text("Rol: Conductor", style = MaterialTheme.typography.bodySmall, color = White70)
            } else {
                Text("Ver perfil", style = MaterialTheme.typography.bodyMedium, color = White70)
            }
        }

        Spacer(Modifier.height(8.dp))

        DashboardConductorMenuOption.entries.forEach { option ->
            DrawerMenuRowConductor(
                option = option,
                onClick = { onItemClick(option) }
            )
        }

        Spacer(Modifier.weight(1f))

        HorizontalDivider(color = RumbopeSurfaceMuted)

        NavigationDrawerItem(
            label = {
                Text("Cerrar sesión", color = RumbopeError, fontWeight = FontWeight.SemiBold)
            },
            selected = false,
            icon = {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RumbopeError)
            },
            onClick = onLogoutClick,
            colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = WhiteFull),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DrawerMenuRowConductor(
    option: DashboardConductorMenuOption,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Column {
                Text(
                    option.label,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = RumbopeOnSurface
                )
                Text(
                    option.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RumbopeOnSurfaceMuted
                )
            }
        },
        selected = false,
        icon = { Icon(option.icon, contentDescription = null, tint = RumbopeBlue) },
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = WhiteFull),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewDashboardConductorScreen() {
    RumbopeAndroidAppTheme {
        DashboardConductorScreen(
            authRepository = AuthRepository(),
            userName = "Carlos Ramírez",
            gananciasHoy = "S/ 85.50",
            viajesHoy = 6
        )
    }
}
