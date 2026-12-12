package edu.geadaadrian.appdummy.data.datasource.remote.autor

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type

data class AutorDto(
    @SerializedName("key")
    val key: String? = null,

    @SerializedName("personal_name")
    val name: String? = null,

    @SerializedName("birth_date")
    val birth_date: String? = null,

    @JsonAdapter(BioGsonDeserializer::class)
    val bio: Any? = null,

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
