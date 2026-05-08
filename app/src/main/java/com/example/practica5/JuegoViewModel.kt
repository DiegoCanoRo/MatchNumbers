package com.example.practica5

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

//gestiona la logica de negocio y el estado de la partida
class JuegoViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {
    private val dao = DatabaseApp.obtenerBaseDatos(aplicacion).partidaDao()

    //almacena el numero de columnas para validar movimientos lineales y diagonales
    private var columnasElegidas: Int = 4

    private val _tablero = MutableLiveData<List<Casilla>>()
    val tablero: LiveData<List<Casilla>> = _tablero

    private val historialTableros = Stack<List<Casilla>>()
    private val _concordanciasLogradas = MutableLiveData(0)
    val concordanciasLogradas: LiveData<Int> = _concordanciasLogradas
    private val _concordanciasPendientes = MutableLiveData(0)
    val concordanciasPendientes: LiveData<Int> = _concordanciasPendientes
    private val _pista = MutableLiveData<Pair<Int, Int>?>(null)
    val pista: LiveData<Pair<Int, Int>?> = _pista

    //indice de la posicion seleccionada actualmente
    private var indiceSeleccionado: Int? = null

    //inicializa el tablero con numeros aleatorios segun dimensiones
    fun iniciarJuego(filas: Int, columnas: Int) {
        this.columnasElegidas = columnas

        val nuevaLista = mutableListOf<Casilla>()
        val random = Random()
        //genera la cuadricula asignando valores del uno al nueve
        for (f in 0 until filas) {
            for (c in 0 until columnas) {
                nuevaLista.add(Casilla(valor = random.nextInt(9) + 1, fila = f, columna = c))
            }
        }
        _tablero.value = nuevaLista
        actualizarPendientes()
    }

    //procesa la seleccion de casillas y verifica si hay una pareja valida
    fun seleccionarCasilla(index: Int) {
        val lista = _tablero.value ?: return
        val casillaActual = lista[index]

        //ignora la casilla si ya fue eliminada
        if (casillaActual.esVacia) return

        if (indiceSeleccionado == null) {
            //guarda la primera casilla seleccionada para compararla
            indiceSeleccionado = index
        } else {
            val i1 = indiceSeleccionado!!
            val i2 = index

            //evita el match con la misma posicion
            if (i1 != i2) {
                val c1 = lista[i1]
                val c2 = lista[i2]

                //valida la coincidencia de valores y la visibilidad entre celdas
                if (c1.compareTo(c2) == 0 && sonVecinas(i1, i2)) {
                    hacerMatch(i1, i2)
                }
            }
            //reinicia la seleccion despues del intento
            indiceSeleccionado = null
        }
    }

    //vacia las casillas emparejadas y actualiza los contadores
    private fun hacerMatch(idx1: Int, idx2: Int) {
        //respalda el tablero antes de modificarlo para permitir deshacer
        historialTableros.push(_tablero.value?.map { it.copy() })
        val listaActual = _tablero.value?.toMutableList() ?: return

        //marca las casillas como vacias para que desaparezcan de la interfaz
        listaActual[idx1] = listaActual[idx1].copy(esVacia = true)
        listaActual[idx2] = listaActual[idx2].copy(esVacia = true)

        _tablero.value = listaActual
        _concordanciasLogradas.value = (_concordanciasLogradas.value ?: 0) + 1
        actualizarPendientes()
        _pista.value = null
    }

    //verifica si dos casillas estan conectadas horizontal vertical o diagonalmente
    //idx1 e idx2 representan los indices de posicion de las casillas
    private fun sonVecinas(idx1: Int, idx2: Int): Boolean {
        //obtiene el estado actual del tablero
        val lista = _tablero.value ?: return false
        //accede a la primera casilla seleccionada
        val c1 = lista[idx1]
        //accede a la segunda casilla seleccionada
        val c2 = lista[idx2]

        //calcula la distancia absoluta entre filas para identificar la relacion
        val diffFila = Math.abs(c1.fila - c2.fila)
        val diffColumna = Math.abs(c1.columna - c2.columna)

        //valida si ambas casillas comparten la misma columna (VERTICAL)
        if (c1.columna == c2.columna) {
            //determina el punto de inicio del escaneo vertical
            val inicio = minOf(c1.fila, c2.fila)
            //punto final del escaneo vertical
            val fin = maxOf(c1.fila, c2.fila)
            //recorre todas las filas intermedias entre las dos selecciones
            for (f in (inicio + 1) until fin) {
                //si encuentra una celda con numero bloquea la conexion
                if (!lista[f * columnasElegidas + c1.columna].esVacia) return false
            }
            //si el camino esta despejadola conexion vertical es valida
            return true
        }

        //valida si ambas casillas comparten la misma fila (HORIZONTAL)
        if (c1.fila == c2.fila) {
            //determina el punto de inicio del escaneo horizontal
            val inicio = minOf(c1.columna, c2.columna)
            //punto final del escaneo horizontal
            val fin = maxOf(c1.columna, c2.columna)
            //recorre las columnas intermedias buscando obstaculos
            for (c in (inicio + 1) until fin) {
                //falla si hay una casilla ocupada en medio del camino
                if (!lista[c1.fila * columnasElegidas + c].esVacia) return false
            }
            //si el trayecto esta despejado la conexion horizontal es valida
            return true
        }

        //verifica si la relacion entre filas y columnas forma una diagonal
        if (diffFila == diffColumna) {
            //asigna la direccion de avance en filas (1 abajo -1 arriba)
            val stepFila = if (c2.fila > c1.fila) 1 else -1
            //asigna la direccion de avance en columnas (1 derecha -1 izquierda)
            val stepColumna = if (c2.columna > c1.columna) 1 else -1
            
            //comienza la inspeccion desde la primera celda vecina en la diagonal
            var f = c1.fila + stepFila
            //mueve la coordenada de columna segun el paso determinado
            var c = c1.columna + stepColumna
            
            //itera por la trayectoria diagonal hasta llegar al destino
            while (f != c2.fila) {
                //calcula el indice lineal para verificar el estado de la celda
                val index = f * columnasElegidas + c
                //bloquea el match si el camino diagonal no esta vacio
                if (!lista[index].esVacia) return false
                //avanza a la siguiente coordenada de fila y columna
                f += stepFila
                c += stepColumna
            }
            //si toda la diagonal esta despejada el movimiento es permitido
            return true
        }

        //si no cumple ningun patron de conexion retorna falso
        return false
    }

    //encuentra una pareja valida para ayudar al jugador
    fun obtenerPista() {
        val lista = _tablero.value ?: return
        //recorre tod o el tablero buscando una combinacion posible
        for (i in lista.indices) {
            if (lista[i].esVacia) continue
            for (j in (i + 1) until lista.size) {
                if (lista[j].esVacia) continue
                //si encuentra una pareja valida guarda los indices para resaltarlos
                if (sonVecinas(i, j) && lista[i].compareTo(lista[j]) == 0) {
                    _pista.value = Pair(i, j)
                    return
                }
            }
        }
    }

    //revierte el tablero al estado anterior al ultimo match
    fun deshacerMovimiento() {
        if (historialTableros.isNotEmpty()) {
            //recupera la ultima captura del tablero guardada en la pila
            _tablero.value = historialTableros.pop()
            _concordanciasLogradas.value = (_concordanciasLogradas.value ?: 1) - 1
            actualizarPendientes()
        }
    }

    //recalcula la cantidad de parejas disponibles en el tablero
    private fun actualizarPendientes() {
        val lista = _tablero.value ?: return
        var contador = 0
        //escanea el tablero completo para determinar el fin del juego
        for (i in lista.indices) {
            if (lista[i].esVacia) continue
            for (j in (i + 1) until lista.size) {
                if (lista[j].esVacia) continue
                if (sonVecinas(i, j) && lista[i].compareTo(lista[j]) == 0) {
                    contador++
                }
            }
        }
        _concordanciasPendientes.value = contador
    }

    //guarda los resultados de la partida en la base de datos
    fun finalizarYGuardar(filas: Int, columnas: Int) {
        viewModelScope.launch {
            //crea un objeto de persistencia con la estadistica final
            val nuevaPartida = PartidaEntity(
                fechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
                concordancias = _concordanciasLogradas.value ?: 0,
                filas = filas,
                columnas = columnas
            )
            dao.insertar(nuevaPartida)
        }
    }

    //determina si el juego ha finalizado por falta de movimientos
    fun verificarFinJuego(): Boolean {
        return _concordanciasPendientes.value == 0
    }
}
