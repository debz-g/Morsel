package dev.redfox.morsel.presentation.exercise

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import dev.redfox.bedrock.components.BrDialog
import dev.redfox.bedrock.motion.BrDurations
import dev.redfox.bedrock.motion.BrMotion
import dev.redfox.bedrock.motion.RollingNumber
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrCard
import dev.redfox.bedrock.components.BrDivider
import dev.redfox.bedrock.components.BrIconButton
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrProgressBar
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.IconButtonVariant
import dev.redfox.bedrock.components.ListGroup
import dev.redfox.bedrock.components.ListRow
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrShapes
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.domain.model.StepKind
import dev.redfox.morsel.domain.model.WalkTargetMinutes
import dev.redfox.morsel.domain.model.WorkoutDay
import dev.redfox.morsel.domain.model.WorkoutPlan
import dev.redfox.morsel.presentation.common.longLabel
import dev.redfox.morsel.ui.components.MorselRing
import dev.redfox.morsel.ui.theme.MorselShapes
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

private val india = Locale("en", "IN")

/** The minimum touch target; Bedrock icon buttons default to 44dp. */
private val TouchTarget = 48.dp

@Composable
fun ExerciseScreen(viewModel: ExerciseViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            viewModel.refreshDate()
        }
    }

    ExerciseContent(
        state = state,
        onAdjustRounds = viewModel::adjustRounds,
        onAdjustWalk = viewModel::adjustWalk,
        onStart = viewModel::start,
        onPause = viewModel::pause,
        onTogglePause = viewModel::togglePause,
        onSkip = viewModel::skip,
        onEnd = viewModel::end,
    )
}

@Composable
private fun ExerciseContent(
    state: ExerciseUiState,
    onAdjustRounds: (Int) -> Unit,
    onAdjustWalk: (Int) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    onEnd: () -> Unit,
) {
    AnimatedContent(
        targetState = state.session != null,
        transitionSpec = {
            fadeIn(tween(BrDurations.Enter, easing = BrMotion.Calm)) togetherWith fadeOut(tween(BrDurations.Fade))
        },
        label = "exerciseMode",
    ) { inSession ->
        if (inSession && state.session != null) {
            KeepScreenOn()
            SessionView(state, onPause, onTogglePause, onSkip, onEnd)
        } else {
            ExercisePage(state, onAdjustRounds, onAdjustWalk, onStart)
        }
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

// ─── Overview ────────────────────────────────────────────────────────────────

@Composable
private fun ExercisePage(
    state: ExerciseUiState,
    onAdjustRounds: (Int) -> Unit,
    onAdjustWalk: (Int) -> Unit,
    onStart: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val plan = state.plan

    BrPage(
        title = "Exercise",
        subtitle = state.today.date.longLabel(),
        bottomPadding = brNavClearance() + BrSpacing.L,
    ) {
        item(key = "today") {
            Column(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.S)) {
                BrCard(shape = MorselShapes.Hero, contentPadding = PaddingValues(BrSpacing.L)) {
                    CounterRow(
                        label = "Circuit",
                        value = state.today.rounds.toString(),
                        unit = if (state.today.rounds == 1) "round" else "rounds",
                        hint = "A full block is ${plan.rounds} rounds",
                        onLess = { onAdjustRounds(-1) },
                        onMore = { onAdjustRounds(1) },
                        lessEnabled = state.today.rounds > 0,
                        lessLabel = "Remove a round",
                        moreLabel = "Add a round",
                    )
                    Spacer(Modifier.height(BrSpacing.M))
                    BrDivider()
                    Spacer(Modifier.height(BrSpacing.M))
                    CounterRow(
                        label = "Walk",
                        value = state.today.walkMinutes.toString(),
                        unit = "of $WalkTargetMinutes min",
                        hint = if (state.today.walkDone) "Done for today" else "A brisk walk",
                        onLess = { onAdjustWalk(-5) },
                        onMore = { onAdjustWalk(5) },
                        lessEnabled = state.today.walkMinutes > 0,
                        lessLabel = "Remove 5 minutes",
                        moreLabel = "Add 5 minutes",
                    )
                    Spacer(Modifier.height(BrSpacing.M))
                    BrProgressBar(
                        progress = state.today.walkMinutes.toFloat() / WalkTargetMinutes,
                        color = if (state.today.walkDone) colors.positive else colors.accentMain,
                    )
                }
                Spacer(Modifier.height(BrSpacing.M))
                BrButton(
                    text = if (LocalDensity.current.fontScale >= 1.3f) "Start" else "Start circuit · ${plan.totalSeconds / 60} min",
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    icon = rememberVectorPainter(Icons.Rounded.PlayArrow),
                    enabled = plan.rounds > 0,
                )
            }
        }
        item(key = "week") {
            Column(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.XL)) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = BrSpacing.M),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text("Last 7 days", style = type.label, color = colors.textSecondary, modifier = Modifier.weight(1f))
                    Text(
                        "${state.weekRounds} ${if (state.weekRounds == 1) "round" else "rounds"} · ${state.weekWalkDays} ${if (state.weekWalkDays == 1) "walk" else "walks"}",
                        style = type.caption,
                        color = colors.textSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
                WeekStrip(state.week, plan)
            }
        }
        item(key = "routine_header") {
            Text(
                "The circuit",
                style = type.label,
                color = colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = BrSpacing.Gutter)
                    .padding(top = BrSpacing.XL, bottom = BrSpacing.S),
            )
        }
        item(key = "plan_summary") {
            PlanSummary(plan, Modifier.padding(horizontal = BrSpacing.Gutter).padding(bottom = BrSpacing.M))
        }
        item(key = "routine") {
            ListGroup(
                shape = MorselShapes.Card,
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter),
            ) {
                plan.exercises.forEachIndexed { index, exercise ->
                    ListRow(
                        title = exercise.name,
                        subtitle = exercise.cue,
                        value = exercise.target,
                        leading = { IndexBadge(index + 1) },
                        divider = index != plan.exercises.lastIndex,
                    )
                }
            }
        }
        item(key = "footer") {
            Text(
                "${plan.workSeconds}s on, ${plan.restSeconds}s rest between moves, ${plan.roundRestSeconds}s between rounds. " +
                    "Rounds you finish in the timer are saved to today.",
                style = type.caption,
                color = colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = BrSpacing.Gutter)
                    .padding(top = BrSpacing.L, bottom = BrSpacing.XL),
            )
        }
    }
}

@Composable
private fun CounterRow(
    label: String,
    value: String,
    unit: String,
    hint: String,
    onLess: () -> Unit,
    onMore: () -> Unit,
    lessEnabled: Boolean,
    lessLabel: String,
    moreLabel: String,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val large = LocalDensity.current.fontScale >= 1.3f
    val spoken = "$label, $value $unit. $hint"
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BrSpacing.M),
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = spoken }) {
            Text(label, style = type.caption, color = colors.textSecondary)
            // RollingNumber does not report a text baseline, so align on the bottom edge instead.
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(BrSpacing.S)) {
                RollingNumber(
                    text = value,
                    style = if (large) type.figureLarge else type.numeral,
                    color = colors.textPrimary,
                )
                Text(
                    unit,
                    style = type.body,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(bottom = if (large) BrSpacing.XS else BrSpacing.S).weight(1f, fill = false),
                )
            }
            Text(hint, style = type.caption, color = colors.textSecondary)
        }
        BrIconButton(
            icon = rememberVectorPainter(Icons.Rounded.Remove),
            contentDescription = lessLabel,
            onClick = onLess,
            variant = IconButtonVariant.Tonal,
            size = TouchTarget,
            enabled = lessEnabled,
        )
        BrIconButton(
            icon = rememberVectorPainter(Icons.Rounded.Add),
            contentDescription = moreLabel,
            onClick = onMore,
            variant = IconButtonVariant.Tonal,
            size = TouchTarget,
        )
    }
}

@Composable
private fun WeekStrip(week: List<WorkoutDay>, plan: WorkoutPlan) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        week.forEachIndexed { index, day ->
            val isToday = index == week.lastIndex
            val dayName = day.date.dayOfWeek.getDisplayName(TextStyle.FULL, india)
            val description = buildString {
                append(dayName)
                append(": ")
                append(if (day.rounds == 0) "no circuit" else "${day.rounds} ${if (day.rounds == 1) "round" else "rounds"}")
                append(", walked ${day.walkMinutes} minutes")
            }
            Column(
                Modifier.clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BrSpacing.XS),
            ) {
                Text(
                    day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, india),
                    style = type.caption,
                    color = if (isToday) colors.textPrimary else colors.textTertiary,
                )
                // Fill deepens with effort: one round is a hint, a full block is the strongest tone.
                val effort = (day.rounds.toFloat() / plan.rounds).coerceIn(0f, 1f)
                val fill = if (day.circuitDone) {
                    colors.accentMain.copy(alpha = 0.08f + 0.16f * effort)
                } else colors.surfaceRaised
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(fill)
                        .border(1.dp, if (isToday) colors.accentSoft else colors.line, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (day.rounds == 0) "·" else day.rounds.toString(),
                        style = type.figure,
                        color = if (day.circuitDone) colors.textPrimary else colors.textDisabled,
                    )
                }
                // Walk: solid green when done, a thin outline for a partial walk. Amber is not used here;
                // on the calendar it means "over target".
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (day.walkDone) colors.positive else Color.Transparent)
                        .border(1.dp, if (day.walkMinutes > 0) colors.textSecondary else Color.Transparent, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun PlanSummary(plan: WorkoutPlan, modifier: Modifier = Modifier) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val large = LocalDensity.current.fontScale >= 1.3f
    val cells = listOf(
        "Rounds" to plan.rounds.toString(),
        "Sets" to plan.totalSets.toString(),
        "Block" to formatClock(plan.totalSeconds),
    )
    BrCard(modifier = modifier, shape = MorselShapes.Card, contentPadding = PaddingValues(vertical = BrSpacing.M)) {
        Row {
            cells.forEach { (label, value) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(value, style = if (large) type.figure else type.figureLarge, color = colors.textPrimary, maxLines = 1)
                    Text(label, style = type.caption, color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun IndexBadge(number: Int) {
    val colors = BedrockTheme.colors
    Box(
        Modifier.size(28.dp).clip(CircleShape).background(colors.surfaceHigh),
        contentAlignment = Alignment.Center,
    ) {
        Text(number.toString(), style = BedrockTheme.typography.figure, color = colors.textSecondary)
    }
}

// ─── Session ─────────────────────────────────────────────────────────────────

@Composable
private fun SessionView(
    state: ExerciseUiState,
    onPause: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    onEnd: () -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val haptics = LocalHapticFeedback.current
    val session = state.session ?: return
    val plan = state.plan
    val large = LocalDensity.current.fontScale >= 1.3f
    var confirmEnd by remember { mutableStateOf(false) }
    val running = !session.finished

    // Back pauses and asks, so a 50 minute session is never lost to a gesture.
    BackHandler(enabled = running) {
        onPause()
        confirmEnd = true
    }
    // Cues you can feel: a tick for 3-2-1, a firm one as each move starts.
    LaunchedEffect(session.stepIndex) {
        if (state.step?.kind == StepKind.WORK) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    LaunchedEffect(session.remaining) {
        if (!session.paused && session.remaining in 1..3) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    Column(Modifier.fillMaxSize().background(colors.background).statusBarsPadding()) {
    Column(
        Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BrSpacing.Gutter)
            .padding(top = BrSpacing.L, bottom = BrSpacing.M),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (session.finished) {
            FinishedView(session.roundsLogged, onEnd)
            return@Column
        }
        val step = state.step ?: return@Column
        val exercise = plan.exercises[step.exercise]
        val work = step.kind == StepKind.WORK
        val upcoming = plan.steps.drop(session.stepIndex + 1)
        val nextWork = upcoming.firstOrNull { it.kind == StepKind.WORK }
        val leftInBlock = upcoming.sumOf { it.seconds } + session.remaining
        val lastMove = work && step.exercise == plan.exercises.lastIndex

        // A linear countdown: the arc is driven over the whole step instead of nudged once a second.
        val progress = remember { Animatable(0f) }
        LaunchedEffect(session.stepIndex, session.paused) {
            if (session.paused) {
                progress.stop()
            } else {
                progress.snapTo(1f - session.remaining.toFloat() / step.seconds)
                progress.animateTo(1f, tween(session.remaining * 1000, easing = LinearEasing))
            }
        }

        Text("Round ${step.round + 1} of ${plan.rounds}", style = type.label, color = colors.textSecondary)
        Text(
            when {
                session.paused -> "Paused"
                step.kind == StepKind.WORK -> "Move ${step.exercise + 1} of ${plan.exercises.size}"
                step.kind == StepKind.REST -> "Rest"
                else -> "Round done. Breathe"
            },
            style = if (session.paused) type.label else type.caption,
            color = if (session.paused) colors.accentSoft else colors.textSecondary,
            modifier = Modifier.padding(top = BrSpacing.XXS),
        )
        Spacer(Modifier.height(BrSpacing.XL))

        MorselRing(
            progress = progress.value,
            color = when {
                session.paused -> colors.textSecondary
                work -> colors.accentMain
                else -> colors.textSecondary
            },
            trackColor = colors.surfaceHigh,
            size = if (large) 200.dp else 248.dp,
            strokeWidth = 10.dp,
            glide = false,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RollingNumber(
                    text = session.remaining.toString(),
                    style = if (large) type.figureLarge else type.numeral,
                    color = if (session.paused) colors.textSecondary else colors.textPrimary,
                    modifier = Modifier.semantics { contentDescription = "${session.remaining} seconds left" },
                )
                Text("sec", style = type.caption, color = colors.textSecondary)
            }
        }
        Spacer(Modifier.height(BrSpacing.XL))

        // Step changes are announced; the per-second countdown is not.
        Text(
            if (work) exercise.name else nextWork?.let { "Next: ${plan.exercises[it.exercise].name}" } ?: "Last rest",
            style = type.title,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Text(
            if (work) exercise.cue else "Shake it out. Drink some water.",
            style = type.body,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = BrSpacing.XS),
        )
        if (work && nextWork != null && nextWork.exercise != step.exercise) {
            Text(
                "Then: ${plan.exercises[nextWork.exercise].name}",
                style = type.caption,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = BrSpacing.S),
            )
        }
        if (lastMove) {
            Text(
                "Finish this move to save the round.",
                style = type.caption,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = BrSpacing.XS),
            )
        }
        Spacer(Modifier.height(BrSpacing.XL))

        BrProgressBar(progress = 1f - leftInBlock.toFloat() / plan.totalSeconds)
        Text(
            "${formatClock(leftInBlock)} left · ${session.roundsLogged} ${if (session.roundsLogged == 1) "round" else "rounds"} saved",
            style = type.caption,
            color = colors.textSecondary,
            modifier = Modifier.padding(top = BrSpacing.S),
        )
    }
    // Controls stay pinned above the nav bar so they are never covered, even at 200% font.
    if (running) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = BrSpacing.Gutter)
                .padding(bottom = brNavClearance() + BrSpacing.S),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BrSpacing.S)) {
            BrButton(
                text = if (session.paused) "Resume" else "Pause",
                onClick = onTogglePause,
                modifier = Modifier.weight(1f),
                icon = rememberVectorPainter(if (session.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause),
            )
            BrButton(
                text = "Skip",
                onClick = onSkip,
                variant = ButtonVariant.Tonal,
                icon = rememberVectorPainter(Icons.Rounded.SkipNext),
            )
        }
        BrButton(
            text = "End session",
            onClick = {
                onPause()
                confirmEnd = true
            },
            variant = ButtonVariant.Plain,
            size = ButtonSize.Medium,
            modifier = Modifier.padding(top = BrSpacing.M).defaultMinSize(minHeight = TouchTarget),
        )
        }
    }
    }

    BrDialog(
        visible = confirmEnd && running,
        onDismiss = {
            confirmEnd = false
            if (session.paused) onTogglePause() // "Keep going" picks the timer back up
        },
        title = "End this session?",
        message = "Rounds you finished are already saved to today.",
        confirmLabel = "End",
        onConfirm = {
            confirmEnd = false
            onEnd()
        },
        dismissLabel = "Keep going",
        destructive = true,
    )
}

@Composable
private fun FinishedView(rounds: Int, onDone: () -> Unit) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Spacer(Modifier.height(BrSpacing.XXL))
    Text("Circuit done", style = type.display, color = colors.textPrimary, textAlign = TextAlign.Center)
    Text(
        "$rounds ${if (rounds == 1) "round" else "rounds"} saved to today.",
        style = type.bodyLarge,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = BrSpacing.S),
    )
    Text(
        "Now a brisk $WalkTargetMinutes minute walk.",
        style = type.body,
        color = colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = BrSpacing.XS, bottom = BrSpacing.XL),
    )
    BrButton(text = "Done", onClick = onDone, modifier = Modifier.fillMaxWidth())
}

private fun formatClock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)
