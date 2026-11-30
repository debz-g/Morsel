package dev.redfox.katori.ui.theme

import androidx.compose.runtime.Composable
import dev.redfox.bedrock.theme.BedrockAccent
import dev.redfox.bedrock.theme.BedrockNeutrals
import dev.redfox.bedrock.theme.BedrockTheme

/** Katori is always dark: warm Sand on the graphite Basalt ramp. */
@Composable
fun KatoriTheme(content: @Composable () -> Unit) {
    BedrockTheme(
        accent = BedrockAccent.Sand,
        neutrals = BedrockNeutrals.Basalt,
        content = content,
    )
}
