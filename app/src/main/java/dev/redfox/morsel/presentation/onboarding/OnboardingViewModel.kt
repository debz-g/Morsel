package dev.redfox.morsel.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.morsel.domain.repository.ProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val target: String = "2155",
    val height: String = "186",
    val weight: String = "117",
    val age: String = "25",
    val isSaving: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun setTarget(value: String) = _uiState.update { it.copy(target = value.filter(Char::isDigit).take(4), error = null) }
    fun setHeight(value: String) = _uiState.update { it.copy(height = value.filter(Char::isDigit).take(3), error = null) }
    fun setWeight(value: String) = _uiState.update { it.copy(weight = value.filter { ch -> ch.isDigit() || ch == '.' }.take(5), error = null) }
    fun setAge(value: String) = _uiState.update { it.copy(age = value.filter(Char::isDigit).take(3), error = null) }

    fun start() {
        val current = _uiState.value
        val target = current.target.toIntOrNull()
        val height = current.height.toIntOrNull()
        val weight = current.weight.toDoubleOrNull()
        val age = current.age.toIntOrNull()
        val error = when {
            target == null || target !in 800..6000 -> "Enter a daily target between 800 and 6,000 kcal."
            height == null || height !in 80..250 -> "Enter your height in centimetres."
            weight == null || weight !in 25.0..400.0 -> "Enter your weight in kilograms."
            age == null || age !in 13..120 -> "Enter a valid age."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            profileRepository.completeOnboarding(
                targetKcal = target!!,
                heightCm = height!!,
                weightKg = weight!!,
                age = age!!,
            )
        }
    }
}
