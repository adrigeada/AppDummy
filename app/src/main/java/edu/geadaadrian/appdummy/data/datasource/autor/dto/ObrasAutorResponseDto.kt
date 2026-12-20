package edu.geadaadrian.appdummy.data.datasource.autor.dto

import com.google.gson.annotations.SerializedName

data class ObrasAutorResponseDto(
    @SerializedName("entries") val obras: List<ObraDto>? = null
)

data class ObraDto(
    @SerializedName("title") val titulo: String? = null
)