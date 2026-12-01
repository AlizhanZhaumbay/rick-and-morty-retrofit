package com.example.myapplication.ui.characters

import com.example.myapplication.data.model.Character
import com.example.myapplication.data.model.LoadError

sealed interface CharactersUiState {
    data object Loading : CharactersUiState

    data class Error(val error: LoadError) : CharactersUiState

    data class Success(
        val characters: List<Character>,
        val isLoadingMore: Boolean = false,
        val loadMoreError: LoadError? = null,
        val endReached: Boolean = false,
    ) : CharactersUiState
}
