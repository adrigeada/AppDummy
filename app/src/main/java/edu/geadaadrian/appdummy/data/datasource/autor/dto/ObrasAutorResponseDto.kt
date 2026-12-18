package edu.geadaadrian.appdummy.data.datasource.autor.dto

import com.google.gson.annotations.SerializedName

data class ObrasAutorResponseDto(
    //@SerializedName("size") val total: Int? = null,
    @SerializedName("entries") val obras: List<ObraDto>? = null
)

data class ObraDto(
    //@SerializedName("key") val key: String? = null,     // "/works/OL...W"
    @SerializedName("title") val titulo: String? = null
)