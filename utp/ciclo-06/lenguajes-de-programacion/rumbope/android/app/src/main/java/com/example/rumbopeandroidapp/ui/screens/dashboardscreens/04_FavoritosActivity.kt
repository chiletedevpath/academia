package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*

/**
 * Pantalla "Favoritos" — botón del drawer: DashboardMenuOption.FAVORITOS
 *
 * TODO:
 *  - Sustituir `FavoriteItem` por tu modelo real (conductor favorito / destino favorito).
 *  - Cargar la lista desde tu repositorio.
 *  - Implementar `onRemoveFavorite` para quitar de favoritos.
 */

data class FavoriteItem(
    val id: String,
    val nombre: String,
    val descripcion: String
)

class FavoritosActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var favoritos by remember { mutableStateOf<List<FavoriteItem>>(emptyList()) }

                LaunchedEffect(Unit) {
                    // TODO: cargar favoritos reales
                    favoritos = emptyList()
                }

                FavoritosScreen(
                    favoritos = favoritos,
                    onBackClick = { finish() },
                    onRemoveFavorite = { item ->
                        favoritos = favoritos.filterNot { it.id == item.id }
                        // TODO: eliminar también en el backend/repositorio
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(
    favoritos: List<FavoriteItem> = emptyList(),
    onBackClick: () -> Unit = {},
    onRemoveFavorite: (FavoriteItem) -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos", color = RumbopeOnSurface) },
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

        if (favoritos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Todavía no tienes favoritos", color = RumbopeOnSurfaceMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favoritos) { item ->
                    FavoriteCard(item = item, onRemove = { onRemoveFavorite(item) })
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(item: FavoriteItem, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteFull)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = RumbopeBlue)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.nombre, fontWeight = FontWeight.SemiBold, color = RumbopeOnSurface)
                Text(item.descripcion, style = MaterialTheme.typography.bodySmall, color = RumbopeOnSurfaceMuted)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Star, contentDescription = "Quitar de favoritos", tint = RumbopeAccent)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewFavoritosScreen() {
    RumbopeAndroidAppTheme {
        FavoritosScreen()
    }
}
