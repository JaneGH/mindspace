package com.example.mindspace.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindspace.domain.AiGenerationConfig
import com.itclimb.mindspace.ui.theme.MindSpaceTheme
import java.util.Locale
import kotlin.math.roundToInt

private const val TemperatureMin = 0f
private const val TemperatureMax = 2f
private const val TemperatureDefault = 1f

private const val TopPMin = 0.1f
private const val TopPMax = 1f
private const val TopPDefault = 0.95f

private const val TopKMin = 1
private const val TopKMax = 40
private const val TopKDefault = 40

private val MaxOutputTokenOptions = listOf(256, 512, 1024, 2048)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerationSettingsSheet(
    config: AiGenerationConfig,
    onTemperatureChange: (Float) -> Unit,
    onTopKChange: (Int) -> Unit,
    onTopPChange: (Float) -> Unit,
    onMaxOutputTokensChange: (Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = "AI Settings",
                style = MaterialTheme.typography.titleLarge,
            )

            SettingSlider(
                title = "Temperature",
                valueLabel = config.temperature?.let(::formatFloat) ?: "Default",
                value = config.temperature ?: TemperatureDefault,
                valueRange = TemperatureMin..TemperatureMax,
                onValueChange = onTemperatureChange,
            )

            SettingSlider(
                title = "Top-P",
                valueLabel = config.topP?.let(::formatFloat) ?: "Default",
                value = config.topP ?: TopPDefault,
                valueRange = TopPMin..TopPMax,
                onValueChange = onTopPChange,
            )

            SettingSlider(
                title = "Top-K",
                valueLabel = config.topK?.toString() ?: "Default",
                value = (config.topK ?: TopKDefault).toFloat(),
                valueRange = TopKMin.toFloat()..TopKMax.toFloat(),
                steps = TopKMax - TopKMin - 1,
                onValueChange = { onTopKChange(it.roundToInt()) },
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingHeader(
                    title = "Max Output Tokens",
                    valueLabel = config.maxOutputTokens?.toString() ?: "Default",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MaxOutputTokenOptions.forEach { tokens ->
                        FilterChip(
                            selected = config.maxOutputTokens == tokens,
                            onClick = { onMaxOutputTokensChange(tokens) },
                            label = { Text(tokens.toString()) },
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Reset to defaults")
            }
        }
    }
}

@Composable
private fun SettingSlider(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SettingHeader(title = title, valueLabel = valueLabel)
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
        )
    }
}

@Composable
private fun SettingHeader(
    title: String,
    valueLabel: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatFloat(value: Float): String =
    String.format(Locale.US, "%.2f", value)

@Preview(showBackground = true)
@Composable
private fun GenerationSettingsSheetPreview() {
    MindSpaceTheme {
        GenerationSettingsSheet(
            config = AiGenerationConfig(
                temperature = 0.8f,
                topK = 20,
                topP = 0.9f,
                maxOutputTokens = 1024,
            ),
            onTemperatureChange = {},
            onTopKChange = {},
            onTopPChange = {},
            onMaxOutputTokensChange = {},
            onReset = {},
            onDismiss = {},
        )
    }
}
