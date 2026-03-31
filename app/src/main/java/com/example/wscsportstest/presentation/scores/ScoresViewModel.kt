package com.example.wscsportstest.presentation.scores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wscsportstest.data.repository.WscRepository
import com.example.wscsportstest.domain.model.Match
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScoresViewModel @Inject constructor(
    private val repository: WscRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScoresUiState>(ScoresUiState.Loading)
    val uiState: StateFlow<ScoresUiState> = _uiState.asStateFlow()

    init {
        fetchScores()
    }

    fun fetchScores() {
        viewModelScope.launch {
            _uiState.value = ScoresUiState.Loading
            try {
                val groupedMatches = repository.getMatchesGroupedByLeague()
                _uiState.value = ScoresUiState.Success(groupedMatches)
            } catch (e: Exception) {
                _uiState.value = ScoresUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class ScoresUiState {
    object Loading : ScoresUiState()
    data class Success(val groupedMatches: Map<String, List<Match>>) : ScoresUiState()
    data class Error(val message: String) : ScoresUiState()
}
