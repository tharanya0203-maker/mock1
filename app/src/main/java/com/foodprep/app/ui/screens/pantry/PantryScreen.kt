package com.foodprep.app.ui.screens.pantry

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.ExpiryStatus
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.FoodItem
import com.foodprep.app.domain.model.StorageLocation
import com.foodprep.app.domain.model.WaterContainerType
import com.foodprep.app.domain.model.WaterSupply
import com.foodprep.app.ui.components.StatusBadge
import com.foodprep.app.ui.theme.Amber100
import com.foodprep.app.ui.theme.Amber700
import com.foodprep.app.ui.theme.Crimson100
import com.foodprep.app.ui.theme.Crimson700
import com.foodprep.app.ui.theme.Forest100
import com.foodprep.app.ui.theme.Forest700
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water700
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
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = if (uiState.activeTab == PantryTab.FOOD) "Add food item" else "Add water reserve"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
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
                        )
                    ) {
                        Text(tab.label)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.activeTab == PantryTab.FOOD) {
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
                    shape = RoundedCornerShape(14.dp)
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
                        label = { Text("All") }
                    )
                    FoodCategory.entries.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = {
                                onSelectCategory(if (uiState.selectedCategory == category) null else category)
                            },
                            label = { Text(category.label) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.filteredFoodItems.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "No matching food items. Tap + to add emergency food stock.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.filteredFoodItems, key = { it.id }) { item ->
                            FoodInventoryCard(
                                item = item,
                                onDecrement = { onAdjustFoodQty(item.id, -1.0) },
                                onIncrement = { onAdjustFoodQty(item.id, 1.0) },
                                onEdit = {
                                    editingFood = item
                                    showFoodDialog = true
                                },
                                onDelete = { onDeleteFood(item.id) }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.waterSupplies.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "No water reserves logged yet. Tap + to track jugs, bottles, or drums.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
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
private fun FoodInventoryCard(
    item: FoodItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val nf = NumberFormat.getIntegerInstance(Locale.getDefault())
    val status = item.expiryStatus()
    val days = item.daysUntilExpiry()
    val (badgeBg, badgeFg) = when (status) {
        ExpiryStatus.EXPIRED -> Crimson100 to Crimson700
        ExpiryStatus.EXPIRING_SOON -> Amber100 to Amber700
        ExpiryStatus.ROTATE_NEXT -> Amber100.copy(alpha = 0.65f) to Amber700
        ExpiryStatus.FRESH -> Forest100 to Forest700
    }
    val expiryLabel = when {
        days < 0 -> "Expired"
        days <= 30 -> "${days}d left"
        else -> item.expiryDateIso
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${item.category.label} • ${item.location.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(text = expiryLabel, containerColor = badgeBg, contentColor = badgeFg)
            }

            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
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
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${nf.format(item.totalCalories)} kcal total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                    }
                    IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit item")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete item",
                            tint = Crimson700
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = Water700,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = supply.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${supply.containerType.label} • ${String.format(Locale.US, "%.1f", supply.liters)} L",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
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
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit water supply")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete water supply",
                            tint = Crimson700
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
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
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
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiryIso,
                        onValueChange = { expiryIso = it },
                        label = { Text("Expiry (YYYY-MM-DD)") },
                        singleLine = true,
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
                enabled = name.isNotBlank()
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
        title = { Text(if (initial == null) "Add Water Reserve" else "Edit Water Reserve") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Container Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { litersText = it },
                    label = { Text("Volume (Liters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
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
                enabled = label.isNotBlank()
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
