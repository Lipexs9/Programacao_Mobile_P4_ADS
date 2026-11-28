package com.comanda.gestao.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.comanda.gestao.ui.ComandaViewModelFactory

@Database(
    entities = [ComandaEntity::class, ItemComandaEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ComandaDatabase : RoomDatabase() {

    abstract fun comandaDao(): ComandaDao

    companion object {
        @Volatile
        private var instancia: ComandaDatabase? = null

        fun obter(context: Context): ComandaDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    ComandaDatabase::class.java,
                    "comanda.db",
                ).build().also { instancia = it }
            }
    }
}

/** Atalho usado pelas Activities: `by viewModels { novaFabricaDeViewModel() }`. */
fun Context.novaFabricaDeViewModel(): ComandaViewModelFactory =
    ComandaViewModelFactory(ComandaRepository(ComandaDatabase.obter(this).comandaDao()))
