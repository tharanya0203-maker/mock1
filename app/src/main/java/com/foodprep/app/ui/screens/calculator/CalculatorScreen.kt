package com.foodprep.app.ui.screens.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.HouseholdProfile
import com.foodprep.app.domain.model.SupplyRecommendation
import com.foodprep.app.ui.components.FoodCategoryIllustration
import com.foodprep.app.ui.components.MaxContentWidth
import com.foodprep.app.ui.components.SectionHeader
import com.foodprep.app.ui.theme.Cream100
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Fresh100
import com.foodprep.app.ui.theme.Fresh500
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water700
import com.foodprep.app.ui.theme.White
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompact = maxWidth < 360.dp
            val hPad = if (isCompact) 12.dp else 16.dp

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = MaxContentWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(hPad),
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
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Household Size", style = MaterialTheme.typography.titleMedium)
                            CounterRow(
                                label = "Adults",
                                helper = "2,200 kcal / day",
                                value = profile.adults,
                                onDecrement = {
                                    onUpdateProfile { p -> p.copy(adults = (p.adults - 1).coerceAtLeast(0)) }
                                },
                                onIncrement = {
                                    onUpdateProfile { p -> p.copy(adults = (p.adults + 1).coerceAtMost(20)) }
                                }
                            )
                            CounterRow(
                                label = "Children",
                                helper = "1,600 kcal / day",
                                value = profile.children,
                                onDecrement = {
                                    onUpdateProfile { p -> p.copy(children = (p.children - 1).coerceAtLeast(0)) }
                                },
                                onIncrement = {
                                    onUpdateProfile { p -> p.copy(children = (p.children + 1).coerceAtMost(20)) }
                                }
                            )
                            CounterRow(
                                label = "Seniors",
                                helper = "1,850 kcal / day",
                                value = profile.seniors,
                                onDecrement = {
                                    onUpdateProfile { p -> p.copy(seniors = (p.seniors - 1).coerceAtLeast(0)) }
                                },
                                onIncrement = {
                                    onUpdateProfile { p -> p.copy(seniors = (p.seniors + 1).coerceAtMost(20)) }
                                }
                            )
                            CounterRow(
                                label = "Pets",
                                helper = "+0.75 L water / day",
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
                                    Text("Hot / Humid Climate", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Raises water target to 5 L/person/day",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = profile.hotClimate,
                                    onCheckedChange = { checked ->
                                        onUpdateProfile { p -> p.copy(hotClimate = checked) }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = White,
                                        checkedTrackColor = Fresh500
                                    )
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
                                    label = { Text("${days} days") },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Forest800,
                                        selectedLabelColor = White
                                    )
                                )
                            }
                        }
                    }
                }

                // Calculated Totals
                if (plan != null) {
                    item {
                        if (isCompact) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PlanTotalTile(
                                    title = "Total Calories",
                                    value = nf.format(plan.totalCaloriesRequired),
                                    subtitle = "kcal for ${plan.targetDays}d",
                                    bg = Fresh100,
                                    fg = Forest800,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                PlanTotalTile(
                                    title = "Total Water",
                                    value = "${String.format(Locale.US, "%.0f", plan.totalWaterLitersRequired)} L",
                                    subtitle = "${String.format(Locale.US, "%.0f", plan.drinkingWaterLiters)}L drink • ${String.format(Locale.US, "%.0f", plan.cookingHygieneWaterLiters)}L use",
                                    bg = Water100,
                                    fg = Water700,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlanTotalTile(
                                    title = "Total Calories",
                                    value = nf.format(plan.totalCaloriesRequired),
                                    subtitle = "kcal for ${plan.targetDays}d",
                                    bg = Fresh100,
                                    fg = Forest800,
                                    modifier = Modifier.weight(1f)
                                )
                                PlanTotalTile(
                                    title = "Total Water",
                                    value = "${String.format(Locale.US, "%.0f", plan.totalWaterLitersRequired)} L",
                                    subtitle = "${String.format(Locale.US, "%.0f", plan.drinkingWaterLiters)}L drink • ${String.format(Locale.US, "%.0f", plan.cookingHygieneWaterLiters)}L use",
                                    bg = Water100,
                                    fg = Water700,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = "Recommended Staples",
                            trailing = "Tap Add to log"
                        )
                    }

                    items(plan.recommendations, key = { it.name }) { rec ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FoodCategoryIllustration(category = rec.category, size = 50.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatQty(rec.quantity)} ${rec.unit} • ${nf.format((rec.quantity * rec.caloriesPerUnit).toInt())} kcal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    FilledTonalButton(
                                        onClick = { onAddToPantry(rec) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Fresh100,
                                            contentColor = Forest800
                                        )
                                    ) {
                                        Icon(
                                            Icons.Rounded.AddShoppingCart,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add")
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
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
}

@Composable
private fun PlanTotalTile(
    title: String,
    value: String,
    subtitle: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = fg)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineSmall, color = fg)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CounterRow(
    label: String,
    helper: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = helper,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = onDecrement,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Cream100,
                    contentColor = Forest800
                )
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label")
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            FilledTonalIconButton(
                onClick = onIncrement,
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Fresh100,
                    contentColor = Forest800
                )
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label")
            }
        }
    }
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
