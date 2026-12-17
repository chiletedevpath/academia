package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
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
 * Pantalla "Ayuda y soporte" — botón del drawer: DashboardMenuOption.AYUDA
 *
 * TODO:
 *  - Reemplazar `FaqItem` con tus preguntas frecuentes reales (o cárgalas desde un API/CMS).
 *  - Conectar `onContactClick` con tu canal de soporte (WhatsApp, correo, formulario, etc.).
 */

data class FaqItem(
    val pregunta: String,
    val respuesta: String
)

private val faqsDemo = listOf(
    FaqItem("¿Cómo pido un viaje?", "Toca el botón 'Pedir viaje' en la pantalla principal y sigue los pasos."),
    FaqItem("¿Cómo cambio mi método de pago?", "Ve a Menú > Métodos de pago y agrega o selecciona uno nuevo."),
    FaqItem("¿Cómo contacto a soporte?", "Usa el botón de contacto al final de esta pantalla.")
)

class AyudaActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                AyudaScreen(
                    faqs = faqsDemo, // TODO: reemplazar por datos reales
                    onBackClick = { finish() },
                    onContactClick = {
                        // TODO: abrir WhatsApp / correo / formulario de soporte
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyudaScreen(
    faqs: List<FaqItem> = emptyList(),
    onBackClick: () -> Unit = {},
    onContactClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayuda y soporte", color = RumbopeOnSurface) },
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

            Text("Preguntas frecuentes", style = MaterialTheme.typography.titleMedium, color = RumbopeOnSurface)
            Spacer(Modifier.height(8.dp))

            faqs.forEach { faq ->
                FaqCard(faq)
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onContactClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = RumbopeBlue)
            ) {
                Text("Contactar a soporte")
            }
        }
    }
}

@Composable
private fun FaqCard(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteFull),
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(faq.pregunta, fontWeight = FontWeight.SemiBold, color = RumbopeOnSurface)
            if (expanded) {
                Spacer(Modifier.height(6.dp))
                Text(faq.respuesta, color = RumbopeOnSurfaceMuted)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewAyudaScreen() {
    RumbopeAndroidAppTheme {
        AyudaScreen(faqs = faqsDemo)
    }
}
