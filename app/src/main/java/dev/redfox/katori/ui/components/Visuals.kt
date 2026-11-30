package dev.redfox.katori.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.redfox.katori.domain.model.FoodCategory

val FoodCategory.icon: ImageVector
    get() = when (this) {
        FoodCategory.BENGALI -> Icons.Outlined.SetMeal
        FoodCategory.BENGALURU -> Icons.Outlined.Restaurant
        FoodCategory.STREET -> Icons.Outlined.Fastfood
        FoodCategory.PUB -> Icons.Outlined.SportsBar
        FoodCategory.PACKAGED -> Icons.Outlined.ShoppingBag
        FoodCategory.BASICS -> Icons.Outlined.Grain
        FoodCategory.CUSTOM -> Icons.Outlined.Edit
    }

/** A small hand-drawn katori used in the wordmark and the loading state. */
@Composable
fun KatoriMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color,
    steamColor: Color = color.copy(alpha = 0.7f),
) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bowl = Path().apply {
            moveTo(w * 0.18f, h * 0.42f)
            cubicTo(w * 0.20f, h * 0.76f, w * 0.35f, h * 0.88f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.65f, h * 0.88f, w * 0.80f, h * 0.76f, w * 0.82f, h * 0.42f)
            close()
        }
        drawPath(bowl, color)
        drawLine(
            color.copy(alpha = 0.65f),
            Offset(w * 0.13f, h * 0.44f),
            Offset(w * 0.87f, h * 0.44f),
            strokeWidth = w * 0.065f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawArc(
            color = steamColor,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(w * 0.31f, h * 0.08f),
            size = Size(w * 0.22f, h * 0.22f),
            style = Stroke(width = w * 0.045f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
        drawArc(
            color = steamColor.copy(alpha = 0.55f),
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(w * 0.52f, h * 0.16f),
            size = Size(w * 0.18f, h * 0.18f),
            style = Stroke(width = w * 0.04f, cap = androidx.compose.ui.graphics.StrokeCap.Round),
        )
    }
}

@Composable
fun CategoryTile(
    category: FoodCategory,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    val colors = dev.redfox.bedrock.theme.BedrockTheme.colors
    Box(
        modifier
            .size(size)
            .background(
                colors.accentContainer,
                dev.redfox.bedrock.theme.BrShapes.concentric(size / 2 + 2.dp, 6.dp),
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
