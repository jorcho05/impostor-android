package com.impostor.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* Estilo "Liquid Glass": fondo de luces en movimiento y piezas de cristal translúcido encima. */

val Bg = Color(0xFF0B0917)
val Accent = Color(0xFF8B6CFF)
val Red = Color(0xFFFF6B70)
val Green = Color(0xFF4FE39A)
val Amber = Color(0xFFFFC46B)
val Muted = Color(0xFFCAC5DC)

val PanelShape = RoundedCornerShape(26.dp)
val PillShape = RoundedCornerShape(percent = 50)

/** Manchas de luz que se mueven despacio. La fase solo se lee al dibujar, sin recomponer. */
@Composable
fun LiquidBackground(modifier: Modifier = Modifier) {
    val phase = rememberInfiniteTransition(label = "fondo").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(28_000, easing = LinearEasing), RepeatMode.Restart),
        label = "fase",
    )
    Canvas(modifier.background(Bg)) {
        val t = phase.value
        fun blob(color: Color, x: Float, y: Float, radius: Float) {
            val center = Offset(size.width * x, size.height * y)
            val r = size.width * radius
            drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, r), r, center)
        }
        blob(Color(0xFF6A3DF5).copy(alpha = 0.75f), 0.10f + 0.14f * sin(t), 0.10f + 0.05f * cos(t), 0.95f)
        blob(Color(0xFF1677D9).copy(alpha = 0.60f), 0.98f + 0.10f * cos(t), 0.40f + 0.08f * sin(t), 0.85f)
        blob(Color(0xFFD03A8C).copy(alpha = 0.50f), 0.05f + 0.12f * cos(t), 0.70f + 0.07f * sin(t), 0.85f)
        blob(Color(0xFF12A5A0).copy(alpha = 0.45f), 0.85f + 0.14f * sin(t), 0.98f + 0.04f * cos(t), 0.80f)
    }
}

/** Superficie de cristal: relleno translúcido, reflejo superior y borde que coge la luz. */
fun Modifier.glass(shape: Shape = PanelShape, tint: Color? = null): Modifier {
    val fill = if (tint == null) {
        listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
    } else {
        listOf(Color.White.copy(alpha = 0.22f).compositeOver(tint), tint)
    }
    return clip(shape)
        .background(Brush.verticalGradient(fill))
        .background(
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.14f),
                0.35f to Color.Transparent,
                1f to Color.Transparent,
            )
        )
        .border(
            1.2.dp,
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.75f),
                0.4f to Color.White.copy(alpha = 0.12f),
                0.7f to Color.White.copy(alpha = 0.10f),
                1f to Color.White.copy(alpha = 0.50f),
            ),
            shape,
        )
}

/** Pieza de cristal pulsable: cede con un pequeño rebote al tocarla. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = PillShape,
    tint: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f,
        spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "pulsación",
    )
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .glass(shape, tint)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun glassFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = Color.White.copy(alpha = 0.16f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.10f),
    errorContainerColor = Color.White.copy(alpha = 0.10f),
    focusedBorderColor = Color.White.copy(alpha = 0.75f),
    unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
    focusedPlaceholderColor = Muted,
    unfocusedPlaceholderColor = Muted,
    cursorColor = Color.White,
)
