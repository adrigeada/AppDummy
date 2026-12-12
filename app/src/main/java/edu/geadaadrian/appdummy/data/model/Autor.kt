package edu.geadaadrian.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "autores")
data class Autor(
    @PrimaryKey
    val key: String,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "fecha_nacimiento")
    val fechaNacimiento: String?,

    @ColumnInfo(name = "biografia")
    val biografia: String?,

    @ColumnInfo(name = "foto")
    val foto: String?,

    @ColumnInfo(name = "obras")
    val obras: List<String> = emptyList(),

    @ColumnInfo(name = "actualizado_en")
    val actualizadoEn: Long = 0L
)