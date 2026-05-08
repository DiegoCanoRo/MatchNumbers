package com.example.practica5

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practica5.ui.theme.Practica5Theme

//actividad principal que sirve como puerta de entrada a la aplicacion
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica5Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    //componente que renderiza el menu principal
                    PantallaMenuPrincipal(
                        onIniciarJuego = { filas, columnas ->
                            val intent = Intent(this, JuegoActivity::class.java).apply {
                                putExtra("FILAS", filas)
                                putExtra("COLUMNAS", columnas)
                            }
                            startActivity(intent)
                        },
                        onVerScores = {
                            val intent = Intent(this, PuntajesActivity::class.java)
                            startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}

//componente de interfaz para el menu de inicio
@Composable
fun PantallaMenuPrincipal(onIniciarJuego: (Int, Int) -> Unit, onVerScores: () -> Unit) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    var filas by remember { mutableStateOf(4) }
    var columnas by remember { mutableStateOf(10) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        //tarjeta que muestra el titulo del juego
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(
                text = "Number Match",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(64.dp))

        //boton para abrir la configuracion de la partida
        Button(
            onClick = { mostrarDialogo = true },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("INICIAR JUEGO", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        //boton para navegar al historial de puntuaciones
        Button(
            onClick = onVerScores,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        ) {
            Text("VER SCORES", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }

    //dialogo para seleccionar las dimensiones de la cuadricula
    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Tamaño de la cuadrícula") },
            text = {
                Column {
                    Text("Filas (min 4): $filas")
                    Slider(
                        value = filas.toFloat(),
                        onValueChange = { filas = it.toInt() },
                        valueRange = 4f..15f,
                        steps = 11
                    )
                    Text("Columnas (min 10): $columnas")
                    Slider(
                        value = columnas.toFloat(),
                        onValueChange = { columnas = it.toInt() },
                        valueRange = 10f..15f,
                        steps = 5
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    onIniciarJuego(filas, columnas)
                }) {
                    Text("JUGAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}
