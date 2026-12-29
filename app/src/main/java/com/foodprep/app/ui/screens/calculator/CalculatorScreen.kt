package com.foodprep.app.ui.screens.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.SupplyRecommendation
import com.foodprep.app.ui.components.SectionHeader
import com.foodprep.app.ui.theme.Forest100
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water700
import java.text.NumberFormat
import java.util.Locale

private val TARGET_DAY_OPTIONS = listOf(3, 7, 14, 30, 90)

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    onUpdateProfile: ((HouseholdProfile) -> HouseholdProfile) -> Unit,
    onAddToPantry: (SupplyRecommendation) -> Unit,
    onClearFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())
    val profile = uiState.profile
    val plan = uiState.plan

    LaunchedEffect(uiState.lastAddedMessage) {
        val message = uiState.lastAddedMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onClearFeedback()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Supply Plan Calculator",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Auto-sized emergency food & water plan for your household",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Household Steppers
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Household Size", style = MaterialTheme.typography.titleMedium)
                        CounterRow(
                            label = "Adults (2,200 kcal/d)",
                            value = profile.adults,
                            onDecrement = {
                                onUpdateProfile { p -> p.copy(adults = (p.adults - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateProfile { p -> p.copy(adults = (p.adults + 1).coerceAtMost(20)) }
                            }
                        )
                        CounterRow(
                            label = "Children (1,600 kcal/d)",
                            value = profile.children,
                            onDecrement = {
                                onUpdateProfile { p -> p.copy(children = (p.children - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateProfile { p -> p.copy(children = (p.children + 1).coerceAtMost(20)) }
                            }
                        )
                        CounterRow(
                            label = "Seniors (1,850 kcal/d)",
                            value = profile.seniors,
                            onDecrement = {
                                onUpdateProfile { p -> p.copy(seniors = (p.seniors - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateProfile { p -> p.copy(seniors = (p.seniors + 1).coerceAtMost(20)) }
                            }
                        )
                        CounterRow(
                            label = "Pets (+0.75 L water/d)",
                            value = profile.pets,
                            onDecrement = {
                                onUpdateProfile { p -> p.copy(pets = (p.pets - 1).coerceAtLeast(0)) }
                            },
                            onIncrement = {
                                onUpdateProfile { p -> p.copy(pets = (p.pets + 1).coerceAtMost(10)) }
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hot / Humid Climate", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Increases water target from 4 L to 5 L/person/day",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = profile.hotClimate,
                                onCheckedChange = { checked ->
                                    onUpdateProfile { p -> p.copy(hotClimate = checked) }
                                }
                            )
                        }
                    }
                }
            }

            // Target duration selector
            item {
                Column {
                    SectionHeader(title = "Target Duration")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TARGET_DAY_OPTIONS.forEach { days ->
                            FilterChip(
                                selected = profile.targetDays == days,
                                onClick = { onUpdateProfile { p -> p.copy(targetDays = days) } },
                                label = { Text("${days} days") }
                            )
                        }
                    }
                }
            }

            // Calculated Totals
            if (plan != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = Forest100
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Total Calories",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Forest800
                                )
                                Text(
                                    text = "${nf.format(plan.totalCaloriesRequired)}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Forest800
                                )
                                Text(
                                    text = "kcal for ${plan.targetDays}d",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Forest800.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = Water100
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Total Water",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Water700
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", plan.totalWaterLitersRequired)} L",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Water700
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.0f", plan.drinkingWaterLiters)}L drink • ${String.format(Locale.US, "%.0f", plan.cookingHygieneWaterLiters)}L use",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Water700.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Recommended Staples",
                        trailing = "Tap to log in Pantry"
                    )
                }

                items(plan.recommendations, key = { it.name }) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${formatQty(rec.quantity)} ${rec.unit} • ${nf.format((rec.quantity * rec.caloriesPerUnit).toInt())} kcal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(onClick = { onAddToPantry(rec) }) {
                                    Icon(
                                        Icons.Rounded.AddShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add")
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = rec.storageTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CounterRow(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            FilledTonalIconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
            }
        }
    }
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
