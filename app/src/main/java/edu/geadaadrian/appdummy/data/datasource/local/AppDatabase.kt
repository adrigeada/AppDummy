package edu.geadaadrian.appdummy.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import edu.geadaadrian.appdummy.data.datasource.autor.AutoresDao
import edu.geadaadrian.appdummy.data.model.Libro
import edu.geadaadrian.appdummy.data.model.Autor

@Database(
    entities = [Libro::class, Autor::class],   // lista de todas las @Entity de la app
    version = 4,                 // versión del esquema — incrementar al hacer cambios
    exportSchema = true          // exportar esquema a /schemas para migraciones
)
@TypeConverters(Converters::class)  // clase con @TypeConverter para tipos complejos
abstract class AppDatabase : RoomDatabase() {
    // Room genera la implementación concreta en tiempo de compilación
    abstract fun libroDao(): LibrosDao
    abstract fun autorDao(): AutoresDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appdummy_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)  // agregar migraciones aquí
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

