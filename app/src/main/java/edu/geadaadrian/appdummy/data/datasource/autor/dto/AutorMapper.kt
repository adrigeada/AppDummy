package edu.geadaadrian.appdummy.data.datasource.autor.dto

import edu.geadaadrian.appdummy.data.datasource.remote.OpenLibrary
import edu.geadaadrian.appdummy.data.model.Autor
import com.google.gson.JsonElement

fun AutorDto.toAutor(): Autor? {
    val idAutor = key?.substringAfterLast('/') ?: return null
    val nombreAutor = name?.takeIf { it.isNotBlank() } ?: return null

    return Autor(
        id = idAutor,
        nombre = nombreAutor,
        fechaNacimiento = birthDate?.takeIf { it.isNotBlank() },
        fechaFallecimiento = deathDate?.takeIf { it.isNotBlank() },
        biografia = extraerTextoBio(bio),
        foto =  OpenLibrary.urlFotoAutor(cogerPrimeraFotoValida(photos)),
        actualizadoEn = System.currentTimeMillis()
    )
}

private fun extraerTextoBio(bio: JsonElement?): String? {
    return when {
        bio == null || bio.isJsonNull -> null
        bio.isJsonPrimitive && bio.asJsonPrimitive.isString -> bio.asString.takeIf { it.isNotBlank() } //Si viene un String en el JsonElement, String es un JsonPrimitive
        bio.isJsonObject -> bio.asJsonObject.get("value") //Cogemos el campo "value" del objeto JSON
            ?.takeIf { !it.isJsonNull && it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString //value dentro del JSON bio puede ser null o no ser un String
        else -> null
    }
}

private fun cogerPrimeraFotoValida(photos: List<Int>?): Int? {
    return photos
        ?.filter { it > 0 } //La API devuelve -1 si no hay foto, así que filtramos esos valores
        ?.firstOrNull() //Cogemos la primera foto válida, si hay alguna
}

fun ObrasAutorResponseDto.toTitulos(): List<String> {
    return obras.orEmpty()
        .mapNotNull { it.titulo?.trim() }
        .filter {it.isNotBlank() }
        .distinct()
}