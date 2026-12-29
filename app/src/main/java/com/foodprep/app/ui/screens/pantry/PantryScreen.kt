package com.foodprep.app.ui.screens.pantry

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.StorageLocation
import com.foodprep.app.domain.model.WaterContainerType
import com.foodprep.app.domain.model.WaterSupply
import com.foodprep.app.ui.components.FoodCategoryIllustration
import com.foodprep.app.ui.components.MaxContentWidth
import com.foodprep.app.ui.components.StatusBadge
import com.foodprep.app.ui.components.WaterReserveIllustration
import com.foodprep.app.ui.theme.Amber100
import com.foodprep.app.ui.theme.Amber700
import com.foodprep.app.ui.theme.Cream100
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Fresh100
import com.foodprep.app.ui.theme.Fresh600
import com.foodprep.app.ui.theme.Terracotta100
import com.foodprep.app.ui.theme.Terracotta700
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water700
import com.foodprep.app.ui.theme.White
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryScreen(
    uiState: PantryUiState,
    onSelectTab: (PantryTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (FoodCategory?) -> Unit,
    onUpsertFood: (FoodItem) -> Unit,
    onAdjustFoodQty: (String, Double) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteFood: (String) -> Unit,
    onUpsertWater: (WaterSupply) -> Unit,
    onMarkWaterRotated: (String) -> Unit,
    onDeleteWater: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingFood by remember { mutableStateOf<FoodItem?>(null) }
    var showFoodDialog by remember { mutableStateOf(false) }
    var editingWater by remember { mutableStateOf<WaterSupply?>(null) }
    var showWaterDialog by remember { mutableStateOf(false) }
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (uiState.activeTab == PantryTab.FOOD) {
                        editingFood = null
                        showFoodDialog = true
                    } else {
                        editingWater = null
                        showWaterDialog = true
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = Forest800,
                contentColor = White
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (uiState.activeTab == PantryTab.FOOD) "Add food item" else "Add water reserve"
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            val hPad = if (maxWidth < 360.dp) 12.dp else 16.dp

            Column(
                modifier = Modifier
                    .widthIn(max = MaxContentWidth)
                    .fillMaxSize()
                    .padding(horizontal = hPad)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Emergency Pantry",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (uiState.activeTab == PantryTab.FOOD) {
                                "${uiState.allFoodItems.size} items • ${nf.format(uiState.totalCalories)} kcal stored"
                            } else {
                                "${uiState.waterSupplies.size} reserves • ${String.format(Locale.US, "%.1f", uiState.totalWaterLiters)} L stored"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    PantryTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = uiState.activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = PantryTab.entries.size
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = Forest800,
                                activeContentColor = White,
                                inactiveContainerColor = MaterialTheme.colorScheme.surface,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(tab.label)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedContent(
                    targetState = uiState.activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "pantryTabContent"
                ) { activeTab ->
                    if (activeTab == PantryTab.FOOD) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search food, location, notes...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchChange("") }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = Fresh600,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = uiState.selectedCategory == null,
                                    onClick = { onSelectCategory(null) },
                                    label = { Text("All") },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Fresh100,
                                        selectedLabelColor = Forest800
                                    )
                                )
                                FoodCategory.entries.forEach { category ->
                                    FilterChip(
                                        selected = uiState.selectedCategory == category,
                                        onClick = {
                                            onSelectCategory(if (uiState.selectedCategory == category) null else category)
                                        },
                                        label = { Text(category.label) },
                                        shape = RoundedCornerShape(999.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Fresh100,
                                            selectedLabelColor = Forest800
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (uiState.filteredFoodItems.isEmpty()) {
                                    item {
                                        EmptyPantryCard(
                                            message = "No matching food items yet. Tap + to add emergency food stock."
                                        )
                                    }
                                } else {
                                    items(uiState.filteredFoodItems, key = { it.id }) { item ->
                                        FoodInventoryCard(
                                            item = item,
                                            onDecrement = { onAdjustFoodQty(item.id, -1.0) },
                                            onIncrement = { onAdjustFoodQty(item.id, 1.0) },
                                            onToggleFavorite = { onToggleFavorite(item.id) },
                                            onEdit = {
                                                editingFood = item
                                                showFoodDialog = true
                                            },
                                            onDelete = { onDeleteFood(item.id) }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 84.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (uiState.waterSupplies.isEmpty()) {
                                item {
                                    EmptyPantryCard(
                                        message = "No water reserves logged yet. Tap + to track jugs, bottles, or drums."
                                    )
                                }
                            } else {
                                items(uiState.waterSupplies, key = { it.id }) { supply ->
                                    WaterReserveCard(
                                        supply = supply,
                                        onMarkRotated = { onMarkWaterRotated(supply.id) },
                                        onEdit = {
                                            editingWater = supply
                                            showWaterDialog = true
                                        },
                                        onDelete = { onDeleteWater(supply.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFoodDialog) {
        FoodItemDialog(
            initial = editingFood,
            onDismiss = { showFoodDialog = false },
            onSave = { item ->
                onUpsertFood(item)
                showFoodDialog = false
            }
        )
    }

    if (showWaterDialog) {
        WaterSupplyDialog(
            initial = editingWater,
            onDismiss = { showWaterDialog = false },
            onSave = { supply ->
                onUpsertWater(supply)
                showWaterDialog = false
            }
        )
    }
}

@Composable
private fun EmptyPantryCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.padding(24.dp)) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FoodInventoryCard(
    item: FoodItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
    val expiryLabel = when {
        days < 0 -> "Expired"
        days <= 30 -> "${days}d left"
        else -> item.expiryDateIso
    }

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
                FoodCategoryIllustration(category = item.category, size = 54.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(text = expiryLabel, containerColor = badgeBg, contentColor = badgeFg)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.category.label} • ${item.location.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${formatQty(item.quantity)} ${item.unit}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Forest800
                    )
                    Text(
                        text = "${nf.format(item.totalCalories)} kcal total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                            tint = if (item.isFavorite) Terracotta700 else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Cream100,
                            contentColor = Forest800
                        )
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(18.dp))
                    }
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Fresh100,
                            contentColor = Forest800
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit item", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete item",
                            tint = Terracotta700,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaterReserveCard(
    supply: WaterSupply,
    onMarkRotated: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val needsRotation = supply.needsRotation()
    val months = supply.monthsSinceRotation()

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
                WaterReserveIllustration(needsRotation = needsRotation, size = 54.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = supply.label,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${supply.containerType.label} • ${String.format(Locale.US, "%.1f", supply.liters)} L",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(
                    text = if (needsRotation) "Rotate (${months}m)" else "Fresh (${months}m)",
                    containerColor = if (needsRotation) Amber100 else Water100,
                    contentColor = if (needsRotation) Amber700 else Water700
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onMarkRotated) {
                    Icon(Icons.Rounded.Autorenew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Rotated")
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit water supply", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete water supply",
                            tint = Terracotta700,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FoodItemDialog(
    initial: FoodItem?,
    onDismiss: () -> Unit,
    onSave: (FoodItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var quantityText by remember { mutableStateOf(initial?.let { formatQty(it.quantity) } ?: "1") }
    var unit by remember { mutableStateOf(initial?.unit ?: "kg") }
    var caloriesText by remember { mutableStateOf(initial?.caloriesPerUnit?.toString() ?: "350") }
    var expiryIso by remember {
        mutableStateOf(initial?.expiryDateIso ?: LocalDate.now().plusMonths(12).toString())
    }
    var category by remember { mutableStateOf(initial?.category ?: FoodCategory.CANNED_GOODS) }
    var location by remember { mutableStateOf(initial?.location ?: StorageLocation.COOL_PANTRY) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initial == null) "Add Food Item" else "Edit Food Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it },
                        label = { Text("kcal / unit") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiryIso,
                        onValueChange = { expiryIso = it },
                        label = { Text("Expiry (YYYY-MM-DD)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        FoodCategory.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    category = option
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = locationExpanded,
                    onExpandedChange = { locationExpanded = it }
                ) {
                    OutlinedTextField(
                        value = location.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Storage Location") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = locationExpanded,
                        onDismissRequest = { locationExpanded = false }
                    ) {
                        StorageLocation.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    location = option
                                    locationExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0
                    val kcal = caloriesText.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val safeDate = runCatching { LocalDate.parse(expiryIso.trim()).toString() }
                        .getOrDefault(LocalDate.now().plusMonths(12).toString())
                    onSave(
                        FoodItem(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            category = category,
                            quantity = qty,
                            unit = unit.trim().ifEmpty { "units" },
                            caloriesPerUnit = kcal,
                            expiryDateIso = safeDate,
                            location = location,
                            notes = notes.trim()
                        )
                    )
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WaterSupplyDialog(
    initial: WaterSupply?,
    onDismiss: () -> Unit,
    onSave: (WaterSupply) -> Unit
) {
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var litersText by remember { mutableStateOf(initial?.liters?.toString() ?: "20") }
    var container by remember { mutableStateOf(initial?.containerType ?: WaterContainerType.WATER_JUG) }
    var lastRotated by remember { mutableStateOf(initial?.lastRotatedIso ?: LocalDate.now().toString()) }
    var containerExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(if (initial == null) "Add Water Reserve" else "Edit Water Reserve") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Container Label") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { litersText = it },
                    label = { Text("Volume (Liters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = containerExpanded,
                    onExpandedChange = { containerExpanded = it }
                ) {
                    OutlinedTextField(
                        value = container.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Container Type") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = containerExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = containerExpanded,
                        onDismissRequest = { containerExpanded = false }
                    ) {
                        WaterContainerType.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    container = option
                                    containerExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = lastRotated,
                    onValueChange = { lastRotated = it },
                    label = { Text("Last Rotated (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val liters = litersText.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 10.0
                    val safeDate = runCatching { LocalDate.parse(lastRotated.trim()).toString() }
                        .getOrDefault(LocalDate.now().toString())
                    onSave(
                        WaterSupply(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            label = label.trim(),
                            liters = liters,
                            containerType = container,
                            lastRotatedIso = safeDate,
                            treated = true
                        )
                    )
                },
                enabled = label.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
