package com.example.myapplication.data.model

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val gender: String,
    val location: String,
    val imageUrl: String,
    val episodeCount: Int,
)

enum class CharacterStatus(val apiValue: String) {
    ALIVE("alive"),
    DEAD("dead"),
    UNKNOWN("unknown");

    companion object {
        fun fromApi(value: String): CharacterStatus =
            entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) } ?: UNKNOWN
    }
}

data class CharactersPage(
    val characters: List<Character>,
    val nextPage: Int?,
)
