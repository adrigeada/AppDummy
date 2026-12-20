package edu.geadaadrian.appdummy.data.datasource.autor.dto

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName


data class AutorDto(
    @SerializedName("key")
    val key: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("birth_date")
    val birthDate: String? = null,

    @SerializedName("death_date")
    val deathDate: String? = null,

    //Bio puede ser un String o un objeto con un campo "value" que contiene el texto de la biografía
    @SerializedName("bio")
    val bio: JsonElement? = null,

    //Lista de ids de fotos. Las -1 indican que no hay foto disponible.
    @SerializedName("photos")
    val photos: List<Int>? = null,

)

