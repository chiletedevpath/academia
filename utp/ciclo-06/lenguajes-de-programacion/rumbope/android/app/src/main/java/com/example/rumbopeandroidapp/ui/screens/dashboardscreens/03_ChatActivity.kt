package com.example.rumbopeandroidapp.ui.screens.dashboardscreens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rumbopeandroidapp.ui.theme.RumbopeAndroidAppTheme
import com.example.rumbopeandroidapp.ui.theme.welcome.*

data class ChatMessage(
    val id: String,
    val texto: String,
    val esMio: Boolean
)

class ChatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RumbopeAndroidAppTheme {

                var mensajes by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }

                ChatScreen(
                    mensajes = mensajes,
                    onBackClick = { finish() },
                    onSendMessage = { texto ->
                        // TODO: enviar mensaje real vía tu repositorio
                        mensajes = mensajes + ChatMessage(
                            id = System.currentTimeMillis().toString(),
                            texto = texto,
                            esMio = true
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    mensajes: List<ChatMessage> = emptyList(),
    onBackClick: () -> Unit = {},
    onSendMessage: (String) -> Unit = {}
) {
    var input by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat", color = RumbopeOnSurface) },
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
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WhiteFull)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe un mensaje...") },
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input)
                            input = ""
                        }
                    }
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Enviar", tint = RumbopeBlue)
                }
            }
        }
    ) { padding ->

        if (mensajes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay mensajes todavía", color = RumbopeOnSurfaceMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mensajes) { msg ->
                    ChatBubble(msg)
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.esMio) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (msg.esMio) RumbopeBlue else WhiteFull,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = msg.texto,
                color = if (msg.esMio) WhiteFull else RumbopeOnSurface
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
fun PreviewChatScreen() {
    RumbopeAndroidAppTheme {
        ChatScreen()
    }
}
