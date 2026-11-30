package dev.redfox.katori.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrCard
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrTag
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.ListGroup
import dev.redfox.bedrock.components.ListRow
import dev.redfox.bedrock.components.TagTone
import dev.redfox.bedrock.effects.pressable
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrShapes
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.katori.domain.model.DayStatus
import dev.redfox.katori.presentation.common.dayStatusLabel
import dev.redfox.katori.presentation.common.formatKcal
import dev.redfox.katori.presentation.common.longLabel
import dev.redfox.katori.presentation.common.monthLabel
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")

    BrPage(
        title = "Calendar",
        subtitle = "Green is on target. Amber is over. Red is a missed day.",
        bottomPadding = brNavClearance() + 16.dp,
    ) {
        item(key = "month_stats") {
            MonthStatsCard(
                stats = state.stats,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.S),
            )
        }
        item(key = "calendar") {
            BrCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = BrSpacing.Gutter)
                    .padding(top = BrSpacing.M),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp, vertical = BrSpacing.L),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = BrSpacing.S),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BrIconButton(
                        icon = rememberVectorPainter(Icons.Rounded.ChevronLeft),
                        contentDescription = "Previous month",
                        onClick = viewModel::previousMonth,
                        variant = IconButtonVariant.Tonal,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.month.monthLabel(), style = type.label, color = colors.textPrimary)
                        Text(
                            "Tap a day to look back",
                            style = type.caption,
                            color = colors.textTertiary,
                        )
                    }
                    BrIconButton(
                        icon = rememberVectorPainter(Icons.Rounded.ChevronRight),
                        contentDescription = "Next month",
                        onClick = viewModel::nextMonth,
                        variant = IconButtonVariant.Tonal,
                    )
                }
                Spacer(Modifier.size(BrSpacing.M))
                Row(Modifier.fillMaxWidth().padding(horizontal = BrSpacing.S)) {
                    weekdays.forEach { day ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(day, style = type.caption, color = colors.textTertiary)
                        }
                    }
                }
                Spacer(Modifier.size(BrSpacing.XS))
                state.days.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            DayCell(
                                day = day,
                                onClick = { viewModel.selectDate(day.date) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.size(BrSpacing.M))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = BrSpacing.S),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Legend("On target", colors.positive)
                    Legend("Over", colors.caution)
                    Legend("Missed", colors.critical)
                    BrButton(
                        text = "Today",
                        onClick = viewModel::goToToday,
                        variant = ButtonVariant.Plain,
                        size = ButtonSize.Medium,
                    )
                }
            }
        }
        item(key = "selected_header") {
            Text(
                state.selectedDate.longLabel(),
                style = type.label,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.XL, bottom = BrSpacing.S),
            )
        }
        item(key = "selected_summary") {
            SelectedDaySummary(
                state = state,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter),
            )
        }
        item(key = "bottom_space") {
            Spacer(Modifier.size(BrSpacing.XXL))
        }
    }
}

@Composable
private fun MonthStatsCard(stats: MonthStats, modifier: Modifier = Modifier) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    BrCard(modifier.fillMaxWidth()) {
        Text("This month", style = type.label, color = colors.textPrimary)
        Spacer(Modifier.size(BrSpacing.M))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            StatColumn(stats.onTarget, "On target", colors.positive)
            StatColumn(stats.over, "Over", colors.caution)
            StatColumn(stats.missed, "Missed", colors.critical)
        }
    }
}

@Composable
private fun StatColumn(value: Int, label: String, color: Color) {
    val type = BedrockTheme.typography
    Column {
        Text(value.toString(), style = type.figureLarge, color = color)
        Text(label, style = type.caption, color = BedrockTheme.colors.textSecondary)
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Text(label, style = BedrockTheme.typography.caption, color = BedrockTheme.colors.textTertiary)
    }
}

@Composable
private fun DayCell(
    day: CalendarDay,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val (fill, text) = when (day.status) {
        DayStatus.ON_TARGET -> colors.positive.copy(alpha = 0.18f) to colors.positive
        DayStatus.OVER -> colors.caution.copy(alpha = 0.18f) to colors.caution
        DayStatus.MISSED -> colors.critical.copy(alpha = 0.17f) to colors.critical
        DayStatus.TODAY_OPEN -> colors.accentContainer to colors.accentSoft
        DayStatus.FUTURE, DayStatus.BEFORE_START -> Color.Transparent to colors.textDisabled
    }
    val shape = RoundedCornerShape(12.dp)
    val border = when {
        day.isSelected -> Modifier.border(1.5.dp, colors.accentMain, shape)
        day.isToday -> Modifier.border(1.dp, colors.lineStrong, shape)
        else -> Modifier
    }
    val label = buildString {
        append(day.date.dayOfMonth)
        append(' ')
        append(day.date.month.name.lowercase().replaceFirstChar { it.uppercase() })
        append(", ")
        append(dayStatusLabel(day.status))
        day.kcal?.let { append(", ${formatKcal(it.roundToInt())} kcal") }
    }
    Box(
        modifier
            .aspectRatio(1f)
            .pressable(pressedScale = 0.92f, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = day.isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(2.dp)
                .then(border)
                .clip(shape)
                .background(if (day.inMonth) fill else fill.copy(alpha = fill.alpha * 0.45f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    day.date.dayOfMonth.toString(),
                    style = type.labelSmall,
                    color = if (day.inMonth) text else text.copy(alpha = 0.45f),
                )
                if (day.status.isLogged) {
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .size(3.dp)
                            .background(text, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDaySummary(state: CalendarUiState, modifier: Modifier = Modifier) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val status = state.selectedDayStatus
    val tone = when (status) {
        DayStatus.ON_TARGET -> TagTone.Positive
        DayStatus.OVER -> TagTone.Caution
        DayStatus.MISSED -> TagTone.Critical
        DayStatus.TODAY_OPEN -> TagTone.Accent
        else -> TagTone.Neutral
    }
    BrCard(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (status == DayStatus.FUTURE) "Not yet" else if (status == DayStatus.BEFORE_START) "Before Katori" else "Logged",
                    style = type.caption,
                    color = colors.textTertiary,
                )
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        formatKcal(state.selectedKcal.roundToInt()),
                        style = type.figureLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        "of ${formatKcal(state.selectedTargetKcal)} kcal",
                        style = type.caption,
                        color = colors.textTertiary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            BrTag(dayStatusLabel(status), tone = tone)
        }
        Spacer(Modifier.size(BrSpacing.M))
        when {
            status == DayStatus.FUTURE -> Text(
                "This day hasn't happened yet.",
                style = type.body,
                color = colors.textSecondary,
            )
            status == DayStatus.BEFORE_START -> Text(
                "Katori wasn't tracking yet. Days before you started stay neutral.",
                style = type.body,
                color = colors.textSecondary,
            )
            status == DayStatus.MISSED -> Text(
                "No food was logged on this day. One missed day is data, not a verdict.",
                style = type.body,
                color = colors.textSecondary,
            )
            status == DayStatus.TODAY_OPEN -> Text(
                "Today is still open. Log something from Today and this day will fill in.",
                style = type.body,
                color = colors.textSecondary,
            )
            state.selectedLogs.isEmpty() -> Text(
                "No entries on this day.",
                style = type.body,
                color = colors.textSecondary,
            )
            else -> {
                ListGroup(Modifier.padding(top = BrSpacing.XS)) {
                    state.selectedLogs.forEachIndexed { index, entry ->
                        ListRow(
                            title = entry.foodName,
                            subtitle = "${entry.meal.label} · ${entry.portionLabel}",
                            value = "${formatKcal(entry.totalKcal)} kcal",
                            divider = index != state.selectedLogs.lastIndex,
                        )
                    }
                }
            }
        }
    }
}
