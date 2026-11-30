package dev.redfox.morsel.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.redfox.bedrock.components.AuraCard
import dev.redfox.bedrock.effects.Aura
import dev.redfox.bedrock.motion.RollingNumber
import dev.redfox.bedrock.theme.BedrockAccent
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.ui.theme.MorselShapes
import dev.redfox.morsel.presentation.common.formatKcal
import kotlin.math.roundToInt

/**
 * The one loud surface on Today: how much room is left, in a warm red field.
 * The ring and the number both move from the same value, so they never disagree.
 */
@Composable
fun CalorieHero(
    consumed: Int,
    target: Int,
    hasLogs: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val aura = remember { Aura.of(BedrockAccent.Red) }
    val over = (consumed - target).coerceAtLeast(0)
    val remaining = (target - consumed).coerceAtLeast(0)
    val progress = if (target <= 0) 0f else (consumed.toFloat() / target).coerceIn(0f, 1f)
    val percent = (progress * 100).roundToInt()
    val ringColor = if (over > 0) colors.critical else colors.ink
    val track = colors.ink.copy(alpha = 0.17f)
    val largeType = LocalDensity.current.fontScale >= 1.3f

    AuraCard(
        aura = aura,
        modifier = modifier.fillMaxWidth(),
        shape = MorselShapes.Hero,
        drift = true,
        contentPadding = PaddingValues(BrSpacing.XL),
    ) {
        if (largeType) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (over > 0) "Over today" else "Left today",
                    style = type.caption,
                    color = colors.ink.copy(alpha = 0.72f),
                )
                Text(
                    text = if (hasLogs) "of ${formatKcal(target)} kcal" else "target ${formatKcal(target)} kcal",
                    style = type.caption,
                    color = colors.ink.copy(alpha = 0.6f),
                )
            }
        } else {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (over > 0) "Over today" else "Left today",
                    style = type.caption,
                    color = colors.ink.copy(alpha = 0.72f),
                )
                Text(
                    text = if (hasLogs) "of ${formatKcal(target)} kcal" else "target ${formatKcal(target)} kcal",
                    style = type.caption,
                    color = colors.ink.copy(alpha = 0.6f),
                )
            }
        }
        Spacer(Modifier.height(BrSpacing.S))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BrSpacing.L),
        ) {
            Column(Modifier.weight(1f)) {
                RollingNumber(
                    text = formatKcal(if (over > 0) over else remaining),
                    style = if (largeType) type.display else type.numeral,
                    color = colors.ink,
                )
                Text(
                    "kcal",
                    style = type.caption,
                    color = colors.ink.copy(alpha = 0.66f),
                )
                Spacer(Modifier.height(BrSpacing.XS))
                Text(
                    text = when {
                        !hasLogs -> "Nothing logged yet. Start where you like."
                        over > 0 -> "A little over. The next choice is a fresh one."
                        else -> "${formatKcal(consumed)} eaten so far."
                    },
                    style = type.body,
                    color = colors.ink.copy(alpha = 0.78f),
                )
            }
            if (!largeType) {
                MorselRing(
                    progress = progress,
                    color = ringColor,
                    trackColor = track,
                    size = 100.dp,
                    strokeWidth = 7.dp,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$percent%",
                            style = type.figureLarge,
                            color = colors.ink,
                            maxLines = 1,
                        )
                        Text(
                            "of target",
                            style = type.caption,
                            color = colors.ink.copy(alpha = 0.6f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (largeType) {
            Spacer(Modifier.height(BrSpacing.L))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BrSpacing.L)) {
                MorselRing(
                    progress = progress,
                    color = ringColor,
                    trackColor = track,
                    size = 88.dp,
                    strokeWidth = 6.dp,
                ) {
                    Text("$percent%", style = type.label, color = colors.ink)
                }
                Text(
                    "of ${formatKcal(target)} kcal",
                    style = type.body,
                    color = colors.ink.copy(alpha = 0.75f),
                )
            }
        }
        Spacer(Modifier.height(BrSpacing.L))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BrSpacing.S)) {
            Box(
                Modifier
                    .size(7.dp)
                    .background(if (over > 0) colors.critical else colors.ink.copy(alpha = 0.8f), CircleShape)
            )
            Text(
                text = when {
                    !hasLogs -> "The day is open."
                    over > 0 -> "Over by ${formatKcal(over)} kcal."
                    else -> "Within today's target."
                },
                style = type.caption,
                color = colors.ink.copy(alpha = 0.72f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
