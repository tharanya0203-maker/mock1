package com.foodprep.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.ui.graphics.vector.ImageVector
import com.foodprep.app.R

enum class FoodPrepDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
) {
    DASHBOARD("dashboard", R.string.nav_readiness, Icons.Rounded.Shield),
    PANTRY("pantry", R.string.nav_pantry, Icons.Rounded.Inventory2),
    CALCULATOR("calculator", R.string.nav_calculator, Icons.Rounded.Calculate),
    CHECKLIST("checklist", R.string.nav_checklist, Icons.Rounded.Checklist),
    GUIDES("guides", R.string.nav_guides, Icons.AutoMirrored.Rounded.MenuBook)
}
