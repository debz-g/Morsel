package dev.redfox.morsel.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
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
import dev.redfox.bedrock.components.BrCard
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrTag
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.ListGroup
import dev.redfox.bedrock.components.ListRow
import dev.redfox.bedrock.components.TagTone
import dev.redfox.bedrock.effects.pressable
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.domain.model.DayStatus
import dev.redfox.morsel.presentation.common.dayStatusLabel
import dev.redfox.morsel.presentation.common.formatKcal
import dev.redfox.morsel.presentation.common.longLabel
import dev.redfox.morsel.presentation.common.monthLabel
import dev.redfox.morsel.ui.theme.MorselShapes
import kotlin.math.roundToInt

private val CellShape = RoundedCornerShape(8.dp)

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BedrockTheme.colors

    BrPage(
        title = "Calendar",
        subtitle = "Green on target. Amber over. Red missed.",
        bottomPadding = brNavClearance() + 16.dp,
        actions = {
            BrIconButton(
                icon = rememberVectorPainter(Icons.Rounded.Today),
                contentDescription = "Go to today",
                onClick = viewModel::goToToday,
                variant = IconButtonVariant.Glass,
            )
        },
    ) {
        item(key = "calendar") {
            MonthCard(
                state = state,
                stats = state.stats,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
                onSelect = viewModel::selectDate,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = 12.dp),
            )
        }
        item(key = "selected") {
            SelectedDaySummary(
                state = state,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = 12.dp),
            )
        }
        item(key = "bottom_space") {
            Spacer(Modifier.height(BrSpacing.XXL))
        }
    }
}

@Composable
private fun MiniStat(value: Int, label: String, color: Color) {
    val type = BedrockTheme.typography
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.size(5.dp).background(color, CircleShape))
        Text("$value", style = type.figure, color = color)
        Text(label, style = type.caption, color = BedrockTheme.colors.textTertiary)
    }
}

@Composable
private fun MonthCard(
    state: CalendarUiState,
    stats: MonthStats,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: (java.time.LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
    BrCard(
        modifier = modifier.fillMaxWidth(),
        shape = MorselShapes.Card,
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BrIconButton(
                icon = rememberVectorPainter(Icons.Rounded.ChevronLeft),
                contentDescription = "Previous month",
                onClick = onPrevious,
                variant = IconButtonVariant.Plain,
                size = 40.dp,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.month.monthLabel(), style = type.label, color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStat(stats.onTarget, "on target", colors.positive)
                    MiniStat(stats.over, "over", colors.caution)
                    MiniStat(stats.missed, "missed", colors.critical)
                }
            }
            BrIconButton(
                icon = rememberVectorPainter(Icons.Rounded.ChevronRight),
                contentDescription = "Next month",
                onClick = onNext,
                variant = IconButtonVariant.Plain,
                size = 40.dp,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            weekdays.forEach { day ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(day, style = type.caption, color = colors.textTertiary)
                }
            }
        }
        state.days.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    DayCell(
                        day = day,
                        onClick = { onSelect(day.date) },
                        modifier = Modifier.weight(1f).height(42.dp),
                    )
                }
            }
        }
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
    val border = when {
        day.isSelected -> Modifier.border(1.5.dp, colors.accentMain, CellShape)
        day.isToday -> Modifier.border(1.dp, colors.lineStrong, CellShape)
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
                .clip(CellShape)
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
                            .padding(top = 1.dp)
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
    BrCard(
        modifier = modifier.fillMaxWidth(),
        shape = MorselShapes.Card,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(state.selectedDate.longLabel(), style = type.label, color = colors.textPrimary)
            BrTag(dayStatusLabel(status), tone = tone)
        }
        Spacer(Modifier.height(10.dp))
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
        Spacer(Modifier.height(10.dp))
        when {
            status == DayStatus.FUTURE -> Text(
                "This day hasn't happened yet.",
                style = type.body,
                color = colors.textSecondary,
            )
            status == DayStatus.BEFORE_START -> Text(
                "Morsel wasn't tracking yet. Days before you started stay neutral.",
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
                ListGroup(
                    Modifier.padding(top = 2.dp),
                    shape = MorselShapes.Inner,
                ) {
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
