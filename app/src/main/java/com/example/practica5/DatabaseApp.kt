package com.example.practica5

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// base de datos de la aplicacion
@Database(entities = [PartidaEntity::class], version = 1)
abstract class DatabaseApp : RoomDatabase() {
    //acceso al dao de partidas
    abstract fun partidaDao(): PartidaDao

    companion object {
        @Volatile
        private var INSTANCIA: DatabaseApp? = null

        //obtiene la instancia unica de la database
        fun obtenerBaseDatos(contexto: Context): DatabaseApp {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    DatabaseApp::class.java,
                    "base_datos_number_match"
                ).build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}