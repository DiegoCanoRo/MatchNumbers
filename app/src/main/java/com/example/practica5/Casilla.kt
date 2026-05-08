package com.example.practica5

//representa una celda individual en el tablero de juego
data class Casilla(
    val valor: Int,
    var esVacia: Boolean = false,
    val fila: Int,
    val columna: Int
) : Comparable<Casilla> {

    //compara dos casillas para determinar si son iguales o suman diez
    override fun compareTo(other: Casilla): Int {
        if (this.valor == other.valor || (this.valor + other.valor == 10)) {
            return 0 //concuerdan
        }
        return 1 //no concuerdan
    }
}