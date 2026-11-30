package dev.redfox.morsel.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrCard
import dev.redfox.bedrock.components.BrChip
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrSheet
import dev.redfox.bedrock.components.BrSpinner
import dev.redfox.bedrock.components.BrTextField
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.EmptyState
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.SectionHeader
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.R
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.ui.components.AddFoodSheet
import dev.redfox.morsel.ui.components.CustomFoodSheet
import dev.redfox.morsel.ui.components.FoodRow

private val StartHere = listOf(
    "Steamed rice",
    "Masoor dal",
    "Masala dosa",
    "Idli",
    "Chicken biryani, Bengaluru",
    "Phuchka",
    "Filter coffee",
    "Chicken wings",
    "Paneer tikka",
    "Maggi Masala noodles",
    "Parle-G biscuits",
    "Cadbury 5 Star",
    "Curd",
)

@Composable
fun SearchScreen(
    pendingMeal: MealType?,
    onMealConsumed: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val context = LocalContext.current

    LaunchedEffect(pendingMeal) {
        if (pendingMeal != null) {
            viewModel.setMeal(pendingMeal)
            onMealConsumed()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SearchEffect.ShowToast -> onToast(effect.message)
            }
        }
    }

    val scan: () -> Unit = {
        // Build the scanner only when the button is pressed. Besides being faster, this keeps a
        // broken or unavailable Play Services scanner from taking down the whole Search screen.
        val scanner = try {
            GmsBarcodeScanning.getClient(
                context,
                GmsBarcodeScannerOptions.Builder()
                    .enableAutoZoom()
                    .allowManualInput()
                    .build(),
            )
        } catch (error: Exception) {
            viewModel.scannerFailed(error.message ?: "The barcode scanner is not available on this phone.")
            null
        }
        if (scanner != null) {
            try {
                scanner.startScan()
                    .addOnSuccessListener { barcode ->
                        barcode.rawValue?.let(viewModel::lookupBarcode)
                            ?: viewModel.scannerFailed("No barcode was read. Try again with the pack flat.")
                    }
                    .addOnFailureListener { error ->
                        viewModel.scannerFailed(
                            error.message?.takeIf { it.isNotBlank() }
                                ?: "The scanner closed before reading a barcode."
                        )
                    }
            } catch (error: Exception) {
                viewModel.scannerFailed(error.message ?: "The barcode scanner could not start.")
            }
        }
    }

    BrPage(
        title = "Find food",
        subtitle = "Bengali home, Bengaluru plates, pub nights.",
        bottomPadding = brNavClearance() + 16.dp,
        actions = {
            BrIconButton(
                icon = painterResource(R.drawable.ic_scan_barcode),
                contentDescription = "Scan a barcode",
                onClick = scan,
                variant = IconButtonVariant.Glass,
            )
            BrIconButton(
                icon = rememberVectorPainter(Icons.Rounded.Add),
                contentDescription = "Add a food",
                onClick = { viewModel.showCustomFood() },
                variant = IconButtonVariant.Glass,
            )
        },
    ) {
        item(key = "search") {
            BrTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter, vertical = BrSpacing.XS),
                placeholder = "Search food",
                leadingIcon = rememberVectorPainter(Icons.Rounded.Search),
                singleLine = true,
            )
        }
        item(key = "filters") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = BrSpacing.Gutter)
                    .padding(top = BrSpacing.M, bottom = BrSpacing.S),
                horizontalArrangement = Arrangement.spacedBy(BrSpacing.S),
            ) {
                BrChip(
                    label = "All",
                    selected = state.category == null,
                    onClick = { viewModel.setCategory(null) },
                )
                FoodCategory.entries.forEach { category ->
                    if (category != FoodCategory.CUSTOM || state.allFoods.any { it.category == category }) {
                        BrChip(
                            label = category.label,
                            selected = state.category == category,
                            onClick = {
                                viewModel.setCategory(if (state.category == category) null else category)
                            },
                        )
                    }
                }
            }
        }

        if (state.query.isBlank() && state.category == null) {
            if (state.recentFoods.isNotEmpty()) {
                item(key = "recent_header") {
                    Box(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M)) {
                        SectionHeader(title = "Recent")
                    }
                }
                items(state.recentFoods, key = { "recent_${it.id}" }) { food ->
                    FoodCard(food = food, onClick = { viewModel.openFood(food) })
                }
            }
            item(key = "start_header") {
                Box(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M)) {
                    SectionHeader(title = "Start here")
                }
            }
            // Curated starters must win over a same-named packaged product from the large import.
            val allByName = state.allFoods.associateBy { it.name }
            val curatedByName = state.allFoods
                .filter { it.source != "Open Food Facts" }
                .associateBy { it.name }
            val recentIds = state.recentFoods.map { it.id }.toSet()
            items(
                StartHere.mapNotNull { curatedByName[it] ?: allByName[it] }
                    .filter { it.id !in recentIds },
                key = { "start_${it.id}" },
            ) { food ->
                FoodCard(food = food, onClick = { viewModel.openFood(food) })
            }
            item(key = "browse_hint") {
                Text(
                    "Pick a shelf above, or search for anything. ${state.allFoods.size} foods are already inside.",
                    style = type.caption,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M, bottom = BrSpacing.XXL),
                )
            }
        } else {
            item(key = "results_header") {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = BrSpacing.Gutter)
                        .padding(top = BrSpacing.L, bottom = BrSpacing.S),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        if (state.query.isNotBlank()) "Results" else state.category?.label ?: "Foods",
                        style = type.label,
                        color = colors.textSecondary,
                    )
                    Text(
                        if (state.visibleFoods.size == 1) "1 food" else "${state.visibleFoods.size} foods",
                        style = type.caption,
                        color = colors.textTertiary,
                    )
                }
            }
            if (state.visibleFoods.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = rememberVectorPainter(Icons.Rounded.SearchOff),
                        title = "Nothing matched",
                        message = "Try a local name, or add the dish yourself with the calories you use.",
                        actionLabel = "Add a food",
                        onAction = { viewModel.showCustomFood() },
                    )
                }
            } else {
                items(state.visibleFoods, key = { it.id }) { food ->
                    FoodCard(food = food, onClick = { viewModel.openFood(food) })
                }
                item(key = "result_note") {
                    Text(
                        "Tap a food for the portion and meal. Lab is a measured IFCT value, Recipe is the INDB dish database, Label is a packet, and Estimate is a kitchen plate.",
                        style = type.caption,
                        color = colors.textTertiary,
                        modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M, bottom = BrSpacing.XXL),
                    )
                }
            }
        }
    }

    AddFoodSheet(
        food = state.selectedFood,
        visible = state.addSheetVisible,
        meal = state.meal,
        servings = state.servings,
        onDismiss = viewModel::dismissAddFood,
        onMealChange = viewModel::setMeal,
        onServingsChange = viewModel::setServings,
        onAdd = viewModel::confirmAdd,
    )

    CustomFoodSheet(
        visible = state.customSheetVisible,
        prefillBarcode = state.customBarcode,
        onDismiss = viewModel::dismissCustomFood,
        onSave = viewModel::saveCustomFood,
    )

    BarcodeStatusSheet(
        state = state.barcodeState,
        onDismiss = viewModel::dismissBarcodeState,
        onRetry = viewModel::retryBarcode,
        onAddManually = { code -> viewModel.addFromBarcode(code) },
        onAddWithoutCode = { viewModel.showCustomFood() },
    )
}

@Composable
private fun FoodCard(food: Food, onClick: () -> Unit) {
    BrCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BrSpacing.Gutter, vertical = BrSpacing.XS),
        shape = dev.redfox.morsel.ui.theme.MorselShapes.Card,
        contentPadding = PaddingValues(0.dp),
    ) {
        FoodRow(food = food, onClick = onClick, showDivider = false)
    }
}

@Composable
private fun BarcodeStatusSheet(
    state: BarcodeUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onAddManually: (String) -> Unit,
    onAddWithoutCode: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val visible = state !is BarcodeUiState.Idle
    val title = when (state) {
        BarcodeUiState.Idle -> ""
        is BarcodeUiState.LookingUp -> "Looking up"
        is BarcodeUiState.NotFound -> "No match yet"
        is BarcodeUiState.Failed -> "Lookup failed"
    }
    BrSheet(visible = visible, onDismiss = onDismiss, title = title) {
        when (state) {
            BarcodeUiState.Idle -> Unit
            is BarcodeUiState.LookingUp -> {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = BrSpacing.L),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BrSpacing.L),
                ) {
                    BrSpinner(size = 28.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Asking Open Food Facts", style = type.body, color = colors.textPrimary)
                        Text(state.code, style = type.caption, color = colors.textTertiary)
                    }
                }
                Text(
                    "Only the barcode leaves your phone. Nothing from your log is sent.",
                    style = type.caption,
                    color = colors.textTertiary,
                )
                Spacer(Modifier.height(BrSpacing.L))
            }
            is BarcodeUiState.NotFound -> {
                Text(
                    "Open Food Facts doesn't have this one yet. You can add it from the packet in a few seconds; it stays in your library for next time.",
                    style = type.body,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(BrSpacing.L))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BrSpacing.S)) {
                    BrButton(
                        text = "Close",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.Tonal,
                        size = ButtonSize.Medium,
                    )
                    BrButton(
                        text = "Add from label",
                        onClick = { onAddManually(state.code) },
                        modifier = Modifier.weight(1f),
                        size = ButtonSize.Medium,
                    )
                }
            }
            is BarcodeUiState.Failed -> {
                Text(state.message, style = type.body, color = colors.textSecondary)
                Spacer(Modifier.height(BrSpacing.L))
                if (state.code != null) {
                    BrButton(
                        text = "Try again",
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth(),
                        size = ButtonSize.Medium,
                    )
                    Spacer(Modifier.height(BrSpacing.S))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BrSpacing.S)) {
                    BrButton(
                        text = "Close",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        variant = ButtonVariant.Tonal,
                        size = ButtonSize.Medium,
                    )
                    BrButton(
                        text = "Add manually",
                        onClick = onAddWithoutCode,
                        modifier = Modifier.weight(1f),
                        size = ButtonSize.Medium,
                    )
                }
            }
        }
    }
}
