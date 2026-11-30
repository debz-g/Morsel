package dev.redfox.morsel.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import dev.redfox.bedrock.theme.BedrockAccent
import dev.redfox.bedrock.theme.BedrockNeutrals
import dev.redfox.bedrock.theme.BedrockTheme

/** Morsel is always dark: clear red on the warm graphite Basalt ramp. */
@Composable
fun MorselTheme(content: @Composable () -> Unit) {
    BedrockTheme(
        accent = BedrockAccent.Red,
        neutrals = BedrockNeutrals.Basalt,
        content = content,
    )
}

/** Morsel's tighter geometry. Cards are 10dp; only the single hero gets 14dp. */
object MorselShapes {
    val Hero = RoundedCornerShape(14.dp)
    val Card = RoundedCornerShape(10.dp)
    val Inner = RoundedCornerShape(8.dp)
}
