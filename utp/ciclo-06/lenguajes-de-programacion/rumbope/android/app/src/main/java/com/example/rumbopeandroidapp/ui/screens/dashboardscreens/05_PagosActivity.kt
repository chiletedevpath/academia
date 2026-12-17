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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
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
 * Pantalla "Métodos de pago" — botón del drawer: DashboardMenuOption.PAGOS
 *
 * TODO:
 *  - Sustituir `PaymentMethod` por tu modelo real (tarjeta, wallet, efectivo, etc.).
 *  - Conectar `onAddPaymentClick` con tu flujo de agregar tarjeta (p.ej. Stripe/Culqi/PagoEfectivo).
 *  - Implementar `onSetDefault` / eliminar método si aplica.
 */

data class PaymentMethod(
    val id: String,
    val titular: String,
    val ultimosDigitos: String,
    val esPredeterminado: Boolean
)

class PagosActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var metodos by remember { mutableStateOf<List<PaymentMethod>>(emptyList()) }

                LaunchedEffect(Unit) {
                    // TODO: cargar métodos de pago reales
                    metodos = emptyList()
                }

                PagosScreen(
                    metodos = metodos,
                    onBackClick = { finish() },
                    onAddPaymentClick = {
                        // TODO: navegar al flujo de agregar tarjeta
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagosScreen(
    metodos: List<PaymentMethod> = emptyList(),
    onBackClick: () -> Unit = {},
    onAddPaymentClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Métodos de pago", color = RumbopeOnSurface) },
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
        containerColor = RumbopeSurfaceMuted,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPaymentClick,
                containerColor = RumbopeBlue,
                contentColor = WhiteFull
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar método de pago")
            }
        }
    ) { padding ->

        if (metodos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No tienes métodos de pago registrados", color = RumbopeOnSurfaceMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(metodos) { metodo ->
                    PaymentCard(metodo)
                }
            }
        }
    }
}

@Composable
private fun PaymentCard(metodo: PaymentMethod) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteFull)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.CreditCard, contentDescription = null, tint = RumbopeBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("${metodo.titular} •••• ${metodo.ultimosDigitos}", fontWeight = FontWeight.SemiBold, color = RumbopeOnSurface)
                if (metodo.esPredeterminado) {
                    Text("Predeterminado", style = MaterialTheme.typography.bodySmall, color = RumbopeBlue)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewPagosScreen() {
    RumbopeAndroidAppTheme {
        PagosScreen()
    }
}
