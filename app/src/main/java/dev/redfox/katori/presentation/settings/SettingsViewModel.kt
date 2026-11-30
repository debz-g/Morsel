package dev.redfox.katori.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.katori.domain.model.UserProfile
import dev.redfox.katori.domain.repository.ProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val profile: UserProfile? = null,
)

sealed interface SettingsEffect {
    data class ShowToast(val message: String) : SettingsEffect
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = profileRepository.profile
        .map { SettingsUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    private val effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effect = effects.receiveAsFlow()

    fun save(targetKcal: Int, heightCm: Int, weightKg: Double, age: Int) {
        viewModelScope.launch {
            profileRepository.updateTarget(targetKcal)
            profileRepository.updateProfile(heightCm, weightKg, age)
            effects.send(SettingsEffect.ShowToast("Your numbers are updated"))
        }
    }
}
