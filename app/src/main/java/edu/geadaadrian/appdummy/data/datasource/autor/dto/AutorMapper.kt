package edu.geadaadrian.appdummy.data.datasource.autor.dto

import edu.geadaadrian.appdummy.data.model.Autor

fun AutorDto.toAutor(respuestaObras: ObrasAutorResponseDto): Autor? {
    val idAutor = key ?: return null
    val nombreAutor = name?.takeIf { it.isNotBlank() } ?: return null

    val titulos = respuestaObras.obras.orEmpty()
        .mapNotNull { it.titulo?.trim() }
        .filter { it.isNotBlank() }
        .distinct()

    return Autor(
        id = idAutor.substringAfterLast('/'),
        nombre = nombreAutor,
        fechaNacimiento = birthDate,
        biografia = bio?.toString(),
        foto = photos?.firstOrNull()?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" },
        obras = titulos,
        actualizadoEn = System.currentTimeMillis()
    )
}