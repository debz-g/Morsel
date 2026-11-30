package dev.redfox.morsel.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.morsel.domain.model.UserProfile
import dev.redfox.morsel.domain.repository.ProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RootUiState(
    val profile: UserProfile? = null,
)

@HiltViewModel
class RootViewModel @Inject constructor(
    profileRepository: ProfileRepository,
) : ViewModel() {
    val uiState: StateFlow<RootUiState> = profileRepository.profile
        .map { RootUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RootUiState())
}
