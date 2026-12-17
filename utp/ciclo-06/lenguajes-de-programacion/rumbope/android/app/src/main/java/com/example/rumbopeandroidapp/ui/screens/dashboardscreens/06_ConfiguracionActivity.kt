package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*

/**
 * Pantalla "Configuración" — botón del drawer: DashboardMenuOption.CONFIGURACION
 *
 * TODO:
 *  - Persistir las preferencias (DataStore/SharedPreferences).
 *  - Agregar más opciones según necesites (idioma, unidades de distancia, etc.).
 */
class ConfiguracionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var notificacionesActivas by remember { mutableStateOf(true) }
                var modoOscuro by remember { mutableStateOf(false) }
                var ubicacionActiva by remember { mutableStateOf(true) }

                ConfiguracionScreen(
                    notificacionesActivas = notificacionesActivas,
                    modoOscuro = modoOscuro,
                    ubicacionActiva = ubicacionActiva,
                    onBackClick = { finish() },
                    onNotificacionesChange = {
                        notificacionesActivas = it
                        // TODO: persistir preferencia
                    },
                    onModoOscuroChange = {
                        modoOscuro = it
                        // TODO: persistir preferencia / aplicar tema
                    },
                    onUbicacionChange = {
                        ubicacionActiva = it
                        // TODO: persistir preferencia / pedir permiso si aplica
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracionScreen(
    notificacionesActivas: Boolean = true,
    modoOscuro: Boolean = false,
    ubicacionActiva: Boolean = true,
    onBackClick: () -> Unit = {},
    onNotificacionesChange: (Boolean) -> Unit = {},
    onModoOscuroChange: (Boolean) -> Unit = {},
    onUbicacionChange: (Boolean) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración", color = RumbopeOnSurface) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = RumbopeBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WhiteFull)
            )
        },
        containerColor = RumbopeSurfaceMuted
    ) { padding ->

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WhiteFull),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ConfigSwitchRow(
                        titulo = "Notificaciones",
                        checked = notificacionesActivas,
                        onCheckedChange = onNotificacionesChange
                    )
                    HorizontalDivider(color = RumbopeSurfaceMuted)
                    ConfigSwitchRow(
                        titulo = "Modo oscuro",
                        checked = modoOscuro,
                        onCheckedChange = onModoOscuroChange
                    )
                    HorizontalDivider(color = RumbopeSurfaceMuted)
                    ConfigSwitchRow(
                        titulo = "Ubicación en segundo plano",
                        checked = ubicacionActiva,
                        onCheckedChange = onUbicacionChange
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfigSwitchRow(
    titulo: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(titulo, fontWeight = FontWeight.Medium, color = RumbopeOnSurface)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = RumbopeBlue)
        )
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewConfiguracionScreen() {
    RumbopeAndroidAppTheme {
        ConfiguracionScreen()
    }
}
