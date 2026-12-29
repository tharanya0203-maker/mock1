package com.foodprep.app.ui.screens.dashboard

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.ui.components.FoodCategoryIllustration
import com.foodprep.app.ui.components.HeroPantryIllustration
import com.foodprep.app.ui.components.MaxContentWidth
import com.foodprep.app.ui.components.MetricProgressCard
import com.foodprep.app.ui.components.ReadinessRing
import com.foodprep.app.ui.components.SectionHeader
import com.foodprep.app.ui.components.StatusBadge
import com.foodprep.app.ui.theme.Amber100
import com.foodprep.app.ui.theme.Amber700
import com.foodprep.app.ui.theme.Cream100
import com.foodprep.app.ui.theme.Forest700
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Forest900
import com.foodprep.app.ui.theme.Fresh100
import com.foodprep.app.ui.theme.Fresh400
import com.foodprep.app.ui.theme.Fresh500
import com.foodprep.app.ui.theme.Fresh600
import com.foodprep.app.ui.theme.Terracotta100
import com.foodprep.app.ui.theme.Terracotta700
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water700
import com.foodprep.app.ui.theme.White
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
    val animatedChecklist by animateFloatAsState(
        targetValue = (summary.checklistCoveragePercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(650),
        label = "checklistProgress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val horizontalPadding = if (isCompact) 12.dp else 16.dp

        LazyColumn(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(Forest800, Fresh600))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "FoodPrep",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Emergency Pantry & Readiness",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    StatusBadge(
                        text = "${uiState.profile.targetDays}d goal",
                        containerColor = Fresh100,
                        contentColor = Forest800
                    )
                }
            }

            // Hero Readiness Banner with Pantry Illustration
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(28.dp),
                    color = Forest800
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(Forest900, Forest800, Fresh600))
                            )
                    ) {
                        // Subtle decorative circles for organic editorial depth
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 4.dp, top = 4.dp)
                                .size(110.dp)
                                .clip(CircleShape)
                                .background(Fresh400.copy(alpha = 0.14f))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 12.dp, bottom = 6.dp)
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(White.copy(alpha = 0.06f))
                        )

                        Column(modifier = Modifier.padding(if (isCompact) 16.dp else 20.dp)) {
                            if (isCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ReadinessRing(
                                        score = summary.overallScore,
                                        label = summary.readinessLevel,
                                        size = 112.dp,
                                        strokeWidth = 10.dp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Household Readiness",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = White
                                    )
                                    Text(
                                        text = "${uiState.profile.totalPeople} people • ${nf.format(uiState.profile.dailyCaloriesNeeded)} kcal/day",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = White.copy(alpha = 0.86f)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            color = White.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "OFFLINE READY",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Fresh100,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Household\nReadiness",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = White
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "${uiState.profile.totalPeople} people • ${nf.format(uiState.profile.dailyCaloriesNeeded)} kcal/day",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = White.copy(alpha = 0.86f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    ReadinessRing(
                                        score = summary.overallScore,
                                        label = summary.readinessLevel,
                                        size = 122.dp,
                                        strokeWidth = 11.dp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HeroPill("${String.format(Locale.US, "%.1f", summary.foodDaysCovered)}d food")
                                    HeroPill("${String.format(Locale.US, "%.1f", summary.waterDaysCovered)}d water")
                                }
                                HeroPantryIllustration(
                                    modifier = Modifier.size(width = 88.dp, height = 56.dp)
                                )
                            }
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
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Forest800,
                            contentColor = White
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Pantry", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenCalculator,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Supply Plan", maxLines = 1)
                    }
                }
            }

            // Responsive Food & Water Metrics
            item {
                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricProgressCard(
                            title = "Food Calories",
                            valueText = "${String.format(Locale.US, "%.1f", summary.foodDaysCovered)} days",
                            subtitle = "${nf.format(summary.totalCaloriesStored)} / ${nf.format(summary.targetCaloriesTotal)} kcal",
                            progressPercent = summary.foodCoveragePercent,
                            accentColor = Fresh600,
                            softBgColor = Fresh100,
                            icon = Icons.Rounded.LocalFireDepartment,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MetricProgressCard(
                            title = "Water Reserve",
                            valueText = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)} days",
                            subtitle = "${String.format(Locale.US, "%.0f", summary.totalWaterLitersStored)} / ${String.format(Locale.US, "%.0f", summary.targetWaterLitersTotal)} L",
                            progressPercent = summary.waterCoveragePercent,
                            accentColor = Water700,
                            softBgColor = Water100,
                            icon = Icons.Rounded.WaterDrop,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricProgressCard(
                            title = "Food Calories",
                            valueText = "${String.format(Locale.US, "%.1f", summary.foodDaysCovered)} days",
                            subtitle = "${nf.format(summary.totalCaloriesStored)} / ${nf.format(summary.targetCaloriesTotal)} kcal",
                            progressPercent = summary.foodCoveragePercent,
                            accentColor = Fresh600,
                            softBgColor = Fresh100,
                            icon = Icons.Rounded.LocalFireDepartment,
                            modifier = Modifier.weight(1f)
                        )
                        MetricProgressCard(
                            title = "Water Reserve",
                            valueText = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)} days",
                            subtitle = "${String.format(Locale.US, "%.0f", summary.totalWaterLitersStored)} / ${String.format(Locale.US, "%.0f", summary.targetWaterLitersTotal)} L",
                            progressPercent = summary.waterCoveragePercent,
                            accentColor = Water700,
                            softBgColor = Water100,
                            icon = Icons.Rounded.WaterDrop,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Readiness Checklist Overview Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenChecklist),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Cream100),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Checklist,
                                        contentDescription = null,
                                        tint = Forest800
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Readiness Checklists",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${summary.completedChecklistCount} of ${summary.totalChecklistCount} steps complete",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { animatedChecklist },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = Fresh500,
                            trackColor = Fresh100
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
                        shape = RoundedCornerShape(18.dp),
                        color = Amber100,
                        border = BorderStroke(1.dp, Amber700.copy(alpha = 0.14f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(White.copy(alpha = 0.72f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = Amber700,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = alert,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Amber700,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // Rotate First (FIFO Queue) with Food Illustrations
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

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun HeroPill(text: String) {
    Surface(
        color = White.copy(alpha = 0.18f),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun RotationRowCard(item: FoodItem) {
    val status = item.expiryStatus()
    val days = item.daysUntilExpiry()
    val (bgColor, fgColor) = when (status) {
        ExpiryStatus.EXPIRED -> Terracotta100 to Terracotta700
        ExpiryStatus.EXPIRING_SOON -> Amber100 to Amber700
        ExpiryStatus.ROTATE_NEXT -> Cream100 to Amber700
        ExpiryStatus.FRESH -> Fresh100 to Forest700
    }
    val dateBadge = when {
        days < 0 -> "Expired"
        days == 0L -> "Today"
        else -> "${days}d left"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodCategoryIllustration(category = item.category, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatQty(item.quantity)} ${item.unit} • ${item.location.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(text = dateBadge, containerColor = bgColor, contentColor = fgColor)
        }
    }
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
