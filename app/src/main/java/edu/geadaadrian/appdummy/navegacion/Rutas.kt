package edu.geadaadrian.appdummy.navegacion
import kotlinx.serialization.Serializable

@Serializable data object Inicio
@Serializable data object Listado
@Serializable data class Detalle(val id: String)
@Serializable data object Favoritos

@Serializable data object Permisos

@Serializable data object NuevoLibro

@Serializable data class Camara(val libroId: String)

@Serializable data object Reproductor

@Serializable data class Autor(val autorId: String?)