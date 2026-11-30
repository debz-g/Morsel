package dev.redfox.morsel.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.redfox.bedrock.components.BrButton
import dev.redfox.bedrock.components.BrCard
import dev.redfox.bedrock.components.BrPage
import dev.redfox.bedrock.components.BrSheet
import dev.redfox.bedrock.components.BrTag
import dev.redfox.bedrock.components.BrTextField
import dev.redfox.bedrock.components.ButtonSize
import dev.redfox.bedrock.components.ButtonVariant
import dev.redfox.bedrock.components.SectionHeader
import dev.redfox.bedrock.components.TagTone
import dev.redfox.bedrock.motion.RollingNumber
import dev.redfox.bedrock.navigation.brNavClearance
import dev.redfox.bedrock.theme.BedrockTheme
import dev.redfox.bedrock.theme.BrSpacing
import dev.redfox.morsel.ui.theme.MorselShapes
import dev.redfox.morsel.BuildConfig
import dev.redfox.morsel.domain.model.UserProfile
import dev.redfox.morsel.presentation.common.formatKcal
import dev.redfox.morsel.presentation.common.formatWeight
import dev.redfox.morsel.ui.components.MorselMark

@Composable
fun SettingsScreen(
    onToast: (String) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val profile = state.profile ?: UserProfile()
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    var showEdit by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowToast -> onToast(effect.message)
            }
        }
    }

    BrPage(
        title = "You",
        subtitle = "Numbers, sources, and the fine print.",
        bottomPadding = brNavClearance() + 16.dp,
    ) {
        item(key = "target") {
            BrCard(
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.S),
                shape = MorselShapes.Card,
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Daily target", style = type.caption, color = colors.textSecondary)
                    BrTag("Your number", tone = TagTone.Accent)
                }
                Spacer(Modifier.size(BrSpacing.M))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RollingNumber(
                        text = formatKcal(profile.targetKcal),
                        style = type.figureLarge,
                        color = colors.textPrimary,
                    )
                    Text(
                        "kcal",
                        style = type.caption,
                        color = colors.textTertiary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Spacer(Modifier.size(BrSpacing.S))
                Text(
                    "Morsel does not recalculate your deficit. It holds the target you chose and measures the day against it.",
                    style = type.body,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.size(BrSpacing.L))
                BrButton(
                    text = "Edit my numbers",
                    onClick = { showEdit = true },
                    variant = ButtonVariant.Tonal,
                    size = ButtonSize.Medium,
                )
            }
        }
        item(key = "body") {
            BrCard(
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M),
                shape = MorselShapes.Card,
                contentPadding = PaddingValues(14.dp),
            ) {
                Text("Body", style = type.label, color = colors.textPrimary)
                Spacer(Modifier.size(BrSpacing.M))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BrSpacing.L)) {
                    NumberColumn("Height", "${profile.heightCm}", "cm", Modifier.weight(1f))
                    NumberColumn("Weight", formatWeight(profile.weightKg), "kg", Modifier.weight(1f))
                    NumberColumn("Age", "${profile.age}", "years", Modifier.weight(1f))
                }
            }
        }
        item(key = "how") {
            Box(Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.XL)) {
                SectionHeader(title = "How the numbers work")
            }
        }
        item(key = "sources") {
            BrCard(
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M),
                shape = MorselShapes.Card,
                contentPadding = PaddingValues(14.dp),
            ) {
                SourceLine(
                    title = "Basics and ingredients",
                    body = "Indian Food Composition Tables 2017 from NIN. The Ingredients shelf is measured per 100 g.",
                )
                SourceLine(
                    title = "Home dishes",
                    body = "Recipe estimates built from IFCT ingredients. Your family's oil and portions will move the number.",
                )
                SourceLine(
                    title = "Indian dishes",
                    body = "The peer-reviewed INDB 2024 recipe databank, calculated per serving from weighed ingredients.",
                )
                SourceLine(
                    title = "Bengaluru, street, pub",
                    body = "Portion-based restaurant estimates. There is no single truth for a plate of biryani or six wings.",
                )
                SourceLine(
                    title = "Packaged food",
                    body = "Printed labels plus a large Indian branded set from Open Food Facts (ODbL). Crowd-sourced data can age; check the pack.",
                    last = true,
                )
            }
        }
        item(key = "privacy") {
            BrCard(
                modifier = Modifier.padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.M),
                shape = MorselShapes.Card,
                contentPadding = PaddingValues(14.dp),
            ) {
                Text("Privacy", style = type.label, color = colors.textPrimary)
                Spacer(Modifier.size(BrSpacing.XS))
                Text(
                    "No account, no analytics, no ads. Your log is in a local database. The only network call is a barcode lookup on Open Food Facts, and only after you scan or type one. Only the barcode is sent.",
                    style = type.body,
                    color = colors.textSecondary,
                )
            }
        }
        item(key = "about") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = BrSpacing.Gutter).padding(top = BrSpacing.XL, bottom = BrSpacing.XXL),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BrSpacing.M),
            ) {
                MorselMark(size = 8.dp, color = colors.accentMain)
                Column {
                    Text("Morsel ${BuildConfig.VERSION_NAME}", style = type.caption, color = colors.textSecondary)
                    Text("A quiet calorie journal for Indian food.", style = type.caption, color = colors.textTertiary)
                }
            }
        }
    }

    EditNumbersSheet(
        visible = showEdit,
        profile = profile,
        onDismiss = { showEdit = false },
        onSave = { target, height, weight, age ->
            showEdit = false
            viewModel.save(target, height, weight, age)
        },
    )
}

@Composable
private fun NumberColumn(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Column(modifier) {
        Text(label, style = type.caption, color = colors.textTertiary)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, style = type.figure, color = colors.textPrimary)
            Text(unit, style = type.caption, color = colors.textTertiary, modifier = Modifier.padding(bottom = 2.dp))
        }
    }
}

@Composable
private fun SourceLine(title: String, body: String, last: Boolean = false) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    Column(Modifier.padding(vertical = BrSpacing.XS)) {
        Text(title, style = type.labelSmall, color = colors.textPrimary)
        Spacer(Modifier.height(2.dp))
        Text(body, style = type.caption, color = colors.textSecondary)
        if (!last) {
            Spacer(Modifier.height(BrSpacing.M))
        }
    }
}

@Composable
private fun EditNumbersSheet(
    visible: Boolean,
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (target: Int, height: Int, weight: Double, age: Int) -> Unit,
) {
    val colors = BedrockTheme.colors
    val type = BedrockTheme.typography
    var target by remember { mutableStateOf(profile.targetKcal.toString()) }
    var height by remember { mutableStateOf(profile.heightCm.toString()) }
    var weight by remember { mutableStateOf(formatWeight(profile.weightKg)) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(visible) {
        if (visible) {
            target = profile.targetKcal.toString()
            height = profile.heightCm.toString()
            weight = formatWeight(profile.weightKg)
            age = profile.age.toString()
            error = null
        }
    }

    BrSheet(
        visible = visible,
        onDismiss = onDismiss,
        title = "Your numbers",
        modifier = Modifier.fillMaxHeight(0.86f),
    ) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            BrTextField(
                value = target,
                onValueChange = { target = it.filter(Char::isDigit).take(4); error = null },
                label = "Daily target (kcal)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Spacer(Modifier.height(BrSpacing.M))
            Row(horizontalArrangement = Arrangement.spacedBy(BrSpacing.M)) {
                BrTextField(
                    value = height,
                    onValueChange = { height = it.filter(Char::isDigit).take(3); error = null },
                    label = "Height (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                BrTextField(
                    value = age,
                    onValueChange = { age = it.filter(Char::isDigit).take(3); error = null },
                    label = "Age",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(BrSpacing.M))
            BrTextField(
                value = weight,
                onValueChange = { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5); error = null },
                label = "Weight (kg)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (error != null) {
                Spacer(Modifier.height(BrSpacing.S))
                Text(error.orEmpty(), style = type.caption, color = colors.critical)
            }
            Spacer(Modifier.height(BrSpacing.L))
            Text(
                "Changing the target changes what a green day means. It does not rewrite past days.",
                style = type.caption,
                color = colors.textTertiary,
            )
        }
        Spacer(Modifier.height(BrSpacing.M))
        BrButton(
            text = "Save",
            onClick = {
                val targetValue = target.toIntOrNull()
                val heightValue = height.toIntOrNull()
                val weightValue = weight.toDoubleOrNull()
                val ageValue = age.toIntOrNull()
                error = when {
                    targetValue == null || targetValue !in 800..6000 -> "Enter a target between 800 and 6,000 kcal."
                    heightValue == null || heightValue !in 80..250 -> "Enter your height in centimetres."
                    weightValue == null || weightValue !in 25.0..400.0 -> "Enter your weight in kilograms."
                    ageValue == null || ageValue !in 13..120 -> "Enter a valid age."
                    else -> null
                }
                if (error == null && targetValue != null && heightValue != null && weightValue != null && ageValue != null) {
                    onSave(targetValue, heightValue, weightValue, ageValue)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
