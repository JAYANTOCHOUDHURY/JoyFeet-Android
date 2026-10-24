package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun InteractiveHeightRuler(
    currentHeightCm: Float,
    onHeightChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMetric by remember { mutableStateOf(true) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val totalInches = (currentHeightCm / 2.54f).roundToInt()
    val feet = totalInches / 12
    val inches = totalInches % 12

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Unit Switcher Tabs with functional click handlers
            Row(
                modifier = Modifier
                    .background(SlateSurfaceElevated, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isMetric) MintPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { isMetric = true }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("height_metric_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Centimeters (cm)",
                        color = if (isMetric) SlateSurface else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            if (!isMetric) MintPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { isMetric = false }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("height_imperial_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Feet & Inches (ft/in)",
                        color = if (!isMetric) SlateSurface else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Value Display
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isMetric) {
                    Text(
                        text = "${currentHeightCm.roundToInt()}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MintPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "cm",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                } else {
                    Text(
                        text = "$feet' $inches\"",
                        style = MaterialTheme.typography.displayMedium,
                        color = MintPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${currentHeightCm.roundToInt()} cm)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Ruler Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(SlateSurfaceElevated, RoundedCornerShape(14.dp))
                    .pointerInput(currentHeightCm, isMetric) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            dragAccumulator += dragAmount.x
                            if (isMetric) {
                                val deltaCm = -dragAccumulator / 14f
                                if (kotlin.math.abs(deltaCm) >= 1f) {
                                    val newH = (currentHeightCm + deltaCm).coerceIn(100f, 230f)
                                    onHeightChanged(newH)
                                    dragAccumulator = 0f
                                }
                            } else {
                                val deltaInches = -dragAccumulator / 20f
                                if (kotlin.math.abs(deltaInches) >= 1f) {
                                    val newInches = (totalInches + deltaInches).coerceIn(39f, 90f)
                                    onHeightChanged(newInches * 2.54f)
                                    dragAccumulator = 0f
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                    val width = size.width
                    val height = size.height
                    val centerX = width / 2f

                    if (isMetric) {
                        val tickSpacing = 16.dp.toPx()
                        val visibleRange = 25
                        for (i in -visibleRange..visibleRange) {
                            val tickVal = currentHeightCm.roundToInt() + i
                            if (tickVal in 100..230) {
                                val xPos = centerX + (i * tickSpacing)
                                if (xPos in 0f..width) {
                                    val isMajor = tickVal % 10 == 0
                                    val isMedium = tickVal % 5 == 0
                                    val tickHeight = when {
                                        isMajor -> height * 0.55f
                                        isMedium -> height * 0.38f
                                        else -> height * 0.22f
                                    }
                                    val color = when {
                                        isMajor -> MintPrimary
                                        isMedium -> TextSecondary
                                        else -> SlateBorder
                                    }
                                    drawLine(
                                        color = color,
                                        start = Offset(xPos, height - tickHeight),
                                        end = Offset(xPos, height),
                                        strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    } else {
                        // Imperial: tick marks for each inch
                        val tickSpacing = 22.dp.toPx()
                        val visibleRange = 18
                        for (i in -visibleRange..visibleRange) {
                            val tickInches = totalInches + i
                            if (tickInches in 39..90) {
                                val xPos = centerX + (i * tickSpacing)
                                if (xPos in 0f..width) {
                                    val isFoot = tickInches % 12 == 0
                                    val isHalfFoot = tickInches % 6 == 0
                                    val tickHeight = when {
                                        isFoot -> height * 0.6f
                                        isHalfFoot -> height * 0.42f
                                        else -> height * 0.25f
                                    }
                                    val color = when {
                                        isFoot -> MintPrimary
                                        isHalfFoot -> TextSecondary
                                        else -> SlateBorder
                                    }
                                    drawLine(
                                        color = color,
                                        start = Offset(xPos, height - tickHeight),
                                        end = Offset(xPos, height),
                                        strokeWidth = if (isFoot) 3.5.dp.toPx() else 1.8.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }

                    // Center cursor line with mint glow
                    drawLine(
                        color = MintPrimary,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, height),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Accessible Fine Adjustment Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = {
                        if (isMetric) {
                            val newH = (currentHeightCm - 1f).coerceIn(100f, 230f)
                            onHeightChanged(newH)
                        } else {
                            val newH = ((totalInches - 1) * 2.54f).coerceIn(100f, 230f)
                            onHeightChanged(newH)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateSurfaceElevated),
                    modifier = Modifier.size(48.dp).testTag("height_minus_btn")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease height", tint = TextPrimary)
                }

                Text(
                    text = if (isMetric) "Tap ± for 1 cm" else "Tap ± for 1 inch",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )

                FilledIconButton(
                    onClick = {
                        if (isMetric) {
                            val newH = (currentHeightCm + 1f).coerceIn(100f, 230f)
                            onHeightChanged(newH)
                        } else {
                            val newH = ((totalInches + 1) * 2.54f).coerceIn(100f, 230f)
                            onHeightChanged(newH)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateSurfaceElevated),
                    modifier = Modifier.size(48.dp).testTag("height_plus_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase height", tint = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun InteractiveWeightDial(
    currentWeightKg: Float,
    onWeightChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMetric by remember { mutableStateOf(true) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val weightLbs = (currentWeightKg * 2.20462f).roundToInt()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Unit Switcher Tabs with functional click handlers
            Row(
                modifier = Modifier
                    .background(SlateSurfaceElevated, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isMetric) MintPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { isMetric = true }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("weight_kg_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Kilograms (kg)",
                        color = if (isMetric) SlateSurface else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            if (!isMetric) MintPrimary else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { isMetric = false }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .testTag("weight_lbs_tab"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Pounds (lbs)",
                        color = if (!isMetric) SlateSurface else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Value Display
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isMetric) {
                    Text(
                        text = "%.1f".format(currentWeightKg),
                        style = MaterialTheme.typography.displayMedium,
                        color = MintPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "kg",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                } else {
                    Text(
                        text = "$weightLbs",
                        style = MaterialTheme.typography.displayMedium,
                        color = MintPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "lbs",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(%.1f kg)".format(currentWeightKg),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Dial / Wheel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(SlateSurfaceElevated, RoundedCornerShape(14.dp))
                    .pointerInput(currentWeightKg, isMetric) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            dragAccumulator += dragAmount.x
                            if (isMetric) {
                                val deltaKg = -dragAccumulator / 22f
                                if (kotlin.math.abs(deltaKg) >= 0.5f) {
                                    val newW = (currentWeightKg + deltaKg).coerceIn(35f, 200f)
                                    onWeightChanged(newW)
                                    dragAccumulator = 0f
                                }
                            } else {
                                val deltaLbs = -dragAccumulator / 18f
                                if (kotlin.math.abs(deltaLbs) >= 1f) {
                                    val newLbs = (weightLbs + deltaLbs).coerceIn(77f, 440f)
                                    onWeightChanged(newLbs / 2.20462f)
                                    dragAccumulator = 0f
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                    val width = size.width
                    val height = size.height
                    val centerX = width / 2f

                    if (isMetric) {
                        val tickSpacing = 18.dp.toPx()
                        val visibleRange = 20
                        for (i in -visibleRange..visibleRange) {
                            val tickVal = (currentWeightKg.roundToInt() + i)
                            if (tickVal in 35..200) {
                                val xPos = centerX + (i * tickSpacing)
                                if (xPos in 0f..width) {
                                    val isMajor = tickVal % 5 == 0
                                    val tickHeight = if (isMajor) height * 0.5f else height * 0.25f
                                    val color = if (isMajor) MintPrimary else SlateBorder
                                    drawLine(
                                        color = color,
                                        start = Offset(xPos, height - tickHeight),
                                        end = Offset(xPos, height),
                                        strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    } else {
                        // Imperial: tick marks for lbs
                        val tickSpacing = 16.dp.toPx()
                        val visibleRange = 25
                        for (i in -visibleRange..visibleRange) {
                            val tickVal = weightLbs + i
                            if (tickVal in 77..440) {
                                val xPos = centerX + (i * tickSpacing)
                                if (xPos in 0f..width) {
                                    val isMajor = tickVal % 10 == 0
                                    val isMedium = tickVal % 5 == 0
                                    val tickHeight = when {
                                        isMajor -> height * 0.52f
                                        isMedium -> height * 0.36f
                                        else -> height * 0.22f
                                    }
                                    val color = when {
                                        isMajor -> MintPrimary
                                        isMedium -> TextSecondary
                                        else -> SlateBorder
                                    }
                                    drawLine(
                                        color = color,
                                        start = Offset(xPos, height - tickHeight),
                                        end = Offset(xPos, height),
                                        strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }

                    // Center cursor line
                    drawLine(
                        color = MintPrimary,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, height),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Accessible Fine Adjustment Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = {
                        if (isMetric) {
                            val newW = (currentWeightKg - 0.5f).coerceIn(35f, 200f)
                            onWeightChanged(newW)
                        } else {
                            val newLbs = (weightLbs - 1).coerceIn(77, 440)
                            onWeightChanged(newLbs / 2.20462f)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateSurfaceElevated),
                    modifier = Modifier.size(48.dp).testTag("weight_minus_btn")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease weight", tint = TextPrimary)
                }

                Text(
                    text = if (isMetric) "Tap ± for 0.5 kg" else "Tap ± for 1 lb",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )

                FilledIconButton(
                    onClick = {
                        if (isMetric) {
                            val newW = (currentWeightKg + 0.5f).coerceIn(35f, 200f)
                            onWeightChanged(newW)
                        } else {
                            val newLbs = (weightLbs + 1).coerceIn(77, 440)
                            onWeightChanged(newLbs / 2.20462f)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateSurfaceElevated),
                    modifier = Modifier.size(48.dp).testTag("weight_plus_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase weight", tint = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun StepProgressRing(
    currentSteps: Int,
    goalSteps: Int,
    modifier: Modifier = Modifier
) {
    val safeGoal = if (goalSteps > 0) goalSteps else 10000
    val progress = (currentSteps.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val percentage = (progress * 100).roundToInt()

    Box(
        modifier = modifier.size(190.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(190.dp)) {
            val strokeWidth = 14.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

            // Background track
            drawArc(
                color = SlateSurfaceElevated,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Mint active sweep
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(MintPrimary, Color(0xFF34D399), MintPrimary)
                ),
                startAngle = 140f,
                sweepAngle = 260f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "%,d".format(currentSteps),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "of %,d steps".format(safeGoal),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .background(MintPrimary.copy(alpha = 0.2f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$percentage% Done",
                    color = MintPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
