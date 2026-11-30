package dev.redfox.katori.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.redfox.katori.domain.model.BarcodeLookupResult
import dev.redfox.katori.domain.model.Food
import dev.redfox.katori.domain.model.FoodCategory
import dev.redfox.katori.domain.model.MealType
import dev.redfox.katori.domain.repository.FoodRepository
import dev.redfox.katori.domain.repository.LogRepository
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface BarcodeUiState {
    data object Idle : BarcodeUiState
    data class LookingUp(val code: String) : BarcodeUiState
    data class NotFound(val code: String) : BarcodeUiState
    data class Failed(val code: String?, val message: String) : BarcodeUiState
}

data class SearchUiState(
    val allFoods: List<Food> = emptyList(),
    val recentFoods: List<Food> = emptyList(),
    val visibleFoods: List<Food> = emptyList(),
    val query: String = "",
    val category: FoodCategory? = null,
    val isLoading: Boolean = true,
    val selectedFood: Food? = null,
    val addSheetVisible: Boolean = false,
    val customSheetVisible: Boolean = false,
    val customBarcode: String? = null,
    val servings: Double = 1.0,
    val meal: MealType = MealType.forTime(),
    val barcodeState: BarcodeUiState = BarcodeUiState.Idle,
)

sealed interface SearchEffect {
    data class ShowToast(val message: String) : SearchEffect
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val foodRepository: FoodRepository,
    private val logRepository: LogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    private val effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effect = effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            foodRepository.observeAll().collect { foods ->
                _uiState.update { state ->
                    state.copy(
                        allFoods = foods,
                        visibleFoods = FoodSearch.filter(foods, state.query, state.category),
                        isLoading = false,
                    )
                }
            }
        }
        viewModelScope.launch {
            foodRepository.observeRecent().collect { recent ->
                _uiState.update { it.copy(recentFoods = recent) }
            }
        }
    }

    fun setQuery(query: String) = _uiState.update { state ->
        state.copy(query = query, visibleFoods = FoodSearch.filter(state.allFoods, query, state.category))
    }

    fun setCategory(category: FoodCategory?) = _uiState.update { state ->
        state.copy(category = category, visibleFoods = FoodSearch.filter(state.allFoods, state.query, category))
    }

    fun setMeal(meal: MealType) = _uiState.update { it.copy(meal = meal) }

    fun openFood(food: Food) = _uiState.update {
        it.copy(selectedFood = food, servings = 1.0, addSheetVisible = true)
    }

    fun dismissAddFood() = _uiState.update { it.copy(addSheetVisible = false, selectedFood = null) }

    fun setServings(servings: Double) = _uiState.update { it.copy(servings = servings.coerceIn(0.5, 10.0)) }

    fun confirmAdd() {
        val state = _uiState.value
        val food = state.selectedFood ?: return
        viewModelScope.launch {
            logRepository.add(food, state.meal, state.servings, LocalDate.now())
            _uiState.update { it.copy(addSheetVisible = false, selectedFood = null, servings = 1.0) }
            effects.send(SearchEffect.ShowToast("Added ${food.name} to ${state.meal.label.lowercase()}"))
        }
    }

    fun showCustomFood(barcode: String? = null) = _uiState.update {
        it.copy(customSheetVisible = true, customBarcode = barcode, barcodeState = BarcodeUiState.Idle)
    }

    fun dismissCustomFood() = _uiState.update { it.copy(customSheetVisible = false, customBarcode = null) }

    fun saveCustomFood(name: String, localName: String?, serving: String, kcal: Int, barcode: String?) {
        viewModelScope.launch {
            val food = foodRepository.addCustom(name, localName, serving, kcal, barcode)
            _uiState.update {
                it.copy(
                    customSheetVisible = false,
                    customBarcode = null,
                    selectedFood = food,
                    servings = 1.0,
                    addSheetVisible = true,
                )
            }
        }
    }

    fun lookupBarcode(code: String) {
        if (code.isBlank()) return
        _uiState.update { it.copy(barcodeState = BarcodeUiState.LookingUp(code)) }
        viewModelScope.launch {
            when (val result = foodRepository.lookupBarcode(code)) {
                is BarcodeLookupResult.Found -> _uiState.update {
                    it.copy(
                        barcodeState = BarcodeUiState.Idle,
                        selectedFood = result.food,
                        servings = 1.0,
                        addSheetVisible = true,
                    )
                }
                BarcodeLookupResult.NotFound -> _uiState.update {
                    it.copy(barcodeState = BarcodeUiState.NotFound(code))
                }
                is BarcodeLookupResult.Failed -> _uiState.update {
                    it.copy(barcodeState = BarcodeUiState.Failed(code, result.message))
                }
            }
        }
    }

    fun scannerFailed(message: String) {
        _uiState.update { it.copy(barcodeState = BarcodeUiState.Failed(null, message)) }
    }

    fun dismissBarcodeState() = _uiState.update { it.copy(barcodeState = BarcodeUiState.Idle) }

    fun addFromBarcode(code: String) {
        _uiState.update { it.copy(barcodeState = BarcodeUiState.Idle, customSheetVisible = true, customBarcode = code) }
    }

    fun retryBarcode() {
        val code = when (val current = _uiState.value.barcodeState) {
            is BarcodeUiState.Failed -> current.code
            else -> null
        } ?: return
        lookupBarcode(code)
    }
}
