package dev.redfox.morsel.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.redfox.bedrock.components.BrDivider
import dev.redfox.bedrock.effects.pressable
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.presentation.common.formatKcal

/** A library row: name, what it is and how much, then the calorie figure. */
@Composable
fun FoodRow(
    food: Food,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val context = food.localName ?: when (food.category) {
        dev.redfox.morsel.domain.model.FoodCategory.INGREDIENTS -> "Ingredient"
        dev.redfox.morsel.domain.model.FoodCategory.DISHES -> "Recipe"
        else -> food.category.label
    }
    val secondary = buildList {
        add(context)
        add(food.servingLabel)
        if (food.isEstimate) add("estimate")
    }.joinToString(" · ")
    Column(
        modifier
            .fillMaxWidth()
            .pressable(pressedScale = 0.99f, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "${food.name}, ${food.servingLabel}, ${food.kcal} kcal. ${if (food.isEstimate) "Estimate." else ""}"
            }
            .heightIn(min = 72.dp)
            .padding(horizontal = BrSpacing.L, vertical = BrSpacing.M),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BrSpacing.M)) {
            CategoryTile(food.category)
            Column(Modifier.weight(1f)) {
                Text(
                    food.name,
                    style = type.label,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    secondary,
                    style = type.caption,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(BrSpacing.S))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatKcal(food.kcal), style = type.figure, color = colors.textPrimary)
                Text("kcal", style = type.caption, color = colors.textTertiary)
            }
        }
        if (showDivider) {
            Spacer(Modifier.height(BrSpacing.M))
            BrDivider(inset = 0.dp)
        }
    }
}
