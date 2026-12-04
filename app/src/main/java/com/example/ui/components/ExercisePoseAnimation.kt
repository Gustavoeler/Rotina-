package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.data.model.ExercisePoseType
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.ObsidianSurfaceHighest
import com.example.ui.theme.VoltLime

@Composable
fun AnimatedExercisePoseView(
    poseType: ExercisePoseType,
    accentColor: Color = CyanPulse,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_pose")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_phase"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianSurfaceHighest.copy(alpha = 0.65f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.82f
            val stroke = 5.dp.toPx()

            // Floor line
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(w * 0.12f, floorY),
                end = Offset(w * 0.88f, floorY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            when (poseType) {
                ExercisePoseType.PUSHUP, ExercisePoseType.PLANK, ExercisePoseType.PLANK_SHOULDER_TAP -> {
                    val drop = if (poseType == ExercisePoseType.PLANK) 0f else phase * h * 0.14f
                    val foot = Offset(w * 0.22f, floorY)
                    val hip = Offset(w * 0.48f, floorY - h * 0.18f + drop * 0.6f)
                    val shoulder = Offset(w * 0.72f, floorY - h * 0.28f + drop)
                    val hand = Offset(w * 0.75f, floorY)
                    val head = Offset(w * 0.80f, shoulder.y - h * 0.08f)

                    drawLine(accentColor, foot, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, hip, shoulder, strokeWidth = stroke, cap = StrokeCap.Round)
                    val armTarget = if (poseType == ExercisePoseType.PLANK_SHOULDER_TAP && phase > 0.5f) {
                        Offset(shoulder.x - w * 0.04f, shoulder.y + h * 0.04f)
                    } else hand
                    drawLine(VoltLime, shoulder, armTarget, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(accentColor, radius = 9.dp.toPx(), center = head)
                }

                ExercisePoseType.PIKE_PUSHUP -> {
                    val drop = phase * h * 0.14f
                    val foot = Offset(w * 0.22f, floorY)
                    val hip = Offset(w * 0.46f, floorY - h * 0.48f + drop * 0.3f)
                    val shoulder = Offset(w * 0.68f, floorY - h * 0.26f + drop)
                    val hand = Offset(w * 0.74f, floorY)
                    val head = Offset(w * 0.76f, shoulder.y + h * 0.04f)

                    drawLine(accentColor, foot, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, hip, shoulder, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(VoltLime, shoulder, hand, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(accentColor, radius = 9.dp.toPx(), center = head)
                }

                ExercisePoseType.SQUAT, ExercisePoseType.LUNGE -> {
                    val drop = phase * h * 0.18f
                    val foot1 = Offset(w * 0.42f, floorY)
                    val foot2 = if (poseType == ExercisePoseType.LUNGE) Offset(w * 0.65f, floorY) else Offset(w * 0.54f, floorY)
                    val knee = Offset(w * 0.55f, floorY - h * 0.22f + drop * 0.2f)
                    val hip = Offset(w * 0.40f, floorY - h * 0.38f + drop)
                    val shoulder = Offset(w * 0.47f, hip.y - h * 0.22f)
                    val head = Offset(shoulder.x + w * 0.02f, shoulder.y - h * 0.10f)

                    drawLine(accentColor, foot1, knee, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, foot2, knee, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, knee, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, hip, shoulder, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(VoltLime, shoulder, Offset(shoulder.x + w * 0.16f, shoulder.y + h * 0.05f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(accentColor, radius = 9.dp.toPx(), center = head)
                }

                ExercisePoseType.CRUNCH, ExercisePoseType.LEG_RAISE -> {
                    val lift = phase * h * 0.18f
                    val hip = Offset(w * 0.48f, floorY - h * 0.04f)
                    val shoulder = if (poseType == ExercisePoseType.CRUNCH) {
                        Offset(w * 0.26f, floorY - h * 0.08f - lift)
                    } else {
                        Offset(w * 0.24f, floorY - h * 0.06f)
                    }
                    val feet = if (poseType == ExercisePoseType.LEG_RAISE) {
                        Offset(w * 0.78f, floorY - h * 0.10f - lift * 1.4f)
                    } else {
                        Offset(w * 0.75f, floorY)
                    }
                    val knee = if (poseType == ExercisePoseType.CRUNCH) {
                        Offset(w * 0.64f, floorY - h * 0.20f)
                    } else {
                        Offset((hip.x + feet.x) / 2f, (hip.y + feet.y) / 2f)
                    }
                    val head = Offset(shoulder.x - w * 0.05f, shoulder.y - h * 0.08f)

                    drawLine(accentColor, shoulder, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, hip, knee, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(VoltLime, knee, feet, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(accentColor, radius = 9.dp.toPx(), center = head)
                }

                ExercisePoseType.JUMPING_JACK, ExercisePoseType.MOUNTAIN_CLIMBER, ExercisePoseType.BURPEE -> {
                    val spread = phase * w * 0.14f
                    val hip = Offset(w * 0.50f, floorY - h * 0.34f - phase * h * 0.05f)
                    val shoulder = Offset(w * 0.50f, hip.y - h * 0.22f)
                    val head = Offset(w * 0.50f, shoulder.y - h * 0.10f)
                    val leftFoot = Offset(w * 0.44f - spread, floorY - phase * h * 0.04f)
                    val rightFoot = Offset(w * 0.56f + spread, floorY - phase * h * 0.04f)
                    val leftHand = Offset(w * 0.34f, shoulder.y + h * 0.16f - phase * h * 0.34f)
                    val rightHand = Offset(w * 0.66f, shoulder.y + h * 0.16f - phase * h * 0.34f)

                    drawLine(accentColor, leftFoot, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, rightFoot, hip, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(accentColor, hip, shoulder, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(VoltLime, shoulder, leftHand, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(VoltLime, shoulder, rightHand, strokeWidth = stroke, cap = StrokeCap.Round)
                    drawCircle(accentColor, radius = 9.dp.toPx(), center = head)
                }
            }
        }
    }
}
