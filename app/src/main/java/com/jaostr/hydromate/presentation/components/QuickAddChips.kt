package com.jaostr.hydromate.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class QuickAddOption(
    val label: String,
    val amountMl: Int
)

val defaultQuickAddOptions = listOf(
    QuickAddOption("Sip 100ml", 100),
    QuickAddOption("Cup 200ml", 200),
    QuickAddOption("Glass 250ml", 250),
    QuickAddOption("Can 330ml", 330),
    QuickAddOption("Bottle 500ml", 500)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAddChips(
    options: List<QuickAddOption> = defaultQuickAddOptions,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            AssistChip(
                onClick = { onOptionSelected(option.amountMl) },
                label = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (option.amountMl >= 330) Icons.Default.LocalDrink
                        else Icons.Default.WaterDrop,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize)
                    )
                }
            )
        }
    }
}
