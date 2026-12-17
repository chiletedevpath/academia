package com.example.rumbopeandroidapp.ui.screens


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.rumbopeandroidapp.data.repository.AuthRepository
import com.example.rumbopeandroidapp.data.model.User
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.AyudaActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.ChatActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.ConfiguracionActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.FavoritosActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.HistorialActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.PagosActivity
import com.example.rumbopeandroidapp.ui.screens.dashboardscreens.PerfilActivity
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*
import kotlinx.coroutines.launch

class DashboardActivity : ComponentActivity() {

    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var currentUser by remember {
                    mutableStateOf<User?>(null)
                }

                var loadingUser by remember {
                    mutableStateOf(true)
                }

                LaunchedEffect(Unit) {
                    currentUser = authRepository.getCurrentUser()
                    if (currentUser == null) finish()
                    loadingUser = false
                }

                if (loadingUser) {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = RumbopeBlue
                        )
                    }

                } else if (currentUser != null) {

                    DashboardScreen(
                        user = currentUser,

                        onRequestTripClick = {
                            // TODO: reemplaza PedirViajeActivity por tu Activity real de solicitud de viaje
                            // startActivity(Intent(this@DashboardActivity, PedirViajeActivity::class.java))
                        },

                        onMenuItemClick = { option ->

                            val intent = when (option) {

                                DashboardMenuOption.PERFIL ->
                                    Intent(this@DashboardActivity, PerfilActivity::class.java)

                                DashboardMenuOption.HISTORIAL ->
                                    Intent(this@DashboardActivity, HistorialActivity::class.java)

                                DashboardMenuOption.CHAT ->
                                    Intent(this@DashboardActivity, ChatActivity::class.java)

                                DashboardMenuOption.FAVORITOS ->
                                    Intent(this@DashboardActivity, FavoritosActivity::class.java)

                                DashboardMenuOption.PAGOS ->
                                    Intent(this@DashboardActivity, PagosActivity::class.java)

                                DashboardMenuOption.CONFIGURACION ->
                                    Intent(this@DashboardActivity, ConfiguracionActivity::class.java)

                                DashboardMenuOption.AYUDA ->
                                    Intent(this@DashboardActivity, AyudaActivity::class.java)
                            }

                            startActivity(intent)
                        },

                        onLogoutClick = {

                            lifecycleScope.launch {
                                if (authRepository.logout()) {
                                    finish()
                                } else {
                                    android.widget.Toast.makeText(
                                        this@DashboardActivity,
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

/**
 * Ítems del menú lateral.
 */
enum class DashboardMenuOption(
    val label: String,
    val description: String,
    val icon: ImageVector
) {
    PERFIL(
        "Perfil",
        "Ver y editar tus datos",
        Icons.Filled.Person
    ),

    HISTORIAL(
        "Historial de viajes",
        "Ver todos tus viajes anteriores",
        Icons.Filled.History
    ),

    CHAT(
        "Chat",
        "Mensajes con conductores",
        Icons.Filled.Chat
    ),

    FAVORITOS(
        "Favoritos",
        "Conductores y destinos favoritos",
        Icons.Filled.Star
    ),

    PAGOS(
        "Métodos de pago",
        "Tarjetas y formas de pago",
        Icons.Filled.CreditCard
    ),

    CONFIGURACION(
        "Configuración",
        "Ajustes de la aplicación",
        Icons.Filled.Settings
    ),

    AYUDA(
        "Ayuda y soporte",
        "Preguntas frecuentes y contacto",
        Icons.AutoMirrored.Filled.HelpOutline
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: User? = null,
    userName: String = "Usuario",
    hasNotifications: Boolean = true,
    onRequestTripClick: () -> Unit = {},
    onMenuItemClick: (DashboardMenuOption) -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val scope = rememberCoroutineScope()

    /*
     * Si tenemos usuario real usamos sus datos.
     * El userName solamente sirve para el Preview.
     */
    val nombreCompleto = if (user != null) {

        listOf(
            user.nombre,
            user.apellido
        )
            .filter { !it.isNullOrBlank() }
            .joinToString(" ")

    } else {
        userName
    }

    RumbopeAndroidAppTheme {

        ModalNavigationDrawer(

            drawerState = drawerState,

            drawerContent = {

                DashboardDrawerContent(
                    user = user,
                    userName = nombreCompleto,

                    onItemClick = { option ->

                        scope.launch {
                            drawerState.close()
                        }

                        onMenuItemClick(option)
                    },

                    onLogoutClick = {

                        scope.launch {
                            drawerState.close()
                        }

                        onLogoutClick()
                    }
                )
            }

        ) {

            Scaffold(

                topBar = {

                    DashboardTopBar(
                        user = user,
                        userName = nombreCompleto,
                        hasNotifications = hasNotifications,

                        onMenuClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        },

                        onNotificationsClick = {
                            // TODO: abrir pantalla/panel de notificaciones
                        }
                    )
                },

                containerColor = RumbopeSurfaceMuted

            ) { paddingValues ->

                Column(

                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),

                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    PromoBanner(
                        userName = nombreCompleto
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        MapCard(
                            onRequestTripClick = onRequestTripClick
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "v1.0.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = RumbopeOnSurfaceMuted
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )
                }
            }
        }
    }
}


// TOP BAR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    user: User?,
    userName: String,
    hasNotifications: Boolean,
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
                    imageVector = Icons.Filled.LocalTaxi,
                    contentDescription = null,
                    tint = RumbopeBlue,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(
                    modifier = Modifier.width(6.dp)
                )

                Text(
                    text = "Rumbope",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RumbopeBlue
                )
            }
        },

        navigationIcon = {

            IconButton(
                onClick = onMenuClick
            ) {

                Icon(
                    Icons.Filled.Menu,
                    contentDescription = "Abrir menú"
                )
            }
        },

        actions = {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {

                Box(

                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(RumbopeBlue),

                    contentAlignment = Alignment.Center

                ) {

                    Text(
                        text = user?.nombre
                            ?.firstOrNull()
                            ?.uppercase()
                            ?: userName.firstOrNull()?.uppercase()
                            ?: "U",

                        color = WhiteFull,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Box {

                IconButton(
                    onClick = onNotificationsClick
                ) {

                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "Notificaciones"
                    )
                }

                if (hasNotifications) {

                    Box(

                        modifier = Modifier
                            .size(8.dp)
                            .align(Alignment.TopEnd)
                            .offset(
                                x = (-10).dp,
                                y = 10.dp
                            )
                            .background(
                                RumbopeError,
                                CircleShape
                            )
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
private fun PromoBanner(
    userName: String
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = WhiteFull
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            RumbopeBlue,
                            RumbopeNavy
                        )
                    )
                )
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Box(

                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(White15),

                contentAlignment = Alignment.Center

            ) {

                Text(
                    text = "🎉",
                    fontSize = 20.sp
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column {

                Text(
                    text = if (userName.isNotBlank()) {
                        "¡Bienvenido, $userName!"
                    } else {
                        "¡Bienvenido a Rumbope!"
                    },

                    style = MaterialTheme.typography.headlineSmall
                        .copy(fontSize = 15.sp),

                    color = WhiteFull
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(
                    text = "Pronto tendremos promociones especiales para ti.",

                    style = MaterialTheme.typography.bodyMedium,

                    color = White70
                )
            }
        }
    }
}


// MAPA

@Composable
private fun MapCard(
    onRequestTripClick: () -> Unit
) {

    Card(

        modifier = Modifier.fillMaxSize(),

        shape = RoundedCornerShape(24.dp),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )

    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            MapPlaceholder()

            ExtendedFloatingActionButton(

                onClick = onRequestTripClick,

                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp),

                containerColor = RumbopeBlue,

                contentColor = WhiteFull,

                icon = {

                    Icon(
                        Icons.Filled.DirectionsCar,
                        contentDescription = null
                    )
                },

                text = {

                    Text(
                        text = "Pedir viaje",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    }
}


// MAP PLACEHOLDER

@Composable
private fun MapPlaceholder() {

    val infiniteTransition =
        rememberInfiniteTransition(
            label = "mapAmbient"
        )

    val radarScale by infiniteTransition.animateFloat(

        initialValue = 0.6f,

        targetValue = 2.2f,

        animationSpec = infiniteRepeatable(

            animation = tween(
                2200,
                easing = LinearOutSlowInEasing
            ),

            repeatMode = RepeatMode.Restart
        ),

        label = "radarScale"
    )

    val radarAlpha by infiniteTransition.animateFloat(

        initialValue = 0.5f,

        targetValue = 0f,

        animationSpec = infiniteRepeatable(

            animation = tween(
                2200,
                easing = LinearOutSlowInEasing
            ),

            repeatMode = RepeatMode.Restart
        ),

        label = "radarAlpha"
    )

    val car1Y by infiniteTransition.animateFloat(

        initialValue = -4f,

        targetValue = 4f,

        animationSpec = infiniteRepeatable(

            tween(
                1800,
                easing = FastOutSlowInEasing
            ),

            RepeatMode.Reverse
        ),

        label = "car1Y"
    )

    val car2Y by infiniteTransition.animateFloat(

        initialValue = 4f,

        targetValue = -4f,

        animationSpec = infiniteRepeatable(

            tween(
                2100,
                easing = FastOutSlowInEasing
            ),

            RepeatMode.Reverse
        ),

        label = "car2Y"
    )

    val car3Y by infiniteTransition.animateFloat(

        initialValue = -3f,

        targetValue = 5f,

        animationSpec = infiniteRepeatable(

            tween(
                1600,
                easing = FastOutSlowInEasing
            ),

            RepeatMode.Reverse
        ),

        label = "car3Y"
    )

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE9EEF6),
                        Color(0xFFDCE4F2)
                    )
                )
            )
    ) {

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.Center)
                .background(
                    Color(0xFFC7D2E3)
                )
        )

        Box(

            modifier = Modifier
                .fillMaxHeight()
                .width(3.dp)
                .align(Alignment.Center)
                .background(
                    Color(0xFFC7D2E3)
                )
        )

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopCenter)
                .offset(y = 60.dp)
                .background(
                    Color(0xFFD3DBEA)
                )
        )

        Box(

            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .align(Alignment.CenterEnd)
                .offset(x = (-70).dp)
                .background(
                    Color(0xFFD3DBEA)
                )
        )

        DriverMarker(
            Modifier
                .align(Alignment.TopStart)
                .offset(
                    x = 46.dp,
                    y = (40 + car1Y).dp
                )
        )

        DriverMarker(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(
                    x = (-50).dp,
                    y = car2Y.dp
                )
        )

        DriverMarker(
            Modifier
                .align(Alignment.BottomStart)
                .offset(
                    x = 70.dp,
                    y = (-90 + car3Y).dp
                )
        )

        Box(

            modifier = Modifier.align(
                Alignment.Center
            ),

            contentAlignment = Alignment.Center

        ) {

            Box(

                modifier = Modifier
                    .size(46.dp)
                    .scale(radarScale)
                    .graphicsLayer {
                        alpha = radarAlpha
                    }
                    .background(
                        RumbopeBlue,
                        CircleShape
                    )
            )

            Box(

                modifier = Modifier
                    .size(18.dp)
                    .background(
                        WhiteFull,
                        CircleShape
                    ),

                contentAlignment = Alignment.Center

            ) {

                Box(

                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            RumbopeBlue,
                            CircleShape
                        )
                )
            }
        }

        Row(

            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .clip(
                    RoundedCornerShape(50)
                )
                .background(WhiteFull)
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Icon(

                imageVector = Icons.Filled.MyLocation,

                contentDescription = null,

                tint = RumbopeBlue,

                modifier = Modifier.size(14.dp)
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(

                text = "Tu ubicación",

                style = MaterialTheme.typography.labelSmall,

                color = RumbopeOnSurface
            )
        }
    }
}


// CONDUCTOR

@Composable
private fun DriverMarker(
    modifier: Modifier = Modifier
) {

    Box(

        modifier = modifier
            .size(30.dp)
            .background(
                WhiteFull,
                CircleShape
            ),

        contentAlignment = Alignment.Center

    ) {

        Icon(

            imageVector = Icons.Filled.DirectionsCar,

            contentDescription = "Conductor cercano",

            tint = RumbopeAccent.copy(alpha = 1f),

            modifier = Modifier.size(16.dp)
        )
    }
}


// DRAWER

@Composable
private fun DashboardDrawerContent(

    user: User?,

    userName: String,

    onItemClick: (DashboardMenuOption) -> Unit,

    onLogoutClick: () -> Unit

) {

    ModalDrawerSheet(

        drawerContainerColor = WhiteFull,

        modifier = Modifier.width(300.dp)

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .background(

                    Brush.horizontalGradient(

                        colors = listOf(
                            RumbopeNavy,
                            RumbopeBlue
                        )
                    )
                )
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

                    text = user?.nombre
                        ?.firstOrNull()
                        ?.uppercase()
                        ?: userName
                            .firstOrNull()
                            ?.uppercase()
                        ?: "U",

                    color = RumbopeBlue,

                    fontWeight = FontWeight.Bold,

                    fontSize = 22.sp
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(

                text = userName,

                style = MaterialTheme.typography.headlineSmall,

                color = WhiteFull
            )

            if (user != null) {

                Text(

                    text = user.email,

                    style = MaterialTheme.typography.bodyMedium,

                    color = White70
                )

                Spacer(
                    modifier = Modifier.height(2.dp)
                )

                Text(

                    text = "Rol: ${user.rol}",

                    style = MaterialTheme.typography.bodySmall,

                    color = White70
                )

            } else {

                Text(

                    text = "Ver perfil",

                    style = MaterialTheme.typography.bodyMedium,

                    color = White70
                )
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        DashboardMenuOption.entries.forEach { option ->

            DrawerMenuRow(

                option = option,

                onClick = {
                    onItemClick(option)
                }
            )
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        HorizontalDivider(
            color = RumbopeSurfaceMuted
        )

        NavigationDrawerItem(

            label = {

                Text(

                    text = "Cerrar sesión",

                    color = RumbopeError,

                    fontWeight = FontWeight.SemiBold
                )
            },

            selected = false,

            icon = {

                Icon(

                    imageVector = Icons.AutoMirrored.Filled.Logout,

                    contentDescription = null,

                    tint = RumbopeError
                )
            },

            onClick = onLogoutClick,

            colors = NavigationDrawerItemDefaults.colors(

                unselectedContainerColor = WhiteFull
            ),

            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 4.dp
            )
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )
    }
}


// FILAS DEL MENÚ

@Composable
private fun DrawerMenuRow(

    option: DashboardMenuOption,

    onClick: () -> Unit

) {

    NavigationDrawerItem(

        label = {

            Column {

                Text(

                    text = option.label,

                    style = MaterialTheme.typography.bodyLarge
                        .copy(
                            fontWeight = FontWeight.SemiBold
                        ),

                    color = RumbopeOnSurface
                )

                Text(

                    text = option.description,

                    style = MaterialTheme.typography.bodyMedium,

                    color = RumbopeOnSurfaceMuted
                )
            }
        },

        selected = false,

        icon = {

            Icon(

                imageVector = option.icon,

                contentDescription = null,

                tint = RumbopeBlue
            )
        },

        onClick = onClick,

        colors = NavigationDrawerItemDefaults.colors(

            unselectedContainerColor = WhiteFull
        ),

        modifier = Modifier.padding(
            horizontal = 12.dp,
            vertical = 2.dp
        )
    )
}


// PREVIEW

@Preview(
    showBackground = true,
    widthDp = 380,
    heightDp = 800
)
@Composable
fun PreviewDashboardScreen() {

    RumbopeAndroidAppTheme {

        DashboardScreen(
            userName = "María López"
        )
    }
}
