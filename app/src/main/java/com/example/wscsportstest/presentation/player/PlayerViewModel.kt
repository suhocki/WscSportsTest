package com.example.wscsportstest.presentation.player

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
class PlayerViewModel @Inject constructor(
    private val repository: WscRepository
) : ViewModel() {

    private val _match = MutableStateFlow<Match?>(null)
    val match: StateFlow<Match?> = _match.asStateFlow()

    fun loadMatch(matchId: String) {
        viewModelScope.launch {
            // In a real app, we might have a getMatchById in repository
            // For now, we fetch all and find the one. Repository caching will handle this.
            val allMatches = repository.getMatchesGroupedByLeague().values.flatten()
            _match.value = allMatches.find { it.id == matchId }
        }
    }
}
