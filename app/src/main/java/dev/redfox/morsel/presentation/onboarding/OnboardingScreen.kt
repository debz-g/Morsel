package dev.redfox.morsel.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.redfox.bedrock.components.AuraCard
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrTextField
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.effects.rememberAura
import dev.redfox.bedrock.motion.RevealScope
import dev.redfox.bedrock.motion.revealOnEnter
import dev.redfox.bedrock.theme.BedrockAccent
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.ui.theme.MorselShapes
import dev.redfox.morsel.presentation.common.formatKcal
import dev.redfox.morsel.ui.components.MorselMark

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    val aura = rememberAura(BedrockAccent.Red)
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    RevealScope {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .imePadding(),
            contentPadding = PaddingValues(
                start = BrSpacing.Gutter,
                end = BrSpacing.Gutter,
                top = statusTop + BrSpacing.XL,
                bottom = navBottom + BrSpacing.XL,
            ),
            verticalArrangement = Arrangement.spacedBy(BrSpacing.L),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = BrSpacing.S),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BrSpacing.S),
                ) {
                    MorselMark(size = 8.dp, color = colors.accentMain)
                    Text("Morsel", style = type.headline, color = colors.textPrimary)
                }
            }
            item {
                Column(Modifier.padding(top = BrSpacing.XL, bottom = BrSpacing.XS)) {
                    Text(
                        "Food you actually eat.",
                        style = type.title,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(BrSpacing.S))
                    Text(
                        "Bengali home food, Bengaluru plates, pub nights. One honest number at a time.",
                        style = type.body,
                        color = colors.textSecondary,
                    )
                }
            }
            item {
                AuraCard(
                    aura = aura,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MorselShapes.Hero,
                    contentPadding = PaddingValues(BrSpacing.XL),
                ) {
                    Text("Your daily target", style = type.caption, color = colors.ink.copy(alpha = 0.7f))
                    Spacer(Modifier.height(BrSpacing.S))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(formatKcal(state.target.toIntOrNull() ?: 2155), style = type.numeral, color = colors.ink)
                        Text("kcal", style = type.body, color = colors.ink.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 10.dp))
                    }
                    Spacer(Modifier.height(BrSpacing.S))
                    Text(
                        "From your own TDEE calculation. Morsel holds the number; you can change it any time.",
                        style = type.body,
                        color = colors.ink.copy(alpha = 0.8f),
                    )
                }
            }
            item {
                Column(Modifier.padding(top = BrSpacing.M)) {
                    Text("Your numbers", style = type.label, color = colors.textPrimary)
                    Spacer(Modifier.height(BrSpacing.XS))
                    Text(
                        "These are only for reference. The target is the number that drives the log.",
                        style = type.caption,
                        color = colors.textTertiary,
                    )
                }
            }
            item {
                BrTextField(
                    value = state.target,
                    onValueChange = viewModel::setTarget,
                    label = "Daily target (kcal)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(BrSpacing.M)) {
                    BrTextField(
                        value = state.height,
                        onValueChange = viewModel::setHeight,
                        label = "Height (cm)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    BrTextField(
                        value = state.age,
                        onValueChange = viewModel::setAge,
                        label = "Age",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                BrTextField(
                    value = state.weight,
                    onValueChange = viewModel::setWeight,
                    label = "Weight (kg)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
            if (state.error != null) {
                item {
                    Text(state.error.orEmpty(), style = type.caption, color = colors.critical)
                }
            }
            item {
                BrButton(
                    text = "Start tracking",
                    onClick = viewModel::start,
                    modifier = Modifier.fillMaxWidth().padding(top = BrSpacing.S),
                    variant = ButtonVariant.Primary,
                    loading = state.isSaving,
                )
            }
            item {
                Text(
                    "No account. Your log stays on this phone. The only network call is a barcode lookup on Open Food Facts, and only when you ask for one.",
                    style = type.caption,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(top = BrSpacing.S, bottom = BrSpacing.L).revealOnEnter(4),
                )
            }
        }
    }
}
