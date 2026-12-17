package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*

/**
 * Pantalla "Historial de viajes" — botón del drawer: DashboardMenuOption.HISTORIAL
 *
 * TODO:
 *  - Reemplazar `TripHistoryItem` por tu modelo real (p.ej. `Viaje`).
 *  - Cargar la lista desde tu repositorio (Room/API) en un LaunchedEffect o ViewModel.
 *  - Agregar estado vacío / de carga / de error según tu manejo habitual.
 */

data class TripHistoryItem(
    val id: String,
    val origen: String,
    val destino: String,
    val fecha: String,
    val precio: String
)

class HistorialActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var viajes by remember { mutableStateOf<List<TripHistoryItem>>(emptyList()) }

                LaunchedEffect(Unit) {
                    // TODO: reemplazar por la carga real desde el repositorio
                    viajes = emptyList()
                }

                HistorialScreen(
                    viajes = viajes,
                    onBackClick = { finish() },
                    onTripClick = { /* TODO: navegar al detalle del viaje */ }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    viajes: List<TripHistoryItem> = emptyList(),
    onBackClick: () -> Unit = {},
    onTripClick: (TripHistoryItem) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de viajes", color = RumbopeOnSurface) },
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

        if (viajes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no tienes viajes registrados", color = RumbopeOnSurfaceMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viajes) { viaje ->
                    TripHistoryCard(viaje = viaje, onClick = { onTripClick(viaje) })
                }
            }
        }
    }
}

@Composable
private fun TripHistoryCard(viaje: TripHistoryItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteFull),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = RumbopeBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${viaje.origen} → ${viaje.destino}", fontWeight = FontWeight.SemiBold, color = RumbopeOnSurface)
                Text(viaje.fecha, style = MaterialTheme.typography.bodySmall, color = RumbopeOnSurfaceMuted)
            }
            Text(viaje.precio, fontWeight = FontWeight.Bold, color = RumbopeBlue)
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewHistorialScreen() {
    RumbopeAndroidAppTheme {
        HistorialScreen()
    }
}
