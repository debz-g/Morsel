package dev.redfox.morsel.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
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
import dev.redfox.bedrock.components.ListGroup
import dev.redfox.bedrock.components.ListRow
import dev.redfox.bedrock.effects.pressable
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.R
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.presentation.common.formatKcal
import dev.redfox.morsel.ui.components.AddFoodSheet
import dev.redfox.morsel.ui.components.CategoryTile
import dev.redfox.morsel.ui.components.CustomFoodSheet
import dev.redfox.morsel.ui.components.FoodRow
import dev.redfox.morsel.ui.theme.MorselShapes

private val StartHere = listOf(
    "Cadbury 5 Star",
    "Masala dosa",
    "Steamed rice",
    "Masoor dal",
    "Idli",
    "Maggi Masala noodles",
    "Parle-G biscuits",
    "Filter coffee",
    "Chicken biryani, Bengaluru",
    "Phuchka",
    "Chicken wings",
    "Paneer tikka",
    "Curd",
)

@OptIn(ExperimentalLayoutApi::class)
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
            FlowRow(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BrSpacing.Gutter)
                    .padding(top = BrSpacing.M, bottom = BrSpacing.S),
                horizontalArrangement = Arrangement.spacedBy(BrSpacing.S),
                verticalArrangement = Arrangement.spacedBy(BrSpacing.S),
            ) {
                SearchScope.entries.forEach { scope ->
                    BrChip(
                        label = scope.label,
                        selected = state.scope == scope,
                        onClick = { viewModel.setScope(scope) },
                    )
                }
            }
        }

        if (state.query.isBlank()) {
            emptyQueryContent(state, viewModel)
        } else {
            resultsContent(state, viewModel)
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

    VariantSheet(
        group = state.selectedGroup,
        onDismiss = viewModel::dismissGroup,
        onPick = viewModel::pickVariant,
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

private fun LazyListScope.emptyQueryContent(state: SearchUiState, viewModel: SearchViewModel) {
    if (state.isLoading || state.allFoods.isEmpty()) {
        item(key = "library_loading") {
            Row(
                Modifier.padding(horizontal = BrSpacing.Gutter, vertical = BrSpacing.XL),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BrSpacing.M),
            ) {
                BrSpinner(size = 24.dp)
                Text(
                    "Loading the food library…",
                    style = BedrockTheme.typography.body,
                    color = BedrockTheme.colors.textSecondary,
                )
            }
        }
        return
    }
    val recent = state.recentFoods.filter { state.scope.accepts(it) }.take(4)
    val allByName = state.allFoods.associateBy { it.name }
    val curatedByName = state.allFoods
        .filter { it.source != "Open Food Facts" }
        .associateBy { it.name }
    val recentIds = recent.map { it.id }.toSet()
    val starts = StartHere.mapNotNull { curatedByName[it] ?: allByName[it] }
        .filter { state.scope.accepts(it) && it.id !in recentIds }
        .take(8)

    if (recent.isNotEmpty()) {
        item(key = "recent_header") {
            Box(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M)) {
                Text(
                    "Recent",
                    style = BedrockTheme.typography.label,
                    color = BedrockTheme.colors.textSecondary,
                )
            }
        }
        items(recent, key = { "recent_${it.id}" }) { food ->
            FoodCard(food = food, onClick = { viewModel.openFood(food) })
        }
    }
    if (starts.isNotEmpty()) {
        item(key = "start_header") {
            Box(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M)) {
                Text(
                    "Start here",
                    style = BedrockTheme.typography.label,
                    color = BedrockTheme.colors.textSecondary,
                )
            }
        }
        items(starts, key = { "start_${it.id}" }) { food ->
            FoodCard(food = food, onClick = { viewModel.openFood(food) })
        }
    }
    if (recent.isEmpty() && starts.isEmpty()) {
        item(key = "scope_hint") {
            Text(
                text = when (state.scope) {
                    SearchScope.ALL -> "Search the library or scan a pack."
                    SearchScope.DISHES -> "Search dishes, or scan a packaged product."
                    SearchScope.PACKAGED -> "Search a pack, or scan its barcode."
                    SearchScope.INGREDIENTS -> "Search an ingredient by name."
                    SearchScope.MY_FOODS -> "You haven't added a food yet. Use + to create one."
                },
                style = BedrockTheme.typography.body,
                color = BedrockTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.XL),
            )
        }
    }
    item(key = "browse_hint") {
        Text(
            "Type a dish, brand, local name, or barcode. ${formatKcal(state.allFoods.size)} foods are inside.",
            style = BedrockTheme.typography.caption,
            color = BedrockTheme.colors.textTertiary,
            modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M, bottom = BrSpacing.XXL),
        )
    }
}

private fun LazyListScope.resultsContent(state: SearchUiState, viewModel: SearchViewModel) {
    val results = state.results
    item(key = "results_header") {
        Row(
            Modifier.fillMaxWidth()
                .padding(horizontal = BrSpacing.Gutter)
                .padding(top = BrSpacing.L, bottom = BrSpacing.S),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text("Results", style = BedrockTheme.typography.label, color = BedrockTheme.colors.textSecondary)
            Text(
                text = if (results.capped) "${formatKcal(results.totalMatches)}+" else formatKcal(results.totalMatches),
                style = BedrockTheme.typography.caption,
                color = BedrockTheme.colors.textTertiary,
            )
        }
    }
    if (results.isEmpty) {
        item(key = "empty") {
            EmptyState(
                icon = rememberVectorPainter(Icons.Rounded.SearchOff),
                title = "Nothing matched",
                message = "Try a shorter name, a brand, or a local name. You can also add the food yourself.",
                actionLabel = "Add a food",
                onAction = { viewModel.showCustomFood() },
            )
        }
        return
    }
    results.best?.let { best ->
        item(key = "best_header") {
            Text(
                "Best match",
                style = BedrockTheme.typography.label,
                color = BedrockTheme.colors.textSecondary,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M, bottom = BrSpacing.S),
            )
        }
        item(key = "best_${best.key}") {
            SearchResultCard(
                item = best,
                onFood = viewModel::openFood,
                onGroup = viewModel::openGroup,
            )
        }
    }
    results.sections.forEach { section ->
        item(key = "section_${section.kind.name}") {
            SearchSectionHeader(
                section = section,
                expanded = section.kind in state.expandedSections,
                onToggle = { viewModel.toggleSection(section.kind) },
            )
        }
        val expanded = section.kind in state.expandedSections
        val shown = if (expanded) section.items else section.items.take(4)
        items(shown, key = { it.key }) { item ->
            SearchResultCard(
                item = item,
                onFood = viewModel::openFood,
                onGroup = viewModel::openGroup,
            )
        }
    }
    item(key = "result_note") {
        Text(
            "Tap a food for the portion and meal. Lab is a measured IFCT value, Recipe is the INDB dish database, Label is a packet, and Estimate is a kitchen plate.",
            style = BedrockTheme.typography.caption,
            color = BedrockTheme.colors.textTertiary,
            modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M, bottom = BrSpacing.XXL),
        )
    }
}

@Composable
private fun SearchSectionHeader(
    section: SearchSection,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Row(
        Modifier.fillMaxWidth()
            .padding(horizontal = BrSpacing.Gutter)
            .padding(top = BrSpacing.L, bottom = BrSpacing.S),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Column {
            Text(section.kind.title, style = type.label, color = colors.textSecondary)
            Text(
                if (section.kind == SearchSectionKind.PACKAGED) {
                    "${section.total} product families"
                } else {
                    "${section.total} ${if (section.total == 1) "food" else "foods"}"
                },
                style = type.caption,
                color = colors.textTertiary,
            )
        }
        if (section.total > 4) {
            Text(
                if (expanded) "Show less" else "See all",
                style = type.caption,
                color = colors.accentSoft,
                modifier = Modifier
                    .pressable(pressedScale = 0.95f, onClick = onToggle)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun SearchResultCard(
    item: SearchItem,
    onFood: (Food) -> Unit,
    onGroup: (SearchItem.Group) -> Unit,
) {
    when (item) {
        is SearchItem.Single -> FoodCard(food = item.food, onClick = { onFood(item.food) })
        is SearchItem.Group -> GroupCard(group = item, onClick = { onGroup(item) })
    }
}

@Composable
private fun FoodCard(food: Food, onClick: () -> Unit) {
    BrCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BrSpacing.Gutter, vertical = BrSpacing.XS),
        shape = MorselShapes.Card,
        contentPadding = PaddingValues(0.dp),
    ) {
        FoodRow(food = food, onClick = onClick, showDivider = false)
    }
}

@Composable
private fun GroupCard(group: SearchItem.Group, onClick: () -> Unit) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val kcal = if (group.minKcal == group.maxKcal) {
        "${group.minKcal} kcal"
    } else {
        "${group.minKcal}–${group.maxKcal} kcal"
    }
    BrCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BrSpacing.Gutter, vertical = BrSpacing.XS),
        shape = MorselShapes.Card,
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .pressable(pressedScale = 0.99f, onClick = onClick)
                .padding(horizontal = BrSpacing.L, vertical = BrSpacing.M),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BrSpacing.M),
        ) {
            CategoryTile(FoodCategory.PACKAGED)
            Column(Modifier.weight(1f)) {
                Text(
                    group.title,
                    style = type.label,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(group.brand, "${group.count} variants", kcal).joinToString(" · "),
                    style = type.caption,
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun VariantSheet(
    group: SearchItem.Group?,
    onDismiss: () -> Unit,
    onPick: (Food) -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    BrSheet(
        visible = group != null,
        onDismiss = onDismiss,
        title = group?.title ?: "Variants",
    ) {
        if (group != null) {
            Text(
                listOfNotNull(group.brand, "${group.count} variants").joinToString(" · "),
                style = type.caption,
                color = colors.textTertiary,
            )
            Spacer(Modifier.height(BrSpacing.M))
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                ListGroup(shape = MorselShapes.Inner) {
                    group.foods.forEachIndexed { index, food ->
                        ListRow(
                            title = food.name,
                            subtitle = "${food.servingLabel} · ${food.sourceTag}",
                            value = "${formatKcal(food.kcal)} kcal",
                            divider = index != group.foods.lastIndex,
                            onClick = { onPick(food) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(BrSpacing.S))
            Text(
                "Pick the pack or portion you actually ate.",
                style = type.caption,
                color = colors.textTertiary,
            )
        }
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
