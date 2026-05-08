package com.example.practica5

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PartidaDao {
    //inserta una nueva partida en la base de datos
    @Insert
    suspend fun insertar(partida: PartidaEntity)

    //obtiene todas las partidas ordenadas por el id de forma descendente
    @Query("SELECT * FROM historial_partidas ORDER BY id DESC")
    fun obtenerTodas(): LiveData<List<PartidaEntity>>
}