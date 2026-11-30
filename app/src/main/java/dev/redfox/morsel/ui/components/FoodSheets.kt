package dev.redfox.morsel.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrChip
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrSheet
import dev.redfox.bedrock.components.BrTag
import dev.redfox.bedrock.components.BrTextField
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.SheetAction
import dev.redfox.bedrock.components.TagTone
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrShapes
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.LogEntry
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.domain.model.formatServings
import dev.redfox.morsel.presentation.common.formatKcal
import kotlin.math.roundToInt

@Composable
fun AddFoodSheet(
    food: Food?,
    visible: Boolean,
    meal: MealType,
    servings: Double,
    onDismiss: () -> Unit,
    onMealChange: (MealType) -> Unit,
    onServingsChange: (Double) -> Unit,
    onAdd: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    BrSheet(
        visible = visible && food != null,
        onDismiss = onDismiss,
        title = food?.name ?: "Add food",
    ) {
        if (food == null) return@BrSheet
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                if (food.localName != null) {
                    Text(food.localName, style = type.body, color = colors.textSecondary)
                }
                Text(
                    "${food.servingLabel} · ${formatKcal(food.kcal)} kcal each",
                    style = type.caption,
                    color = colors.textTertiary,
                )
            }
            BrTag(
                text = food.sourceTag,
                tone = if (food.isEstimate) TagTone.Caution else TagTone.Neutral,
            )
        }
        Spacer(Modifier.height(BrSpacing.L))
        Text("How much?", style = type.label, color = colors.textSecondary)
        Spacer(Modifier.height(BrSpacing.S))
        PortionStepper(
            servings = servings,
            onChange = onServingsChange,
            suffix = food.servingLabel,
        )
        Spacer(Modifier.height(BrSpacing.XL))
        Text("Which meal?", style = type.label, color = colors.textSecondary)
        Spacer(Modifier.height(BrSpacing.S))
        MealChips(selected = meal, onSelect = onMealChange)
        Spacer(Modifier.height(BrSpacing.XL))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text("Total", style = type.body, color = colors.textSecondary)
            Text(
                "${formatKcal(food.kcalFor(servings))} kcal",
                style = type.figureLarge,
                color = colors.textPrimary,
            )
        }
        Spacer(Modifier.height(BrSpacing.L))
        BrButton(
            text = "Add to ${meal.label.lowercase()}",
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(BrSpacing.M))
        val sourceDetail = when {
            food.sourceTag == "Lab" -> "Measured composition from IFCT 2017, per 100 g."
            food.sourceTag == "Recipe" -> "Calculated from the INDB 2024 recipe database."
            food.source == "Open Food Facts" -> "Crowd-sourced label data from Open Food Facts; check the pack."
            food.isEstimate -> "Portion and recipe vary, so treat this as a guide."
            else -> "Taken from the product label."
        }
        Text(
            "Source: ${food.source}. $sourceDetail",
            style = type.caption,
            color = colors.textTertiary,
        )
        Spacer(Modifier.height(BrSpacing.S))
    }
}

@Composable
fun LogEditSheet(
    log: LogEntry?,
    visible: Boolean,
    servings: Double,
    meal: MealType,
    onDismiss: () -> Unit,
    onMealChange: (MealType) -> Unit,
    onServingsChange: (Double) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    BrSheet(
        visible = visible && log != null,
        onDismiss = onDismiss,
        title = log?.foodName ?: "Edit entry",
    ) {
        if (log == null) return@BrSheet
        Text(
            "${log.portionLabel} · ${formatKcal(log.caloriesPerServing)} kcal per ${log.servingLabel}",
            style = type.body,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(BrSpacing.L))
        Text("Portion", style = type.label, color = colors.textSecondary)
        Spacer(Modifier.height(BrSpacing.S))
        PortionStepper(servings = servings, onChange = onServingsChange, suffix = log.servingLabel)
        Spacer(Modifier.height(BrSpacing.XL))
        Text("Meal", style = type.label, color = colors.textSecondary)
        Spacer(Modifier.height(BrSpacing.S))
        MealChips(selected = meal, onSelect = onMealChange)
        Spacer(Modifier.height(BrSpacing.XL))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text("Total", style = type.body, color = colors.textSecondary)
            Text(
                "${formatKcal((log.caloriesPerServing * servings).roundToInt())} kcal",
                style = type.figureLarge,
                color = colors.textPrimary,
            )
        }
        Spacer(Modifier.height(BrSpacing.L))
        BrButton("Save changes", onSave, Modifier.fillMaxWidth())
        Spacer(Modifier.height(BrSpacing.S))
        SheetAction(
            label = "Remove from this day",
            onClick = onDelete,
            destructive = true,
        )
    }
}

@Composable
private fun PortionStepper(
    servings: Double,
    onChange: (Double) -> Unit,
    suffix: String,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BrSpacing.M),
    ) {
        BrIconButton(
            icon = rememberVectorPainter(Icons.Rounded.Remove),
            contentDescription = "Less",
            onClick = { onChange((servings - 0.5).coerceAtLeast(0.5)) },
            variant = IconButtonVariant.Tonal,
            enabled = servings > 0.5,
        )
        Column(
            Modifier
                .weight(1f)
                .height(64.dp)
                .clip(BrShapes.Medium)
                .background(colors.surfaceRaised)
                .border(1.dp, colors.line, BrShapes.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                formatServings(servings),
                style = if (LocalDensity.current.fontScale > 1.3f) type.label else type.title,
                color = colors.textPrimary,
            )
            Text(
                suffix,
                style = type.caption,
                color = colors.textTertiary,
                maxLines = 1,
            )
        }
        BrIconButton(
            icon = rememberVectorPainter(Icons.Rounded.Add),
            contentDescription = "More",
            onClick = { onChange((servings + 0.5).coerceAtMost(10.0)) },
            variant = IconButtonVariant.Tonal,
            enabled = servings < 10.0,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealChips(
    selected: MealType,
    onSelect: (MealType) -> Unit,
) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BrSpacing.S),
        verticalArrangement = Arrangement.spacedBy(BrSpacing.S),
    ) {
        MealType.visible.forEach { meal ->
            BrChip(
                label = meal.label,
                selected = meal == selected,
                onClick = { onSelect(meal) },
            )
        }
    }
}

@Composable
fun CustomFoodSheet(
    visible: Boolean,
    prefillBarcode: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, localName: String?, serving: String, kcal: Int, barcode: String?) -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    var name by remember { mutableStateOf("") }
    var localName by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(visible, prefillBarcode) {
        if (visible) {
            name = ""
            localName = ""
            serving = ""
            kcal = ""
            barcode = prefillBarcode.orEmpty()
            error = null
        }
    }

    BrSheet(
        visible = visible,
        onDismiss = onDismiss,
        title = "Add a food",
        modifier = Modifier.fillMaxHeight(0.9f),
    ) {
        Text(
            "Use the label for a packet. For a home portion, it is fine to estimate — just say how you measured it.",
            style = type.body,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(BrSpacing.L))
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            BrTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = "Food name",
                placeholder = "e.g. Ma's aloo posto",
            )
            Spacer(Modifier.height(BrSpacing.M))
            BrTextField(
                value = localName,
                onValueChange = { localName = it },
                label = "Also called (optional)",
                placeholder = "e.g. Aloo posto",
            )
            Spacer(Modifier.height(BrSpacing.M))
            BrTextField(
                value = serving,
                onValueChange = { serving = it; error = null },
                label = "One portion",
                placeholder = "e.g. 1 katori (150 g)",
            )
            Spacer(Modifier.height(BrSpacing.M))
            BrTextField(
                value = kcal,
                onValueChange = { text -> kcal = text.filter(Char::isDigit).take(5); error = null },
                label = "Calories in that portion",
                placeholder = "e.g. 220",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Spacer(Modifier.height(BrSpacing.M))
            BrTextField(
                value = barcode,
                onValueChange = { barcode = it.filter(Char::isDigit).take(14) },
                label = "Barcode (optional)",
                placeholder = "Scan or type it",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            if (error != null) {
                Spacer(Modifier.height(BrSpacing.S))
                Text(error.orEmpty(), style = type.caption, color = colors.critical)
            }
            Spacer(Modifier.height(BrSpacing.L))
        }
        BrButton(
            text = "Save food",
            onClick = {
                val kcalValue = kcal.toIntOrNull()
                error = when {
                    name.isBlank() -> "Give the food a name."
                    serving.isBlank() -> "Describe one portion."
                    kcalValue == null || kcalValue <= 0 -> "Enter the calories in one portion."
                    else -> null
                }
                if (error == null && kcalValue != null) {
                    onSave(
                        name.trim(),
                        localName.trim().takeIf { it.isNotEmpty() },
                        serving.trim(),
                        kcalValue,
                        barcode.trim().takeIf { it.isNotEmpty() },
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
