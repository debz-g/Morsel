package dev.redfox.katori.presentation.today

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrFab
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrTag
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.ListGroup
import dev.redfox.bedrock.components.ListRow
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.TagTone
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.katori.domain.model.MealType
import dev.redfox.katori.presentation.common.formatKcal
import dev.redfox.katori.presentation.common.longLabel
import dev.redfox.katori.ui.components.CalorieHero
import dev.redfox.katori.ui.components.LogEditSheet
import kotlinx.coroutines.delay

@Composable
fun TodayScreen(
    onAddFood: (MealType) -> Unit,
    onFindFood: () -> Unit,
    onToast: (String) -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val navClearance = brNavClearance()
    var editingLog by remember { mutableStateOf<dev.redfox.katori.domain.model.LogEntry?>(null) }
    var editServings by remember { mutableDoubleStateOf(1.0) }
    var editMeal by remember { mutableStateOf(MealType.SNACKS) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            viewModel.refreshDate()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TodayEffect.ShowToast -> onToast(effect.message)
            }
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        BrPage(
            title = "Today",
            subtitle = state.date.longLabel(),
            bottomPadding = navClearance + 80.dp,
        ) {
            item(key = "hero") {
                CalorieHero(
                    consumed = state.consumedKcal,
                    target = state.targetKcal,
                    hasLogs = state.hasLogs,
                    modifier = Modifier
                        .padding(horizontal = BrSpacing.Gutter)
                        .padding(top = BrSpacing.S),
                )
            }
            item(key = "meals_header") {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = BrSpacing.Gutter)
                        .padding(top = BrSpacing.XL, bottom = BrSpacing.S),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text("Meals", style = type.label, color = colors.textSecondary)
                    BrButton(
                        text = "Find food",
                        onClick = onFindFood,
                        variant = ButtonVariant.Plain,
                        size = ButtonSize.Medium,
                    )
                }
            }
            state.sections.forEach { section ->
                item(key = "meal_${section.meal.name}") {
                    MealBlock(
                        section = section,
                        onAdd = { onAddFood(section.meal) },
                        onEdit = { entry ->
                            editingLog = entry
                            editServings = entry.servings
                            editMeal = entry.meal
                        },
                        modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(bottom = BrSpacing.M),
                    )
                }
            }
            item(key = "footer") {
                Row(
                    Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.L, bottom = BrSpacing.XL),
                    horizontalArrangement = Arrangement.spacedBy(BrSpacing.S),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrTag("Estimates", tone = TagTone.Neutral)
                    Text(
                        "Restaurant and home portions vary. Tap any entry to change it.",
                        style = type.caption,
                        color = colors.textTertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        BrFab(
            icon = rememberVectorPainter(Icons.Rounded.Add),
            contentDescription = "Add food",
            onClick = onFindFood,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = BrSpacing.Gutter, bottom = navClearance),
        )
    }

    LogEditSheet(
        log = editingLog,
        visible = editingLog != null,
        servings = editServings,
        meal = editMeal,
        onDismiss = { editingLog = null },
        onMealChange = { editMeal = it },
        onServingsChange = { editServings = it },
        onSave = {
            editingLog?.let { viewModel.updateLog(it, editServings, editMeal) }
            editingLog = null
        },
        onDelete = {
            editingLog?.let(viewModel::deleteLog)
            editingLog = null
        },
    )
}

@Composable
private fun MealBlock(
    section: MealSection,
    onAdd: () -> Unit,
    onEdit: (dev.redfox.katori.domain.model.LogEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = BrSpacing.S),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(section.meal.label, style = type.label, color = colors.textPrimary)
                Text(
                    if (section.entries.isEmpty()) "Nothing yet" else "${section.entries.size} ${if (section.entries.size == 1) "entry" else "entries"}",
                    style = type.caption,
                    color = colors.textTertiary,
                )
            }
            if (section.totalKcal > 0) {
                Text(
                    "${formatKcal(section.totalKcal)} kcal",
                    style = type.figure,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(end = BrSpacing.S),
                )
            }
            BrIconButton(
                icon = rememberVectorPainter(Icons.Rounded.Add),
                contentDescription = "Add to ${section.meal.label.lowercase()}",
                onClick = onAdd,
                variant = IconButtonVariant.Tonal,
            )
        }
        ListGroup {
            if (section.entries.isEmpty()) {
                ListRow(
                    title = "Add ${section.meal.label.lowercase()}",
                    subtitle = "Search the library or scan a pack",
                    onClick = onAdd,
                    trailing = {
                        Text(
                            "Add",
                            style = type.labelSmall,
                            color = colors.accentSoft,
                            modifier = Modifier.padding(horizontal = BrSpacing.XS),
                        )
                    },
                )
            } else {
                section.entries.forEachIndexed { index, entry ->
                    ListRow(
                        title = entry.foodName,
                        subtitle = entry.portionLabel,
                        value = "${formatKcal(entry.totalKcal)} kcal",
                        divider = index != section.entries.lastIndex,
                        onClick = { onEdit(entry) },
                    )
                }
            }
        }
    }
}
