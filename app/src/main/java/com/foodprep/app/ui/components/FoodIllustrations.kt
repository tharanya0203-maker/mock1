package com.foodprep.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.foodprep.app.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.foodprep.app.domain.model.ChecklistCategory
import com.foodprep.app.domain.model.FoodCategory
import com.foodprep.app.domain.model.GuideCategory
import com.foodprep.app.ui.theme.Amber100
import com.foodprep.app.ui.theme.Amber500
import com.foodprep.app.ui.theme.Amber600
import com.foodprep.app.ui.theme.Amber700
import com.foodprep.app.ui.theme.Cream100
import com.foodprep.app.ui.theme.Cream200
import com.foodprep.app.ui.theme.Cream50
import com.foodprep.app.ui.theme.Forest700
import com.foodprep.app.ui.theme.Forest800
import com.foodprep.app.ui.theme.Forest900
import com.foodprep.app.ui.theme.Fresh100
import com.foodprep.app.ui.theme.Fresh200
import com.foodprep.app.ui.theme.Fresh400
import com.foodprep.app.ui.theme.Fresh500
import com.foodprep.app.ui.theme.Fresh600
import com.foodprep.app.ui.theme.Terracotta100
import com.foodprep.app.ui.theme.Terracotta700
import com.foodprep.app.ui.theme.Water100
import com.foodprep.app.ui.theme.Water500
import com.foodprep.app.ui.theme.Water700
import com.foodprep.app.ui.theme.White

/**
 * Signature FoodPrep brand logo: dark green & half-white split emblem
 * incorporating a meal-prep bowl, fresh herb leaf, chef blade silhouette, and prep board.
 */
@Composable
fun FoodPrepLogo(
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, Color(0xFF143B2A).copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.foodprep_logo),
            contentDescription = "FoodPrep logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Decorative, layered emergency pantry shelf illustration drawn purely with Compose Canvas.
 * Renders razor-sharp at every Android screen density with zero bitmap bloat.
 */
@Composable
fun HeroPantryIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing cream backdrop orb
        drawCircle(
            color = White.copy(alpha = 0.12f),
            radius = h * 0.44f,
            center = Offset(w * 0.54f, h * 0.48f)
        )

        // Shelf plank (warm cream)
        drawRoundRect(
            color = Cream200.copy(alpha = 0.9f),
            topLeft = Offset(w * 0.04f, h * 0.78f),
            size = Size(w * 0.92f, h * 0.08f),
            cornerRadius = CornerRadius(h * 0.04f, h * 0.04f)
        )

        // Left tall rice/grain mason jar
        drawRoundRect(
            color = Cream50,
            topLeft = Offset(w * 0.12f, h * 0.30f),
            size = Size(w * 0.28f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Grain fill inside jar
        drawRoundRect(
            color = Amber500.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.15f, h * 0.44f),
            size = Size(w * 0.22f, h * 0.31f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        // Cream label band on grain jar
        drawRoundRect(
            color = White,
            topLeft = Offset(w * 0.135f, h * 0.52f),
            size = Size(w * 0.25f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Fresh green stripe on jar label
        drawRoundRect(
            color = Fresh500,
            topLeft = Offset(w * 0.16f, h * 0.56f),
            size = Size(w * 0.20f, h * 0.04f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // Jar lid (forest green)
        drawRoundRect(
            color = Fresh400,
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.20f, h * 0.09f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Center-right ribbed soup can
        drawRoundRect(
            color = Fresh100,
            topLeft = Offset(w * 0.46f, h * 0.42f),
            size = Size(w * 0.26f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        // Can rim top & bottom
        drawRoundRect(
            color = White,
            topLeft = Offset(w * 0.45f, h * 0.40f),
            size = Size(w * 0.28f, h * 0.05f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )
        // Leaf emblem on can
        val leafPath = Path().apply {
            moveTo(w * 0.59f, h * 0.67f)
            cubicTo(w * 0.50f, h * 0.61f, w * 0.52f, h * 0.50f, w * 0.62f, h * 0.49f)
            cubicTo(w * 0.66f, h * 0.56f, w * 0.64f, h * 0.65f, w * 0.59f, h * 0.67f)
            close()
        }
        drawPath(path = leafPath, color = Fresh600)
        drawLine(
            color = Cream50,
            start = Offset(w * 0.59f, h * 0.66f),
            end = Offset(w * 0.60f, h * 0.53f),
            strokeWidth = w * 0.015f,
            cap = StrokeCap.Round
        )

        // Right water bottle silhouette
        drawRoundRect(
            color = Water100,
            topLeft = Offset(w * 0.76f, h * 0.34f),
            size = Size(w * 0.16f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = Water500,
            topLeft = Offset(w * 0.78f, h * 0.48f),
            size = Size(w * 0.12f, h * 0.27f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Water700,
            topLeft = Offset(w * 0.79f, h * 0.27f),
            size = Size(w * 0.10f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Floating decorative fresh leaf top-right
        val sproutPath = Path().apply {
            moveTo(w * 0.55f, h * 0.26f)
            cubicTo(w * 0.46f, h * 0.20f, w * 0.48f, h * 0.09f, w * 0.59f, h * 0.08f)
            cubicTo(w * 0.63f, h * 0.17f, w * 0.61f, h * 0.24f, w * 0.55f, h * 0.26f)
            close()
        }
        drawPath(path = sproutPath, color = Fresh400.copy(alpha = 0.85f))
    }
}

/**
 * Rounded card illustration uniquely tailored for each food category.
 */
@Composable
fun FoodCategoryIllustration(
    category: FoodCategory,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val bgColor = when (category) {
        FoodCategory.GRAINS -> Amber100
        FoodCategory.PROTEIN -> Terracotta100
        FoodCategory.CANNED_GOODS -> Fresh100
        FoodCategory.FRUITS_VEG -> Color(0xFFE9F6E5)
        FoodCategory.FATS_OILS -> Color(0xFFFCF3D7)
        FoodCategory.DAIRY_SHELF -> Water100
        FoodCategory.READY_TO_EAT -> Cream100
        FoodCategory.STAPLES -> Color(0xFFE8F1EC)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, White.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.76f)) {
            val w = this.size.width
            val h = this.size.height

            when (category) {
                FoodCategory.GRAINS -> {
                    // Cream bowl filled with golden grains + green leaf
                    drawArc(
                        color = Forest800,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.08f, h * 0.30f),
                        size = Size(w * 0.84f, h * 0.62f)
                    )
                    drawOval(
                        color = Amber500,
                        topLeft = Offset(w * 0.14f, h * 0.42f),
                        size = Size(w * 0.72f, h * 0.24f)
                    )
                    // Wheat stalk accent
                    drawLine(
                        color = Amber700,
                        start = Offset(w * 0.34f, h * 0.46f),
                        end = Offset(w * 0.62f, h * 0.14f),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = Amber600, radius = w * 0.08f, center = Offset(w * 0.46f, h * 0.26f))
                    drawCircle(color = Amber600, radius = w * 0.08f, center = Offset(w * 0.62f, h * 0.24f))
                    drawCircle(color = Fresh500, radius = w * 0.07f, center = Offset(w * 0.56f, h * 0.14f))
                }

                FoodCategory.PROTEIN -> {
                    // Hearty bean/protein tin + legume accents
                    drawRoundRect(
                        color = Terracotta700,
                        topLeft = Offset(w * 0.18f, h * 0.20f),
                        size = Size(w * 0.64f, h * 0.68f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    drawRoundRect(
                        color = Cream50,
                        topLeft = Offset(w * 0.18f, h * 0.38f),
                        size = Size(w * 0.64f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                    drawOval(
                        color = Terracotta700,
                        topLeft = Offset(w * 0.31f, h * 0.45f),
                        size = Size(w * 0.18f, h * 0.15f)
                    )
                    drawOval(
                        color = Amber600,
                        topLeft = Offset(w * 0.52f, h * 0.46f),
                        size = Size(w * 0.18f, h * 0.14f)
                    )
                    drawRoundRect(
                        color = Cream200,
                        topLeft = Offset(w * 0.15f, h * 0.15f),
                        size = Size(w * 0.70f, h * 0.10f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                }

                FoodCategory.CANNED_GOODS -> {
                    // Forest green pantry can with fresh green band
                    drawRoundRect(
                        color = Forest800,
                        topLeft = Offset(w * 0.18f, h * 0.18f),
                        size = Size(w * 0.64f, h * 0.70f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = Cream50,
                        topLeft = Offset(w * 0.18f, h * 0.36f),
                        size = Size(w * 0.64f, h * 0.32f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                    drawRoundRect(
                        color = Fresh500,
                        topLeft = Offset(w * 0.28f, h * 0.47f),
                        size = Size(w * 0.44f, h * 0.10f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRoundRect(
                        color = Fresh200,
                        topLeft = Offset(w * 0.14f, h * 0.13f),
                        size = Size(w * 0.72f, h * 0.10f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                }

                FoodCategory.FRUITS_VEG -> {
                    // Crisp orchard apple with stem & fresh leaf
                    drawCircle(
                        color = Fresh600,
                        radius = w * 0.33f,
                        center = Offset(w * 0.44f, h * 0.58f)
                    )
                    drawCircle(
                        color = Fresh400,
                        radius = w * 0.24f,
                        center = Offset(w * 0.60f, h * 0.56f)
                    )
                    drawLine(
                        color = Forest900,
                        start = Offset(w * 0.50f, h * 0.32f),
                        end = Offset(w * 0.52f, h * 0.12f),
                        strokeWidth = w * 0.07f,
                        cap = StrokeCap.Round
                    )
                    val leaf = Path().apply {
                        moveTo(w * 0.53f, h * 0.22f)
                        cubicTo(w * 0.68f, h * 0.06f, w * 0.85f, h * 0.14f, w * 0.76f, h * 0.28f)
                        cubicTo(w * 0.65f, h * 0.30f, w * 0.58f, h * 0.28f, w * 0.53f, h * 0.22f)
                        close()
                    }
                    drawPath(leaf, color = Forest700)
                }

                FoodCategory.FATS_OILS -> {
                    // Golden olive oil bottle
                    drawRoundRect(
                        color = Amber500,
                        topLeft = Offset(w * 0.26f, h * 0.34f),
                        size = Size(w * 0.48f, h * 0.54f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = Amber700,
                        topLeft = Offset(w * 0.38f, h * 0.12f),
                        size = Size(w * 0.24f, h * 0.26f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawCircle(color = White.copy(alpha = 0.6f), radius = w * 0.09f, center = Offset(w * 0.42f, h * 0.54f))
                    drawRoundRect(
                        color = Forest800,
                        topLeft = Offset(w * 0.36f, h * 0.08f),
                        size = Size(w * 0.28f, h * 0.10f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                }

                FoodCategory.DAIRY_SHELF -> {
                    // Shelf-stable milk carton
                    drawRoundRect(
                        color = White,
                        topLeft = Offset(w * 0.22f, h * 0.28f),
                        size = Size(w * 0.56f, h * 0.60f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    val gable = Path().apply {
                        moveTo(w * 0.22f, h * 0.30f)
                        lineTo(w * 0.50f, h * 0.10f)
                        lineTo(w * 0.78f, h * 0.30f)
                        close()
                    }
                    drawPath(gable, color = Water500)
                    drawRoundRect(
                        color = Water700,
                        topLeft = Offset(w * 0.22f, h * 0.52f),
                        size = Size(w * 0.56f, h * 0.18f)
                    )
                }

                FoodCategory.READY_TO_EAT -> {
                    // Nut butter jar with forest lid
                    drawRoundRect(
                        color = Amber600,
                        topLeft = Offset(w * 0.20f, h * 0.28f),
                        size = Size(w * 0.60f, h * 0.60f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = Cream50,
                        topLeft = Offset(w * 0.20f, h * 0.46f),
                        size = Size(w * 0.60f, h * 0.24f)
                    )
                    drawRoundRect(
                        color = Fresh600,
                        topLeft = Offset(w * 0.30f, h * 0.54f),
                        size = Size(w * 0.40f, h * 0.08f),
                        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                    )
                    drawRoundRect(
                        color = Forest800,
                        topLeft = Offset(w * 0.24f, h * 0.13f),
                        size = Size(w * 0.52f, h * 0.16f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                }

                FoodCategory.STAPLES -> {
                    // Apothecary seasoning jar
                    drawRoundRect(
                        color = White,
                        topLeft = Offset(w * 0.22f, h * 0.28f),
                        size = Size(w * 0.56f, h * 0.60f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    drawRoundRect(
                        color = Forest700,
                        topLeft = Offset(w * 0.28f, h * 0.46f),
                        size = Size(w * 0.44f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                    drawCircle(color = Amber500, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.62f))
                    drawRoundRect(
                        color = Amber600,
                        topLeft = Offset(w * 0.28f, h * 0.13f),
                        size = Size(w * 0.44f, h * 0.15f),
                        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                    )
                }
            }
        }
    }
}

/**
 * Rounded crystal water reserve illustration for Water cards.
 */
@Composable
fun WaterReserveIllustration(
    needsRotation: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val bg = if (needsRotation) Amber100 else Water100
    val dropColor = if (needsRotation) Amber600 else Water500
    val outlineColor = if (needsRotation) Amber700 else Water700

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, White.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.70f)) {
            val w = this.size.width
            val h = this.size.height

            val dropPath = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                cubicTo(w * 0.20f, h * 0.46f, w * 0.16f, h * 0.88f, w * 0.50f, h * 0.90f)
                cubicTo(w * 0.84f, h * 0.88f, w * 0.80f, h * 0.46f, w * 0.50f, h * 0.08f)
                close()
            }
            drawPath(dropPath, color = dropColor)
            drawPath(dropPath, color = outlineColor, style = Stroke(width = w * 0.05f))

            // Specular highlight arc
            drawArc(
                color = White.copy(alpha = 0.85f),
                startAngle = 120f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.44f),
                size = Size(w * 0.28f, h * 0.32f),
                style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun ChecklistCategoryBadge(
    category: ChecklistCategory,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val (bg, fg, icon) = when (category) {
        ChecklistCategory.POWER_OUTAGE -> Triple(Amber100, Amber700, Icons.Rounded.Bolt)
        ChecklistCategory.WATER_SAFETY -> Triple(Water100, Water700, Icons.Rounded.WaterDrop)
        ChecklistCategory.STORAGE_ROTATION -> Triple(Fresh100, Forest800, Icons.Rounded.Inventory2)
        ChecklistCategory.GO_BAG -> Triple(Cream100, Forest700, Icons.Rounded.WorkOutline)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(size * 0.54f))
    }
}

@Composable
fun GuideCategoryIcon(
    category: GuideCategory,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val (bg, fg, icon) = when (category) {
        GuideCategory.FOOD_SAFETY -> Triple(Terracotta100, Terracotta700, Icons.Rounded.MedicalServices)
        GuideCategory.WATER_TREATMENT -> Triple(Water100, Water700, Icons.Rounded.WaterDrop)
        GuideCategory.SHELF_LIFE -> Triple(Amber100, Amber700, Icons.Rounded.Schedule)
        GuideCategory.COOKING_OFFGRID -> Triple(Cream100, Amber700, Icons.Rounded.LocalFireDepartment)
        GuideCategory.STORAGE -> Triple(Fresh100, Forest800, Icons.Rounded.Shield)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(size * 0.52f))
    }
}
