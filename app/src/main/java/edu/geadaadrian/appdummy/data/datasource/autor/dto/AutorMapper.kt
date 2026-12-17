package edu.geadaadrian.appdummy.data.datasource.autor.dto

import edu.geadaadrian.appdummy.data.datasource.remote.OpenLibrary
import edu.geadaadrian.appdummy.data.model.Autor

fun AutorDto.toAutor(): Autor? {
    val idAutor = key?.substringAfterLast('/') ?: return null
    val nombreAutor = name?.takeIf { it.isNotBlank() } ?: return null

    return Autor(
        id = idAutor,
        nombre = nombreAutor,
        fechaNacimiento = birthDate?.takeIf { it.isNotBlank() },
        fechaFallecimiento = deathDate?.takeIf { it.isNotBlank() },
        biografia = bio?.trim()?.takeIf { it.isNotBlank() },
        foto = photos.orEmpty().firstNotNullOfOrNull { OpenLibrary.urlFotoAutor(it) },
        actualizadoEn = System.currentTimeMillis()
    )
}

fun ObrasAutorResponseDto.toTitulos(): List<String> {
    return obras.orEmpty()
        .mapNotNull { it.titulo?.trim() }
        .filter {it.isNotBlank() }
        .distinct()
}