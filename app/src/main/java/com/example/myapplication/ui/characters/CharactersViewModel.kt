package com.example.myapplication.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.CharacterRepository
import com.example.myapplication.data.model.CharacterStatus
import com.example.myapplication.data.model.LoadError
import com.example.myapplication.data.model.LoadException
import com.example.myapplication.data.remote.NetworkModule
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharactersViewModel(private val repository: CharacterRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    private val _statusFilter = MutableStateFlow<CharacterStatus?>(null)
    val statusFilter: StateFlow<CharacterStatus?> = _statusFilter.asStateFlow()

    private var nextPage: Int? = FIRST_PAGE
    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun onStatusFilterChange(status: CharacterStatus?) {
        if (status == _statusFilter.value) return
        _statusFilter.value = status
        refresh()
    }

    fun refresh() {
        // A filter change must not be overwritten by a late response for the old filter.
        loadJob?.cancel()
        _uiState.value = CharactersUiState.Loading
        loadJob = viewModelScope.launch {
            repository.getCharacters(FIRST_PAGE, _statusFilter.value)
                .onSuccess { page ->
                    nextPage = page.nextPage
                    _uiState.value = CharactersUiState.Success(
                        characters = page.characters,
                        endReached = page.nextPage == null,
                    )
                }
                .onFailure { _uiState.value = CharactersUiState.Error(it.toLoadError()) }
        }
    }

    fun loadMore() {
        val current = _uiState.value as? CharactersUiState.Success ?: return
        val page = nextPage ?: return
        if (current.isLoadingMore) return

        _uiState.value = current.copy(isLoadingMore = true, loadMoreError = null)
        loadJob = viewModelScope.launch {
            repository.getCharacters(page, _statusFilter.value)
                .onSuccess { result ->
                    nextPage = result.nextPage
                    _uiState.value = current.copy(
                        characters = current.characters + result.characters,
                        endReached = result.nextPage == null,
                    )
                }
                .onFailure {
                    _uiState.value = current.copy(loadMoreError = it.toLoadError())
                }
        }
    }

    private fun Throwable.toLoadError(): LoadError =
        (this as? LoadException)?.error ?: LoadError.UNKNOWN

    companion object {
        private const val FIRST_PAGE = 1

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { CharactersViewModel(CharacterRepository(NetworkModule.api)) }
        }
    }
}
