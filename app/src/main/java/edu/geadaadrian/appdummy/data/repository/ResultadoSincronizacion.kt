package edu.geadaadrian.appdummy.data.repository

// Resumen de lo ocurrido durante una sincronización. NO contiene libros: los datos
// viajan a la UI por el Flow de Room, no por este objeto.
data class ResultadoSincronizacion(
    val actualizados: Int = 0,   // libros cuyos datos ha devuelto la API
    val sinCambios: Int = 0,     // libros comprobados sin resultado en la API
    val error: String? = null    // mensaje si la sincronización se interrumpió
) {
    val comprobados: Int get() = actualizados + sinCambios
    val haFallado: Boolean get() = error != null

    fun mensaje(): String = when {
        this.haFallado == true -> this.error ?: "No se ha podido sincronizar."
        this.comprobados == 0 -> "La biblioteca ya está actualizada."
        this.actualizados == 0 -> "Comprobados ${this.comprobados} libros, sin cambios."
        else -> "Actualizados ${this.actualizados} de ${this.comprobados} libros."
    }
}