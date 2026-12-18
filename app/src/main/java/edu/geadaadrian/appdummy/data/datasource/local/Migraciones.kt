package edu.geadaadrian.appdummy.data.datasource.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE libros ADD COLUMN portada_local TEXT")
    }
}
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Agregar la columna "id_autor" a la tabla "libros"
        database.execSQL("ALTER TABLE libros ADD COLUMN id_autor TEXT")

        // Crear la tabla "autores"
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS autores (
                id TEXT NOT NULL,
                nombre TEXT NOT NULL,
                fecha_nacimiento TEXT,
                fecha_fallecimiento TEXT,
                biografia TEXT,
                foto TEXT,
                obras TEXT NOT NULL,
                actualizado_en INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
        """.trimIndent())
    }
}