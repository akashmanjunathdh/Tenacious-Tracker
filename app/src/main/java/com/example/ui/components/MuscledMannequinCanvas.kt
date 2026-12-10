package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonRed
import kotlin.math.hypot

/**
 * Renders a sculpted, anatomically muscled dark-metallic mannequin demonstrating an exercise
 * at 60/120fps with dynamic glowing muscle highlights and context-accurate gym/floor props.
 */
@Composable
fun MuscledMannequinCanvas(
    demoProfile: ExerciseDemoProfile,
    cyclePhase: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val pose = evaluateMannequinPose(demoProfile.animType, cyclePhase)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF141B29),
                        Color(0xFF0A0D14),
                        Color(0xFF05070B)
                    )
                )
            )
            .border(1.4.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun pt(n: Offset) = Offset(n.x * w, n.y * h)

            val floorY = pose.floorY * h

            // 1. Subtle studio perspective grid & floor shadow
            drawStudioBackdrop(w, h, floorY, accent)

            // 2. Background equipment prop (bench, pull-up bar, cable stack, dip bars)
            drawBackgroundEquipment(demoProfile.prop, pose, w, h, floorY)

            // Determine which muscle zones glow hot red/orange during contraction
            val z = demoProfile.muscleZone
            val heat = (0.35f + 0.65f * pose.contractionIntensity).coerceIn(0.25f, 1f)
            val glowChest = z == MuscleZone.CHEST || z == MuscleZone.FULL_BODY
            val glowShoulders = z == MuscleZone.SHOULDERS || z == MuscleZone.CHEST || z == MuscleZone.FULL_BODY
            val glowBack = z == MuscleZone.BACK || z == MuscleZone.FULL_BODY
            val glowBiceps = z == MuscleZone.BICEPS || z == MuscleZone.BACK
            val glowTriceps = z == MuscleZone.TRICEPS || z == MuscleZone.CHEST
            val glowAbs = z == MuscleZone.ABS || z == MuscleZone.CHEST || z == MuscleZone.FULL_BODY
            val glowLegs = z == MuscleZone.LEGS || z == MuscleZone.FULL_BODY

            val head = pt(pose.head)
            val neck = pt(pose.neck)
            val chest = pt(pose.chest)
            val pelvis = pt(pose.pelvis)
            val lSh = pt(pose.lShoulder)
            val rSh = pt(pose.rShoulder)
            val lEl = pt(pose.lElbow)
            val rEl = pt(pose.rElbow)
            val lWr = pt(pose.lWrist)
            val rWr = pt(pose.rWrist)
            val lHip = pt(pose.lHip)
            val rHip = pt(pose.rHip)
            val lKn = pt(pose.lKnee)
            val rKn = pt(pose.rKnee)
            val lAn = pt(pose.lAnkle)
            val rAn = pt(pose.rAnkle)

            val unit = minOf(w, h) * 0.042f

            // Ground contact shadow beneath mannequin
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent),
                    center = Offset((lAn.x + rAn.x + pelvis.x) / 3f, floorY + unit * 0.25f),
                    radius = w * 0.34f
                ),
                topLeft = Offset((lAn.x + rAn.x + pelvis.x) / 3f - w * 0.32f, floorY - unit * 0.35f),
                size = androidx.compose.ui.geometry.Size(w * 0.64f, unit * 1.25f)
            )

            // 3. Back limb layer (dimmer for 3D depth on side views)
            if (pose.isSideView) {
                drawMuscleLimb(rHip, rKn, unit * 0.92f, unit * 0.64f, glowLegs, heat * 0.65f, isBackLayer = true)
                drawMuscleLimb(rKn, rAn, unit * 0.62f, unit * 0.36f, glowLegs, heat * 0.55f, isBackLayer = true)
                drawAthleticFoot(rAn, unit, isBackLayer = true)
                drawMuscleLimb(rSh, rEl, unit * 0.62f, unit * 0.44f, glowBiceps || glowTriceps, heat * 0.65f, isBackLayer = true)
                drawMuscleLimb(rEl, rWr, unit * 0.44f, unit * 0.30f, glowBiceps, heat * 0.5f, isBackLayer = true)
            }

            // 4. Sculpted Muscular Torso (Broad V-Taper Chest + Pecs + Core Abs)
            drawSculptedTorso(
                neck = neck,
                chest = chest,
                pelvis = pelvis,
                lShoulder = lSh,
                rShoulder = rSh,
                unit = unit,
                isSideView = pose.isSideView,
                glowChest = glowChest,
                glowBack = glowBack,
                glowAbs = glowAbs,
                heat = heat
            )

            // 5. Legs (Front / Both legs with chiseled quad & calf bulge)
            drawMuscleLimb(lHip, lKn, unit * 1.02f, unit * 0.68f, glowLegs, heat, isBackLayer = false)
            drawMuscleLimb(lKn, lAn, unit * 0.66f, unit * 0.38f, glowLegs, heat * 0.85f, isBackLayer = false)
            drawAthleticFoot(lAn, unit, isBackLayer = false)
            drawJointCap(lKn, unit * 0.36f, glowLegs, heat)

            if (!pose.isSideView) {
                drawMuscleLimb(rHip, rKn, unit * 1.02f, unit * 0.68f, glowLegs, heat, isBackLayer = false)
                drawMuscleLimb(rKn, rAn, unit * 0.66f, unit * 0.38f, glowLegs, heat * 0.85f, isBackLayer = false)
                drawAthleticFoot(rAn, unit, isBackLayer = false)
                drawJointCap(rKn, unit * 0.36f, glowLegs, heat)
            }

            // 6. Sculpted Neck & Angular Mannequin Head
            drawMuscleLimb(neck, head, unit * 0.46f, unit * 0.40f, glowBack, heat * 0.4f, isBackLayer = false)
            drawMannequinHead(head, neck, unit)

            // 7. Front Arms (Capped Deltoid + Bicep/Tricep Bulge + Vascular Forearm + Fist)
            drawDeltoidCap(lSh, unit * 0.72f, glowShoulders, heat)
            drawMuscleLimb(lSh, lEl, unit * 0.68f, unit * 0.48f, glowBiceps || glowTriceps, heat, isBackLayer = false)
            drawMuscleLimb(lEl, lWr, unit * 0.48f, unit * 0.32f, glowBiceps, heat * 0.75f, isBackLayer = false)
            drawJointCap(lEl, unit * 0.28f, glowTriceps, heat)
            drawClenchedFist(lWr, unit * 0.38f)

            if (!pose.isSideView) {
                drawDeltoidCap(rSh, unit * 0.72f, glowShoulders, heat)
                drawMuscleLimb(rSh, rEl, unit * 0.68f, unit * 0.48f, glowBiceps || glowTriceps, heat, isBackLayer = false)
                drawMuscleLimb(rEl, rWr, unit * 0.48f, unit * 0.32f, glowBiceps, heat * 0.75f, isBackLayer = false)
                drawJointCap(rEl, unit * 0.28f, glowTriceps, heat)
                drawClenchedFist(rWr, unit * 0.38f)
            }

            // 8. Foreground Handheld Equipment (Barbell Plates / Dumbbells / Kettlebell / Cable Handle)
            drawForegroundEquipment(demoProfile.prop, pose, lWr, rWr, unit, w, h, accent)
        }

        // Top-Left Active Muscle Target Pill
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.70f))
                .border(1.dp, NeonRed.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = "TARGET: ${demoProfile.muscleZone.displayLabel}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.8.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                ),
                color = Color.White
            )
        }

        // Bottom-Center Live Motion Phase Pill
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.74f))
                .border(1.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = pose.phaseLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.7.sp
                ),
                color = CyberCyan
            )
        }
    }
}

private fun DrawScope.drawStudioBackdrop(w: Float, h: Float, floorY: Float, accent: Color) {
    // Soft overhead spotlight glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.42f),
            radius = w * 0.56f
        ),
        radius = w * 0.56f,
        center = Offset(w * 0.5f, h * 0.42f),
        blendMode = BlendMode.Plus
    )

    // Subtle gym studio grid lines
    val gridColor = Color.White.copy(alpha = 0.045f)
    val step = w / 8f
    var x = step
    while (x < w) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, floorY), strokeWidth = 1f)
        x += step
    }
    var y = h * 0.18f
    while (y < floorY) {
        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        y += step
    }

    // Crisp floor surface plane
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF141C2B), Color(0xFF070A10)),
            startY = floorY,
            endY = h
        ),
        topLeft = Offset(0f, floorY),
        size = androidx.compose.ui.geometry.Size(w, h - floorY)
    )
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, ElectricBlue.copy(alpha = 0.65f), NeonRed.copy(alpha = 0.65f), Color.Transparent)
        ),
        start = Offset(w * 0.06f, floorY),
        end = Offset(w * 0.94f, floorY),
        strokeWidth = 2.2f
    )
}

private fun DrawScope.drawBackgroundEquipment(
    prop: EquipmentProp,
    pose: MannequinPose,
    w: Float,
    h: Float,
    floorY: Float
) {
    val steelColor = Color(0xFF3E4B61)
    val padColor = Color(0xFF1F2838)
    when (prop) {
        EquipmentProp.BENCH_BARBELL -> {
            val benchY = 0.675f * h
            // Bench legs
            drawLine(steelColor, Offset(w * 0.27f, benchY), Offset(w * 0.25f, floorY), strokeWidth = 7f, cap = StrokeCap.Round)
            drawLine(steelColor, Offset(w * 0.60f, benchY), Offset(w * 0.62f, floorY), strokeWidth = 7f, cap = StrokeCap.Round)
            // Bench pad
            drawLine(padColor, Offset(w * 0.20f, benchY), Offset(w * 0.66f, benchY), strokeWidth = 13f, cap = StrokeCap.Round)
            drawLine(ElectricBlue.copy(alpha = 0.45f), Offset(w * 0.20f, benchY - 5f), Offset(w * 0.66f, benchY - 5f), strokeWidth = 1.5f)
        }
        EquipmentProp.OVERHEAD_BAR -> {
            val barY = 0.145f * h
            drawLine(steelColor, Offset(w * 0.16f, barY), Offset(w * 0.84f, barY), strokeWidth = 7f, cap = StrokeCap.Round)
            drawLine(steelColor.copy(alpha = 0.55f), Offset(w * 0.18f, barY), Offset(w * 0.18f, floorY), strokeWidth = 6f)
            drawLine(steelColor.copy(alpha = 0.55f), Offset(w * 0.82f, barY), Offset(w * 0.82f, floorY), strokeWidth = 6f)
        }
        EquipmentProp.DIP_BARS -> {
            drawLine(steelColor, Offset(w * 0.36f, h * 0.46f), Offset(w * 0.64f, h * 0.46f), strokeWidth = 7f, cap = StrokeCap.Round)
            drawLine(steelColor.copy(alpha = 0.6f), Offset(w * 0.38f, h * 0.46f), Offset(w * 0.38f, floorY), strokeWidth = 6f)
            drawLine(steelColor.copy(alpha = 0.6f), Offset(w * 0.62f, h * 0.46f), Offset(w * 0.62f, floorY), strokeWidth = 6f)
        }
        EquipmentProp.CABLE_PULL -> {
            // Vertical cable tower silhouette on right edge
            drawLine(steelColor.copy(alpha = 0.65f), Offset(w * 0.86f, h * 0.12f), Offset(w * 0.86f, floorY), strokeWidth = 8f)
            drawCircle(CyberCyan.copy(alpha = 0.55f), radius = 6f, center = Offset(w * 0.86f, h * 0.28f))
            // Cable wire to wrist
            val wristPt = Offset(pose.lWrist.x * w, pose.lWrist.y * h)
            drawLine(CyberCyan.copy(alpha = 0.55f), Offset(w * 0.86f, h * 0.28f), wristPt, strokeWidth = 2.2f)
        }
        EquipmentProp.FLOOR_MAT -> {
            drawLine(
                ElectricBlue.copy(alpha = 0.35f),
                Offset(w * 0.12f, floorY + 2f),
                Offset(w * 0.88f, floorY + 2f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawForegroundEquipment(
    prop: EquipmentProp,
    pose: MannequinPose,
    lWr: Offset,
    rWr: Offset,
    unit: Float,
    w: Float,
    h: Float,
    accent: Color
) {
    val plateFill = Color(0xFF202838)
    val plateRim = accent.copy(alpha = 0.85f)
    when (prop) {
        EquipmentProp.BENCH_BARBELL, EquipmentProp.BARBELL_FREE -> {
            if (pose.isSideView) {
                // Side view 45lb Olympic plate centered in hand
                drawCircle(plateFill, radius = unit * 1.45f, center = lWr)
                drawCircle(plateRim, radius = unit * 1.45f, center = lWr, style = Stroke(width = 2.4f))
                drawCircle(Color(0xFF94A3B8), radius = unit * 0.32f, center = lWr)
            } else {
                drawLine(Color(0xFFCBD5E1), Offset(lWr.x - unit * 1.8f, lWr.y), Offset(rWr.x + unit * 1.8f, rWr.y), strokeWidth = 4.5f, cap = StrokeCap.Round)
                drawLine(plateRim, Offset(lWr.x - unit * 1.3f, lWr.y - unit * 1.1f), Offset(lWr.x - unit * 1.3f, lWr.y + unit * 1.1f), strokeWidth = 7f, cap = StrokeCap.Round)
                drawLine(plateRim, Offset(rWr.x + unit * 1.3f, rWr.y - unit * 1.1f), Offset(rWr.x + unit * 1.3f, rWr.y + unit * 1.1f), strokeWidth = 7f, cap = StrokeCap.Round)
            }
        }
        EquipmentProp.DUMBBELLS -> {
            drawDumbbell(lWr, unit, plateRim)
            if (!pose.isSideView) drawDumbbell(rWr, unit, plateRim)
        }
        EquipmentProp.KETTLEBELL -> {
            val bellCenter = Offset(lWr.x, lWr.y + unit * 0.95f)
            drawCircle(plateFill, radius = unit * 0.88f, center = bellCenter)
            drawCircle(plateRim, radius = unit * 0.88f, center = bellCenter, style = Stroke(width = 2.2f))
            drawLine(Color(0xFFCBD5E1), lWr, Offset(bellCenter.x, bellCenter.y - unit * 0.7f), strokeWidth = 4f)
        }
        else -> Unit
    }
}

private fun DrawScope.drawDumbbell(center: Offset, unit: Float, rim: Color) {
    drawLine(Color(0xFFCBD5E1), Offset(center.x - unit * 0.85f, center.y), Offset(center.x + unit * 0.85f, center.y), strokeWidth = 4f)
    drawCircle(Color(0xFF1F2937), radius = unit * 0.56f, center = Offset(center.x - unit * 0.72f, center.y))
    drawCircle(rim, radius = unit * 0.56f, center = Offset(center.x - unit * 0.72f, center.y), style = Stroke(width = 2f))
    drawCircle(Color(0xFF1F2937), radius = unit * 0.56f, center = Offset(center.x + unit * 0.72f, center.y))
    drawCircle(rim, radius = unit * 0.56f, center = Offset(center.x + unit * 0.72f, center.y), style = Stroke(width = 2f))
}

/**
 * Draws a sculpted tapered anatomical muscle limb (wider muscle belly, narrower joint ends)
 * with dark metallic obsidian fill, highlight rim, and optional pulsing target muscle glow.
 */
private fun DrawScope.drawMuscleLimb(
    start: Offset,
    end: Offset,
    startWidth: Float,
    endWidth: Float,
    highlightMuscle: Boolean,
    heat: Float,
    isBackLayer: Boolean
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    // Mid-belly muscular bulge offset at 38% along the limb
    val mid = Offset(start.x + dx * 0.38f, start.y + dy * 0.38f)
    val bellyHalf = (startWidth * 0.62f + endWidth * 0.38f) * 1.18f
    val sHalf = startWidth * 0.56f
    val eHalf = endWidth * 0.52f

    val path = Path().apply {
        moveTo(start.x + nx * sHalf, start.y + ny * sHalf)
        quadraticTo(
            mid.x + nx * bellyHalf, mid.y + ny * bellyHalf,
            end.x + nx * eHalf, end.y + ny * eHalf
        )
        lineTo(end.x - nx * eHalf, end.y - ny * eHalf)
        quadraticTo(
            mid.x - nx * (bellyHalf * 0.92f), mid.y - ny * (bellyHalf * 0.92f),
            start.x - nx * sHalf, start.y - ny * sHalf
        )
        close()
    }

    val baseFill = if (isBackLayer) Color(0xFF232C3C) else Color(0xFF334155)
    val litFill = if (isBackLayer) Color(0xFF364154) else Color(0xFF566882)

    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(litFill, baseFill, Color(0xFF1A2230)),
            start = Offset(mid.x + nx * bellyHalf, mid.y + ny * bellyHalf),
            end = Offset(mid.x - nx * bellyHalf, mid.y - ny * bellyHalf)
        )
    )

    if (highlightMuscle) {
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonRed.copy(alpha = 0.72f * heat),
                    Color(0xFFFF6B00).copy(alpha = 0.28f * heat),
                    Color.Transparent
                ),
                center = mid,
                radius = len * 0.65f
            ),
            blendMode = BlendMode.Plus
        )
    }

    drawPath(
        path = path,
        color = if (highlightMuscle) NeonRed.copy(alpha = 0.85f * heat) else ElectricBlue.copy(alpha = if (isBackLayer) 0.25f else 0.52f),
        style = Stroke(width = if (isBackLayer) 1.2f else 1.8f)
    )
}

private fun DrawScope.drawSculptedTorso(
    neck: Offset,
    chest: Offset,
    pelvis: Offset,
    lShoulder: Offset,
    rShoulder: Offset,
    unit: Float,
    isSideView: Boolean,
    glowChest: Boolean,
    glowBack: Boolean,
    glowAbs: Boolean,
    heat: Float
) {
    val dx = pelvis.x - neck.x
    val dy = pelvis.y - neck.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val torsoPath = if (!isSideView) {
        // Broad athletic V-taper front torso
        val waistLeft = Offset(pelvis.x - unit * 1.15f, pelvis.y - unit * 0.25f)
        val waistRight = Offset(pelvis.x + unit * 1.15f, pelvis.y - unit * 0.25f)
        Path().apply {
            moveTo(lShoulder.x - unit * 0.25f, lShoulder.y)
            lineTo(rShoulder.x + unit * 0.25f, rShoulder.y)
            quadraticTo(rShoulder.x + unit * 0.05f, chest.y + unit * 0.55f, waistRight.x, waistRight.y)
            lineTo(pelvis.x + unit * 0.95f, pelvis.y + unit * 0.55f)
            lineTo(pelvis.x - unit * 0.95f, pelvis.y + unit * 0.55f)
            lineTo(waistLeft.x, waistLeft.y)
            quadraticTo(lShoulder.x - unit * 0.05f, chest.y + unit * 0.55f, lShoulder.x - unit * 0.25f, lShoulder.y)
            close()
        }
    } else {
        // Thick muscular side-profile chest + lat sweep + defined abs
        val frontThick = unit * 1.18f
        val backThick = unit * 1.05f
        val waistFront = unit * 0.78f
        val waistBack = unit * 0.72f
        Path().apply {
            moveTo(neck.x + nx * unit * 0.55f, neck.y + ny * unit * 0.55f)
            quadraticTo(
                chest.x + nx * frontThick, chest.y + ny * frontThick,
                pelvis.x + nx * waistFront, pelvis.y + ny * waistFront
            )
            lineTo(pelvis.x - nx * waistBack, pelvis.y - ny * waistBack)
            quadraticTo(
                chest.x - nx * backThick, chest.y - ny * backThick,
                neck.x - nx * unit * 0.52f, neck.y - ny * unit * 0.52f
            )
            close()
        }
    }

    drawPath(
        path = torsoPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF5A6D8A), Color(0xFF334155), Color(0xFF1A2230)),
            start = neck,
            end = pelvis
        )
    )

    // Muscle-zone heat highlights on torso
    if (glowChest || glowBack) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonRed.copy(alpha = 0.78f * heat), Color.Transparent),
                center = chest,
                radius = unit * 2.15f
            ),
            radius = unit * 2.15f,
            center = chest,
            blendMode = BlendMode.Plus
        )
    }
    if (glowAbs) {
        val abCenter = Offset((chest.x + pelvis.x) * 0.5f, (chest.y + pelvis.y) * 0.54f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonRed.copy(alpha = 0.72f * heat), Color.Transparent),
                center = abCenter,
                radius = unit * 1.65f
            ),
            radius = unit * 1.65f,
            center = abCenter,
            blendMode = BlendMode.Plus
        )
    }

    // Anatomical pec & ab definition lines on front view
    if (!isSideView) {
        val pecY = chest.y + unit * 0.25f
        drawLine(Color.Black.copy(alpha = 0.42f), Offset(chest.x - unit * 1.3f, pecY), Offset(chest.x - unit * 0.1f, pecY + unit * 0.1f), strokeWidth = 2f)
        drawLine(Color.Black.copy(alpha = 0.42f), Offset(chest.x + unit * 0.1f, pecY + unit * 0.1f), Offset(chest.x + unit * 1.3f, pecY), strokeWidth = 2f)
        // Center sternum/ab line
        drawLine(Color.Black.copy(alpha = 0.35f), Offset(chest.x, pecY), Offset(pelvis.x, pelvis.y), strokeWidth = 1.6f)
    }

    val torsoOutline = if (glowChest || glowBack || glowAbs) {
        NeonRed.copy(alpha = 0.85f * heat)
    } else {
        ElectricBlue.copy(alpha = 0.60f)
    }
    drawPath(path = torsoPath, color = torsoOutline, style = Stroke(width = 2.0f))
}

private fun DrawScope.drawDeltoidCap(center: Offset, radius: Float, highlight: Boolean, heat: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF647896), Color(0xFF2C384B)),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius * 1.2f
        ),
        radius = radius,
        center = center
    )
    if (highlight) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonRed.copy(alpha = 0.85f * heat), Color.Transparent),
                center = center,
                radius = radius * 1.45f
            ),
            radius = radius * 1.45f,
            center = center,
            blendMode = BlendMode.Plus
        )
    }
    drawCircle(
        color = if (highlight) NeonRed.copy(alpha = 0.9f * heat) else CyberCyan.copy(alpha = 0.6f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.8f)
    )
}

private fun DrawScope.drawMannequinHead(head: Offset, neck: Offset, unit: Float) {
    val r = unit * 0.98f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF6B7E9D), Color(0xFF2A3446), Color(0xFF151C28)),
            center = Offset(head.x - r * 0.25f, head.y - r * 0.28f),
            radius = r * 1.45f
        ),
        radius = r,
        center = head
    )
    // Sleek athletic visor / brow line on mannequin head
    drawLine(
        color = CyberCyan.copy(alpha = 0.72f),
        start = Offset(head.x - r * 0.55f, head.y - r * 0.08f),
        end = Offset(head.x + r * 0.55f, head.y - r * 0.08f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
    drawCircle(
        color = ElectricBlue.copy(alpha = 0.65f),
        radius = r,
        center = head,
        style = Stroke(width = 1.8f)
    )
}

private fun DrawScope.drawJointCap(center: Offset, radius: Float, highlight: Boolean, heat: Float) {
    drawCircle(Color(0xFF1E293B), radius = radius, center = center)
    drawCircle(
        color = if (highlight) NeonRed.copy(alpha = 0.85f * heat) else CyberCyan.copy(alpha = 0.65f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.6f)
    )
}

private fun DrawScope.drawClenchedFist(center: Offset, radius: Float) {
    drawCircle(Color(0xFF475569), radius = radius, center = center)
    drawCircle(CyberCyan.copy(alpha = 0.7f), radius = radius, center = center, style = Stroke(width = 1.5f))
}

private fun DrawScope.drawAthleticFoot(ankle: Offset, unit: Float, isBackLayer: Boolean) {
    val footEnd = Offset(ankle.x + unit * 0.95f, ankle.y + unit * 0.14f)
    drawLine(
        color = if (isBackLayer) Color(0xFF232C3C) else Color(0xFF475569),
        start = ankle,
        end = footEnd,
        strokeWidth = unit * 0.52f,
        cap = StrokeCap.Round
    )
}
