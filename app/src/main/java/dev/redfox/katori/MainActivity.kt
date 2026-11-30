package dev.redfox.katori

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.katori.presentation.RootViewModel
import dev.redfox.katori.presentation.navigation.KatoriApp
import dev.redfox.katori.presentation.onboarding.OnboardingScreen
import dev.redfox.katori.ui.components.KatoriMark
import dev.redfox.katori.ui.theme.KatoriTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            KatoriTheme {
                val viewModel: RootViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                when {
                    state.profile == null -> LoadingScreen()
                    state.profile?.onboardingComplete == true -> KatoriApp()
                    else -> OnboardingScreen()
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Box(
        Modifier.fillMaxSize().background(colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KatoriMark(size = 48.dp, color = colors.accentMain)
            Text("Katori", style = type.headline, color = colors.textPrimary)
        }
    }
}
