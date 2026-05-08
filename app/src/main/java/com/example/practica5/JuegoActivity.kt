package com.example.practica5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practica5.ui.theme.Practica5Theme

//actividad que contiene la pantalla principal del juego
class JuegoActivity : ComponentActivity() {
    private val viewModel: JuegoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filas = intent.getIntExtra("FILAS", 4)
        val columnas = intent.getIntExtra("COLUMNAS", 10)

        //evita que el tablero se genere de nuevo si ya existe en el viewmodel
        if (viewModel.tablero.value == null) {
            viewModel.iniciarJuego(filas, columnas)
        }

        setContent {
            Practica5Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    //componente que renderiza toda la interfaz del juego
                    PantallaJuegoUI(viewModel, filas, columnas, onSalir = {
                        viewModel.finalizarYGuardar(filas, columnas)
                        finish()
                    })
                }
            }
        }
    }
}

//componente que organiza la cabecera el tablero y los botones de accion
@Composable
fun PantallaJuegoUI(viewModel: JuegoViewModel, filas: Int, columnas: Int, onSalir: () -> Unit) {
    val tablero by viewModel.tablero.observeAsState(emptyList())
    val logradas by viewModel.concordanciasLogradas.observeAsState(0)
    val pendientes by viewModel.concordanciasPendientes.observeAsState(0)
    val pistaIndices by viewModel.pista.observeAsState(null)
    
    var mostrarDialogoFin by remember { mutableStateOf(false) }
    //indice de la casilla que el usuario tiene seleccionada actualmente
    var seleccionadaIdx by rememberSaveable { mutableStateOf<Int?>(null) }

    //verifica si el juego ha terminado cuando cambian los pendientes
    LaunchedEffect(pendientes, tablero) {
        if (tablero.isNotEmpty()) {
            if (tablero.all { it.esVacia } || (pendientes == 0 && viewModel.verificarFinJuego())) {
                mostrarDialogoFin = true
            }
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()
        .padding(16.dp)
    ) {
        //fila que muestra las estadisticas actuales de la partida
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Matches: $logradas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("Pendientes: $pendientes", color = Color.Gray)
            }
            Text("Tablero: ${filas}x${columnas}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(16.dp))

        //cuadricula que contiene todas las casillas del juego
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnas),
            modifier = Modifier
                .weight(1f)
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                .padding(4.dp),
            contentPadding = PaddingValues(4.dp)
        ) {
            itemsIndexed(tablero) { index, casilla ->
                val esPista = pistaIndices?.let { it.first == index || it.second == index } ?: false
                val esSeleccionada = seleccionadaIdx == index

                //componente visual para una casilla individual
                CasillaVista(
                    casilla = casilla,
                    esSeleccionada = esSeleccionada,
                    esPista = esPista,
                    onClick = {
                        if (!casilla.esVacia) {
                            viewModel.seleccionarCasilla(index)
                            if (seleccionadaIdx == index) {
                                seleccionadaIdx = null
                            } else if (seleccionadaIdx == null) {
                                seleccionadaIdx = index
                            } else {
                                seleccionadaIdx = null
                            }
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //botones para deshacer pedir pista o salir del juego
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { 
                    viewModel.deshacerMovimiento() 
                    seleccionadaIdx = null
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Deshacer", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { viewModel.obtenerPista() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Pista", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSalir, 
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) {
                Text("Salir", fontWeight = FontWeight.Bold)
            }
        }
    }

    //dialogo que aparece cuando ya no hay mas movimientos posibles
    if (mostrarDialogoFin) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Juego terminado") },
            text = { Text("No hay más movimientos posibles. Hiciste $logradas matches.") },
            confirmButton = {
                TextButton(onClick = onSalir) {
                    Text("ACEPTAR", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

//representacion visual de un numero o espacio vacio en el tablero
@Composable
fun CasillaVista(casilla: Casilla, esSeleccionada: Boolean, esPista: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .background(

                color = when {
                    //cuando la casilla esta vacia entonces es transparente
                    casilla.esVacia -> Color.Transparent
                    //cuando se selecciona es amarilla
                    esSeleccionada -> Color(0xFFFFEB3B)
                    //cuando se presiona el boton de pista son verdes
                    esPista -> Color(0xFF81C784).copy(alpha = 0.7f)
                    //si es ninguna de las anteriores entonces son blancas
                    else -> Color(0xFFE1F5FE)
                },
                shape = RoundedCornerShape(4.dp)
            )
            .border(
                width = 1.dp,
                color = if (casilla.esVacia) Color.Transparent else Color(0xFFBBDEFB),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(enabled = !casilla.esVacia) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (!casilla.esVacia) {
            Text(
                text = casilla.valor.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1565C0)
            )
        }
    }
}
