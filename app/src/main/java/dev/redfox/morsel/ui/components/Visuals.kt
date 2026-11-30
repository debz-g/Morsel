package dev.redfox.morsel.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SetMeal
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsBar
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrShapes
import dev.redfox.morsel.domain.model.FoodCategory

val FoodCategory.icon: ImageVector
    get() = when (this) {
        FoodCategory.BENGALI -> Icons.Outlined.SetMeal
        FoodCategory.BENGALURU -> Icons.Outlined.Restaurant
        FoodCategory.STREET -> Icons.Outlined.Fastfood
        FoodCategory.PUB -> Icons.Outlined.SportsBar
        FoodCategory.PACKAGED -> Icons.Outlined.ShoppingBag
        FoodCategory.BASICS -> Icons.Outlined.Grain
        FoodCategory.INGREDIENTS -> Icons.Outlined.Grain
        FoodCategory.DISHES -> Icons.Outlined.Restaurant
        FoodCategory.CUSTOM -> Icons.Outlined.Edit
    }

/** The whole brand mark: one small dot. No bowl, no steam, no ornament. */
@Composable
fun MorselMark(
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
    color: Color,
) {
    Box(modifier.size(size).background(color, CircleShape))
}

@Composable
fun CategoryTile(
    category: FoodCategory,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    val colors = BedrockTheme.colors
    Box(
        modifier
            .size(size)
            .background(
                colors.accentContainer,
                BrShapes.concentric(size / 2 + 2.dp, 6.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            category.icon,
            contentDescription = null,
            tint = colors.accentSoft,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}
