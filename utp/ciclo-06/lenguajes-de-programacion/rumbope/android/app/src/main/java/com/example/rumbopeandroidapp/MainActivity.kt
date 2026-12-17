package com.example.rumbopeandroidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.rumbopeandroidapp.ui.screens.welcome.WelcomeScreen
import com.example.rumbopeandroidapp.ui.theme.welcome.WelcomeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Usamos el tema de Welcome
            WelcomeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Mostramos la pantalla de bienvenida
                    WelcomeScreen(
                        onLoginClick = {
                            // TODO: Navegar a LoginScreen
                        },
                        onRegisterClick = {
                            // TODO: Navegar a RegisterScreen
                        }
                    )
                }
            }
        }
    }
}

// Vista previa (opcional, pero útil para debug)
@Preview(showBackground = true)
@Composable
fun PreviewMainScreen() {
    WelcomeTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            WelcomeScreen()
        }
    }
}