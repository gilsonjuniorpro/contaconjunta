package com.contaconjunta.core.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.demo.domain.DemoProfile
import com.contaconjunta.core.demo.domain.DemoSessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DemoSessionUiState(
    val isLoading: Boolean = true,
    val activeProfile: DemoProfile? = null,
)

@HiltViewModel
class DemoSessionViewModel @Inject constructor(
    private val demoSessionRepository: DemoSessionRepository,
) : ViewModel() {

    val uiState: StateFlow<DemoSessionUiState> = demoSessionRepository.activeProfile
        .map { profile ->
            DemoSessionUiState(
                isLoading = false,
                activeProfile = profile,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DemoSessionUiState(),
        )

    fun clearProfile() {
        viewModelScope.launch {
            demoSessionRepository.clearProfile()
        }
    }
}
