package com.example.practica5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practica5.ui.theme.Practica5Theme

//actividad que muestra el historial de partidas guardadas
class PuntajesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val baseDatos = DatabaseApp.obtenerBaseDatos(this)

        setContent {
            Practica5Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    val historial by baseDatos.partidaDao().obtenerTodas().observeAsState(emptyList())

                    //renderiza la interfaz de la lista de puntuaciones
                    PantallaPuntajesUI(
                        historial = historial,
                        onVolver = {
                            finish()
                        }
                    )
                }
            }
        }
    }
}

//este coomponente dibuja la lista de partidas o un mensaje si esta vacia
@Composable
fun PantallaPuntajesUI(historial: List<PartidaEntity>, onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Historial de Scores",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (historial.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("No hay partidas registradas aún.", color = Color.Gray)
            }
        } else {
            //lista scrolleable con el historial de resultados
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(historial) { partida ->
                    //tarjeta individual para cada registro de partida
                    Card(
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Fecha: ${partida.fechaHora}", 
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Matches: ${partida.concordancias}", style = MaterialTheme.typography.bodyLarge)
                            Text("Cuadrícula: ${partida.filas}x${partida.columnas}", color = Color.Gray)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //boton para regresar a la pantalla anterior
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("REGRESAR AL MENÚ", fontWeight = FontWeight.Bold)
        }
    }
}
