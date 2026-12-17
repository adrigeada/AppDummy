package edu.geadaadrian.appdummy.data.datasource.autor.dto

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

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
    @JsonAdapter(BioGsonDeserializer::class)
    val bio: String? = null,

    //Lista de ids de fotos. Las -1 indican que no hay foto disponible.
    @SerializedName("photos")
    val photos: List<Int>? = null,

)

class BioGsonDeserializer : JsonDeserializer<String> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): String? {
        if (json == null || json.isJsonNull) return null

        return when {
            json.isJsonPrimitive -> json.asString
            json.isJsonObject -> json.asJsonObject.get("value")?.asString
            else -> null
        }
    }
}
