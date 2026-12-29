package com.foodprep.app.ui.screens.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.EmergencyGuide
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.ui.components.FoodCategoryIllustration
import com.foodprep.app.ui.components.FoodPrepLogo
import com.foodprep.app.ui.components.GuideCategoryIcon
import com.foodprep.app.ui.components.HeroPantryIllustration
import com.foodprep.app.ui.components.MaxContentWidth
import com.foodprep.app.ui.components.MetricProgressCard
import com.foodprep.app.ui.components.ReadinessRing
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
import java.time.LocalTime
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAdjustFoodQty: (String, Double) -> Unit,
    onOpenPantry: () -> Unit,
    onOpenPantryCategory: (FoodCategory) -> Unit,
    onOpenWaterReserve: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenGuides: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.summary
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())
    val animatedChecklist by animateFloatAsState(
        targetValue = (summary.checklistCoveragePercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(650),
        label = "checklistProgress"
    )
    val greeting = remember { timeOfDayGreeting() }

    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var selectedGuide by remember { mutableStateOf<EmergencyGuide?>(null) }

    // Keep dialog food item in sync with live state (favorite & quantity updates)
    val activeFoodDialogItem = selectedFood?.let { current ->
        uiState.featuredFoods.find { it.id == current.id }
            ?: uiState.favoriteFoods.find { it.id == current.id }
            ?: uiState.searchMatchingFoods.find { it.id == current.id }
            ?: uiState.rotationQueue.find { it.id == current.id }
            ?: current
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isCompact = maxWidth < 360.dp
        val hPad = if (isCompact) 12.dp else 16.dp

        LazyColumn(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = hPad, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Logo & Brand Header + Goal Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        FoodPrepLogo(size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "FoodPrep",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Emergency Food & Readiness",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenCalculator,
                        shape = RoundedCornerShape(999.dp),
                        color = Fresh100
                    ) {
                        Text(
                            text = "${uiState.profile.targetDays}d goal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Forest800,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Welcome Message
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "$greeting!",
                        style = MaterialTheme.typography.titleLarge,
                        color = Forest800
                    )
                    Text(
                        text = "Keep your ${uiState.profile.totalPeople}-person pantry stocked, rotated, and ready for anything.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3. Functional Global Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search emergency foods, categories, guides...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Forest800
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = Fresh600,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Live Search Results Mode vs Full Dashboard Content
            if (uiState.isSearching) {
                item {
                    SearchResultsSection(
                        uiState = uiState,
                        onFoodClick = { selectedFood = it },
                        onToggleFavorite = onToggleFavorite,
                        onCategoryClick = onOpenPantryCategory,
                        onGuideClick = { selectedGuide = it },
                        onClearSearch = { onSearchChange("") }
                    )
                }
            } else {
                // 4. Readiness Information Hero Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clickable(onClick = onOpenCalculator),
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
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 6.dp, top = 6.dp)
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(Fresh400.copy(alpha = 0.14f))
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
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Readiness Overview",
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
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Readiness\nOverview",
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
                                            size = 120.dp,
                                            strokeWidth = 11.dp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HeroPill(
                                            text = "${String.format(Locale.US, "%.1f", summary.foodDaysCovered)}d food",
                                            onClick = onOpenPantry
                                        )
                                        HeroPill(
                                            text = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)}d water",
                                            onClick = onOpenWaterReserve
                                        )
                                    }
                                    HeroPantryIllustration(
                                        modifier = Modifier.size(width = 86.dp, height = 52.dp)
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
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Forest800,
                                contentColor = White
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage Pantry", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenCalculator,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Plan Supplies", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                // Tappable Food & Water Readiness Metrics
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenPantry)
                            )
                            MetricProgressCard(
                                title = "Water Reserve",
                                valueText = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)} days",
                                subtitle = "${String.format(Locale.US, "%.0f", summary.totalWaterLitersStored)} / ${String.format(Locale.US, "%.0f", summary.targetWaterLitersTotal)} L",
                                progressPercent = summary.waterCoveragePercent,
                                accentColor = Water700,
                                softBgColor = Water100,
                                icon = Icons.Rounded.WaterDrop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenWaterReserve)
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
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(onClick = onOpenPantry)
                            )
                            MetricProgressCard(
                                title = "Water Reserve",
                                valueText = "${String.format(Locale.US, "%.1f", summary.waterDaysCovered)} days",
                                subtitle = "${String.format(Locale.US, "%.0f", summary.totalWaterLitersStored)} / ${String.format(Locale.US, "%.0f", summary.targetWaterLitersTotal)} L",
                                progressPercent = summary.waterCoveragePercent,
                                accentColor = Water700,
                                softBgColor = Water100,
                                icon = Icons.Rounded.WaterDrop,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(onClick = onOpenWaterReserve)
                            )
                        }
                    }
                }

                // 5. Food Categories (Tappable rounded category cards -> Pantry filtered)
                item {
                    ActionSectionHeader(
                        title = "Food Categories",
                        actionLabel = "View all",
                        onAction = onOpenPantry
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodCategory.entries.forEach { category ->
                            val count = uiState.categoryCounts[category] ?: 0
                            CategoryTileCard(
                                category = category,
                                itemCount = count,
                                onClick = { onOpenPantryCategory(category) }
                            )
                        }
                    }
                }

                // 6. Featured Emergency Foods (Horizontal carousel with working Favorites!)
                if (uiState.featuredFoods.isNotEmpty()) {
                    item {
                        ActionSectionHeader(
                            title = "Featured Emergency Foods",
                            actionLabel = "See all",
                            onAction = onOpenPantry
                        )
                    }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.featuredFoods, key = { it.id }) { item ->
                                FeaturedFoodCard(
                                    item = item,
                                    onCardClick = { selectedFood = item },
                                    onToggleFavorite = { onToggleFavorite(item.id) }
                                )
                            }
                        }
                    }
                }

                // 7. Favorites Preview Section
                item {
                    ActionSectionHeader(
                        title = "Saved Favorites",
                        actionLabel = if (uiState.favoriteFoods.isNotEmpty()) "${uiState.favoriteFoods.size} saved" else "Browse",
                        onAction = onOpenPantry
                    )
                }
                item {
                    AnimatedContent(
                        targetState = uiState.favoriteFoods.isEmpty(),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "favoritesPreview"
                    ) { isEmpty ->
                        if (isEmpty) {
                            Card(
                                onClick = onOpenPantry,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Terracotta100),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            tint = Terracotta700
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "No favorites saved yet",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "Tap the heart on any emergency food to pin essentials here.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.favoriteFoods.take(3).forEach { fav ->
                                    CompactFoodRowCard(
                                        item = fav,
                                        onClick = { selectedFood = fav },
                                        onToggleFavorite = { onToggleFavorite(fav.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 8. Readiness Checklist Card (Tappable)
                item {
                    Card(
                        onClick = onOpenChecklist,
                        modifier = Modifier.fillMaxWidth(),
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

                // 9. Priority Alerts (Tappable -> relevant screen)
                if (summary.priorityAlerts.isNotEmpty()) {
                    item {
                        ActionSectionHeader(
                            title = "Priority Alerts",
                            actionLabel = "Resolve",
                            onAction = onOpenPantry
                        )
                    }
                    items(summary.priorityAlerts) { alert ->
                        val isWaterAlert = alert.contains("water", ignoreCase = true)
                        Surface(
                            onClick = { if (isWaterAlert) onOpenWaterReserve() else onOpenPantry() },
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

                // 10. Preparation Guides Preview
                if (uiState.guidePreviews.isNotEmpty()) {
                    item {
                        ActionSectionHeader(
                            title = "Preparation Guides",
                            actionLabel = "All guides",
                            onAction = onOpenGuides
                        )
                    }
                    items(uiState.guidePreviews, key = { it.id }) { guide ->
                        GuidePreviewCard(
                            guide = guide,
                            onClick = { selectedGuide = guide }
                        )
                    }
                }

                // 11. Rotate First (FIFO Queue)
                if (uiState.rotationQueue.isNotEmpty()) {
                    item {
                        ActionSectionHeader(
                            title = "Rotate First (FIFO)",
                            actionLabel = "Pantry",
                            onAction = onOpenPantry
                        )
                    }
                    items(uiState.rotationQueue, key = { "fifo-${it.id}" }) { item ->
                        CompactFoodRowCard(
                            item = item,
                            onClick = { selectedFood = item },
                            onToggleFavorite = { onToggleFavorite(item.id) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    // Interactive Quick-Detail Modal for any Food Item tapped on Home
    activeFoodDialogItem?.let { item ->
        FoodQuickDetailDialog(
            item = item,
            onDismiss = { selectedFood = null },
            onToggleFavorite = { onToggleFavorite(item.id) },
            onDecrement = { onAdjustFoodQty(item.id, -1.0) },
            onIncrement = { onAdjustFoodQty(item.id, 1.0) },
            onOpenInPantry = {
                selectedFood = null
                onOpenPantryCategory(item.category)
            }
        )
    }

    // Interactive Guide Reader Modal for any Guide tapped on Home
    selectedGuide?.let { guide ->
        GuidePreviewDialog(
            guide = guide,
            onDismiss = { selectedGuide = null },
            onOpenAllGuides = {
                selectedGuide = null
                onOpenGuides()
            }
        )
    }
}

@Composable
private fun ActionSectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(
            onClick = onAction,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = Fresh600
            )
        }
    }
}

@Composable
private fun HeroPill(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = White.copy(alpha = 0.20f),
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
private fun CategoryTileCard(
    category: FoodCategory,
    itemCount: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(102.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FoodCategoryIllustration(category = category, size = 48.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category.label.substringBefore(" &").substringBefore(" "),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$itemCount item${if (itemCount == 1) "" else "s"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeaturedFoodCard(
    item: FoodItem,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())
    val status = item.expiryStatus()
    val days = item.daysUntilExpiry()
    val (badgeBg, badgeFg) = when (status) {
        ExpiryStatus.EXPIRED -> Terracotta100 to Terracotta700
        ExpiryStatus.EXPIRING_SOON -> Amber100 to Amber700
        ExpiryStatus.ROTATE_NEXT -> Cream100 to Amber700
        ExpiryStatus.FRESH -> Fresh100 to Forest800
    }
    val statusText = when {
        days < 0 -> "Expired"
        days <= 30 -> "${days}d left"
        else -> "Fresh"
    }

    Card(
        onClick = onCardClick,
        modifier = Modifier.width(172.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FoodCategoryIllustration(category = item.category, size = 50.dp)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                        tint = if (item.isFavorite) Terracotta700 else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatQty(item.quantity)} ${item.unit} • ${nf.format(item.totalCalories)} kcal",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            StatusBadge(text = statusText, containerColor = badgeBg, contentColor = badgeFg)
        }
    }
}

@Composable
private fun CompactFoodRowCard(
    item: FoodItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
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
        onClick = onClick,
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
            Spacer(modifier = Modifier.width(6.dp))
            StatusBadge(text = dateBadge, containerColor = bgColor, contentColor = fgColor)
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                    tint = if (item.isFavorite) Terracotta700 else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun GuidePreviewCard(
    guide: EmergencyGuide,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GuideCategoryIcon(category = guide.category, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${guide.category.label} • ${guide.readTimeMinutes} min read",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun SearchResultsSection(
    uiState: DashboardUiState,
    onFoodClick: (FoodItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCategoryClick: (FoodCategory) -> Unit,
    onGuideClick: (EmergencyGuide) -> Unit,
    onClearSearch: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!uiState.hasSearchResults) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No results for \"${uiState.searchQuery.trim()}\"",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try searching \"rice\", \"tuna\", \"water\", or \"power outage\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onClearSearch) {
                        Text("Clear search")
                    }
                }
            }
            return
        }

        if (uiState.searchMatchingCategories.isNotEmpty()) {
            Text(
                text = "Categories (${uiState.searchMatchingCategories.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.searchMatchingCategories.forEach { category ->
                    CategoryTileCard(
                        category = category,
                        itemCount = uiState.categoryCounts[category] ?: 0,
                        onClick = { onCategoryClick(category) }
                    )
                }
            }
        }

        if (uiState.searchMatchingFoods.isNotEmpty()) {
            Text(
                text = "Emergency Foods (${uiState.searchMatchingFoods.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            uiState.searchMatchingFoods.forEach { item ->
                CompactFoodRowCard(
                    item = item,
                    onClick = { onFoodClick(item) },
                    onToggleFavorite = { onToggleFavorite(item.id) }
                )
            }
        }

        if (uiState.searchMatchingGuides.isNotEmpty()) {
            Text(
                text = "Preparation Guides (${uiState.searchMatchingGuides.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            uiState.searchMatchingGuides.forEach { guide ->
                GuidePreviewCard(
                    guide = guide,
                    onClick = { onGuideClick(guide) }
                )
            }
        }
    }
}

@Composable
private fun FoodQuickDetailDialog(
    item: FoodItem,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onOpenInPantry: () -> Unit
) {
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodCategoryIllustration(category = item.category, size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2
                    )
                    Text(
                        text = "${item.category.label} • ${item.location.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                        tint = if (item.isFavorite) Terracotta700 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Cream100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Quantity", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${formatQty(item.quantity)} ${item.unit}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Forest800
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalIconButton(
                                onClick = onDecrement,
                                modifier = Modifier.size(36.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = White,
                                    contentColor = Forest800
                                )
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                            }
                            FilledTonalIconButton(
                                onClick = onIncrement,
                                modifier = Modifier.size(36.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Fresh100,
                                    contentColor = Forest800
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                            }
                        }
                    }
                }
                Text(
                    text = "Energy stored: ${nf.format(item.totalCalories)} kcal (${nf.format(item.caloriesPerUnit)} kcal/${item.unit})",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Best before: ${item.expiryDateIso} (${item.expiryStatus().label})",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenInPantry,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Open in Pantry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun GuidePreviewDialog(
    guide: EmergencyGuide,
    onDismiss: () -> Unit,
    onOpenAllGuides: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GuideCategoryIcon(category = guide.category, size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = guide.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                guide.keySteps.forEachIndexed { idx, step ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "${idx + 1}.",
                            style = MaterialTheme.typography.labelLarge,
                            color = Forest800,
                            modifier = Modifier.width(22.dp)
                        )
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                guide.warningNote?.let { note ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Terracotta100,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Terracotta700,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onOpenAllGuides, shape = RoundedCornerShape(14.dp)) {
                Text("All Guides")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

private fun timeOfDayGreeting(): String {
    return when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
