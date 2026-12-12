package edu.geadaadrian.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "libros",
    indices = [
        Index(value = ["titulo"]),
        Index(value = ["autor", "isbn"], unique = false)
    ]
)
data class Libro(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "titulo")
    val titulo: String,

    @ColumnInfo(name = "autor")
    val autor: String,

    @ColumnInfo(name = "year")
    val year: Int? = 1900,

    @ColumnInfo(name = "isbn")
    val isbn: String,

    @ColumnInfo(name = "cover")
    val cover: String? = null,

    @ColumnInfo(name = "es_favorito")
    val esFavorito: Boolean = false,

    @ColumnInfo(name = "leido")
    val leido: Boolean = false,

    @ColumnInfo(name = "actualizado_en")
    val actualizadoEn : Long = 0L,

    @ColumnInfo(name = "portada_local")
    val portadaLocal : String? = null,

    @ColumnInfo(name = "id_autor")
    val idAutor: String? = null
)
