package com.example.myapplication.data.remote

import com.google.gson.annotations.SerializedName

data class CharactersResponseDto(
    @SerializedName("info") val info: PageInfoDto,
    @SerializedName("results") val results: List<CharacterDto>,
)

data class PageInfoDto(
    @SerializedName("count") val count: Int,
    @SerializedName("pages") val pages: Int,
    @SerializedName("next") val next: String?,
    @SerializedName("prev") val prev: String?,
)

data class CharacterDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("status") val status: String,
    @SerializedName("species") val species: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("location") val location: LocationDto,
    @SerializedName("image") val image: String,
    @SerializedName("episode") val episode: List<String>,
)

data class LocationDto(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String,
)
