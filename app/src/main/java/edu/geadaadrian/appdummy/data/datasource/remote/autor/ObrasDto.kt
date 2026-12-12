package edu.geadaadrian.appdummy.data.datasource.remote.autor
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import java.lang.reflect.Type

data class ObrasDto(
    @JsonAdapter(TitulosDesdeEntriesDeserializer::class)
    val obras: List<String>? = null
)

class TitulosDesdeEntriesDeserializer : JsonDeserializer<List<String>?> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): List<String>? {
        val entries = json?.asJsonObject?.getAsJsonArray("entries") ?: return null
        return entries.mapNotNull { item ->
            item.asJsonObject?.get("title")?.takeIf { !it.isJsonNull }?.asString
        }
    }
}

