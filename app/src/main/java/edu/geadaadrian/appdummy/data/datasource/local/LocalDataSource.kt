package edu.geadaadrian.appdummy.data.datasource.local

import edu.geadaadrian.appdummy.data.datasource.autor.AutoresDao
import edu.geadaadrian.appdummy.data.model.Autor
import edu.geadaadrian.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val dao: LibrosDao, private val autorDao: AutoresDao) {
    // Consultas reactivas — exponen el Flow del DAO
    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()
    fun observarPorTitulo(busqueda: String): Flow<List<Libro>> =
        dao.observarPorTitulo(busqueda)

    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)

    // Escritura — delega directamente en el DAO
    suspend fun upsertConservandoFavorito(libros: List<Libro>, instante: Long) =
        dao.upsertConservandoFavorito(libros, instante)

    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)
    suspend fun insertarIgnorando(libros: List<Libro>) = dao.insertarIgnorando(libros)
    suspend fun obtenerNombresAutores(): List<String>? = dao.obtenerAutores()
    suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)

    suspend fun guardar(libro: Libro) = dao.upsert(libro)

    //T6 Sincronización
    suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> =
        dao.obtenerCaducados(anteriorA, maximo)

    fun observarUltimaSincronizacion(): Flow<Long?> =
        dao.observarUltimaSincronizacion()

    suspend fun marcarComprobado(id: String, instante: Long) =
        dao.marcarComprobado(id, instante)

    suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) =
        dao.actualizarDesdeRed(
            id,
            datos.titulo,
            datos.autor,
            datos.year,
            datos.isbn,
            datos.cover,
            actualizadoEn = instante,
            idAutor = datos.idAutor
        )

    suspend fun actualizarPortadaLocal(id: String, ruta: String?) =
        dao.actualizarPortadaLocal(id, ruta)

    //AUTORES

    suspend fun guardarAutor(autor: Autor) =
        autorDao.guardar(autor)

    suspend fun obtenerAutor(key: String): Autor? =
        autorDao.obtener(key)

    fun observarAutor(key: String): Flow<Autor?> =
        autorDao.observar(key)

}