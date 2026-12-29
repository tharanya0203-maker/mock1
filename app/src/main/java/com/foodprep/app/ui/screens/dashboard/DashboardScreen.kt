package com.foodprep.app.ui.screens.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.ui.components.MetricProgressCard
import com.foodprep.app.ui.components.ReadinessRing
import com.foodprep.app.ui.components.SectionHeader
import com.foodprep.app.ui.components.StatusBadge
import com.foodprep.app.ui.theme.Amber100
import com.foodprep.app.ui.theme.Amber600
import com.foodprep.app.ui.theme.Amber700
import com.foodprep.app.ui.theme.Crimson100
import com.foodprep.app.ui.theme.Crimson700
import com.foodprep.app.ui.theme.Forest100
import com.foodprep.app.ui.theme.Forest700
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Forest900
import com.foodprep.app.ui.theme.Water700
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onOpenPantry: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenChecklist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.summary
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "FoodPrep",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Emergency Food Preparation & Readiness",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hero Readiness Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Forest800
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Forest900, Forest800, Forest700))
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.profile.targetDays}-Day Target",
                                style = MaterialTheme.typography.labelLarge,
                                color = Forest100
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Household Readiness",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${uiState.profile.totalPeople} people • ${nf.format(uiState.profile.dailyCaloriesNeeded)} kcal/day",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniPill("${String.format(Locale.US, "%.1f", summary.foodDaysCovered)}d food")
                                MiniPill("${String.format(Locale.US, "%.1f", summary.waterDaysCovered)}d water")
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ReadinessRing(
                            score = summary.overallScore,
                            label = summary.readinessLevel
                        )
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenPantry,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pantry")
                }
                FilledTonalButton(
                    onClick = onOpenCalculator,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Plan")
                }
            }
        }

        // Core Coverage Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricProgressCard(
                    title = "Food Calories",
                    valueText = "${String.format(Locale.US, "%.1f", summary.foodDaysCovered)} days",
                    subtitle = "${nf.format(summary.totalCaloriesStored)} / ${nf.format(summary.targetCaloriesTotal)} kcal",
                    progressPercent = summary.foodCoveragePercent,
                    accentColor = Forest700,
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                MetricProgressCard(
                    title = "Water Reserve",
                    valueText = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)} days",
                    subtitle = "${String.format(Locale.US, "%.0f", summary.totalWaterLitersStored)} / ${String.format(Locale.US, "%.0f", summary.targetWaterLitersTotal)} L",
                    progressPercent = summary.waterCoveragePercent,
                    accentColor = Water700,
                    icon = Icons.Rounded.WaterDrop,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Checklist Summary Card
        item {
            Card(
                onClick = onOpenChecklist,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Readiness Checklists",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "${summary.completedChecklistCount}/${summary.totalChecklistCount} done",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (summary.checklistCoveragePercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        // Priority Alerts
        if (summary.priorityAlerts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Priority Alerts",
                    trailing = "${summary.priorityAlerts.size} action${if (summary.priorityAlerts.size == 1) "" else "s"}"
                )
            }
            items(summary.priorityAlerts) { alert ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Amber100
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = Amber700,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = alert,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Amber700
                        )
                    }
                }
            }
        }

        // Next to Rotate (FIFO Queue)
        if (uiState.rotationQueue.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Rotate First (FIFO)",
                    trailing = "Soonest expiry"
                )
            }
            items(uiState.rotationQueue, key = { it.id }) { item ->
                RotationRowCard(item = item)
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MiniPill(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun RotationRowCard(item: FoodItem) {
    val status = item.expiryStatus()
    val days = item.daysUntilExpiry()
    val (bgColor, fgColor) = when (status) {
        ExpiryStatus.EXPIRED -> Crimson100 to Crimson700
        ExpiryStatus.EXPIRING_SOON -> Amber100 to Amber700
        ExpiryStatus.ROTATE_NEXT -> Amber100.copy(alpha = 0.6f) to Amber600
        ExpiryStatus.FRESH -> Forest100 to Forest700
    }
    val dateBadge = when {
        days < 0 -> "Expired ${-days}d ago"
        days == 0L -> "Expires today"
        else -> "${days}d left"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${item.quantity} ${item.unit} • ${item.location.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(text = dateBadge, containerColor = bgColor, contentColor = fgColor)
        }
    }
}
