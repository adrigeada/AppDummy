package edu.geadaadrian.appdummy.data.datasource.remote

object OpenLibrary {

    const val BASE_URL = "https://openlibrary.org/"
    const val COVERS_URL = "https://covers.openlibrary.org/b/" //b para portadas
    const val AUTHOR_PHOTOS_URL = "https://covers.openlibrary.org/a/" //a para fotos de autores

    // Campos que se solicitan al servidor: reduce drásticamente el tamaño de la respuesta
    const val CAMPOS = "key,title,author_name,first_publish_year,isbn,cover_i,author_key"

    // Identifica la app ante Open Library (triplica el límite de peticiones)
    const val USER_AGENT = "AppDummy/1.0 (fotosgeada@gmail.com)"

    // Tamaños disponibles: S (small), M (medium), L (large)
    // ?default=false hace que el servidor devuelva 404 en lugar de una imagen en blanco,
    // lo que permite a Coil mostrar la imagen de error en vez de un rectángulo vacío
    fun urlCaratulaPorId(coverId: Int?, tamanyo: String = "L"): String? =
        coverId?.let { "${COVERS_URL}id/$it-$tamanyo.jpg?default=false" }

    fun urlCaratulaPorIsbn(isbn: String?, tamanyo: String = "L"): String? =
        isbn?.takeIf { it.isNotBlank() }
            ?.let { "${COVERS_URL}isbn/$it-$tamanyo.jpg?default=false" }

    fun urlFotoAutor(fotoId: Int?, tamanyo: String = "L"): String? =
        fotoId?.takeIf { it >= 0 } //Puede devolver -1 si no hay foto
            ?.let { "${AUTHOR_PHOTOS_URL}id/$it-$tamanyo.jpg?default=false" }

}
