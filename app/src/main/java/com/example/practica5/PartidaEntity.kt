package com.example.practica5

import androidx.room.Entity
import androidx.room.PrimaryKey

//representa una tabla en la base de datos para almacenar el historial de partidas
@Entity(tableName = "historial_partidas")
data class PartidaEntity(
    //id unico
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    //fecha y hora en que se finalizo la partida
    val fechaHora: String,
    //numero total de parejas encontradas
    val concordancias: Int,

    //cantidad de filas configuradas en la partida
    val filas: Int,
    //cantidad de columnas configuradas en la partida
    val columnas: Int
)