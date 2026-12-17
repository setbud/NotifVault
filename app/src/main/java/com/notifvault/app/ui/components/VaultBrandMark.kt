package com.notifvault.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notifvault.app.ui.theme.LocalVaultColors

/**
 * Coral-orange Shield with White Padlock — exact brand emblem matching Screen 1 header & Screen 4 hero.
 */
@Composable
fun NotifVaultShieldMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    outlined: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = shieldPath(w, h)

        if (outlined) {
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF6D3F), Color(0xFFE6481C)),
                ),
                style = Stroke(width = w * 0.085f, join = StrokeJoin.Round),
            )
            // Soft dark-coral inner tint
            drawPath(
                path = shield,
                color = Color(0x33F05A28),
            )
        } else {
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF7547), Color(0xFFEA4D20)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
            )
        }

        // Crisp white padlock inside shield
        val lockW = w * 0.34f
        val lockH = h * 0.27f
        val lockLeft = (w - lockW) / 2f
        val lockTop = h * 0.46f

        // Shackle arc
        drawArc(
            color = Color.White,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.29f),
            size = Size(w * 0.22f, h * 0.24f),
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )
        // Lock body
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(lockLeft, lockTop),
            size = Size(lockW, lockH),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f),
        )
        // Keyhole dot
        drawCircle(
            color = Color(0xFFEA4D20),
            radius = w * 0.036f,
            center = Offset(w * 0.5f, lockTop + lockH * 0.46f),
        )
    }
}

/**
 * Fresh Emerald Green Shield with crisp white Checkmark — Screen 1 hero & Screen 4 footer badge.
 */
@Composable
fun SafeCheckShieldIcon(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    active: Boolean = true,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = shieldPath(w, h)

        val topColor = if (active) Color(0xFF28C76F) else Color(0xFFFF7547)
        val botColor = if (active) Color(0xFF16A34A) else Color(0xFFEA4D20)

        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(topColor, botColor)),
        )

        if (active) {
            val check = Path().apply {
                moveTo(w * 0.33f, h * 0.50f)
                lineTo(w * 0.45f, h * 0.62f)
                lineTo(w * 0.68f, h * 0.38f)
            }
            drawPath(
                path = check,
                color = Color.White,
                style = Stroke(
                    width = w * 0.095f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        } else {
            // Exclamation mark when Notification Access needs enabling
            drawLine(
                color = Color.White,
                start = Offset(w * 0.5f, h * 0.33f),
                end = Offset(w * 0.5f, h * 0.54f),
                strokeWidth = w * 0.095f,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.052f,
                center = Offset(w * 0.5f, h * 0.66f),
            )
        }
    }
}

/**
 * Hero illustration for Screen 2 (Terhapus):
 * Soft peach circular aura + metallic slate trash can + coral-orange restore arrow badge.
 */
@Composable
fun DeletedVaultIllustration(modifier: Modifier = Modifier) {
    val colors = LocalVaultColors.current
    Box(
        modifier = modifier.size(132.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(colors.accentSoft),
        )
        Canvas(modifier = Modifier.size(104.dp)) {
            val w = size.width
            val h = size.height

            // Trash lid handle
            drawRoundRect(
                color = Color(0xFF475569),
                topLeft = Offset(w * 0.39f, h * 0.13f),
                size = Size(w * 0.22f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
            )
            // Trash lid bar
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF475569))),
                topLeft = Offset(w * 0.22f, h * 0.20f),
                size = Size(w * 0.52f, h * 0.095f),
                cornerRadius = CornerRadius(w * 0.045f, w * 0.045f),
            )
            // Trash body (tapered rounded trapezoid)
            val bodyPath = Path().apply {
                moveTo(w * 0.26f, h * 0.31f)
                lineTo(w * 0.70f, h * 0.31f)
                lineTo(w * 0.65f, h * 0.80f)
                quadraticTo(w * 0.64f, h * 0.86f, w * 0.58f, h * 0.86f)
                lineTo(w * 0.38f, h * 0.86f)
                quadraticTo(w * 0.32f, h * 0.86f, w * 0.31f, h * 0.80f)
                close()
            }
            drawPath(
                path = bodyPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF6B7280), Color(0xFF94A3B8), Color(0xFF4B5563)),
                ),
            )
            // 3 vertical grooves on trash body
            listOf(0.39f, 0.48f, 0.57f).forEach { xRatio ->
                drawLine(
                    color = Color(0x55334155),
                    start = Offset(w * xRatio, h * 0.40f),
                    end = Offset(w * xRatio, h * 0.75f),
                    strokeWidth = w * 0.035f,
                    cap = StrokeCap.Round,
                )
            }

            // Bottom-right Coral-Orange circular Restore badge
            val badgeCenter = Offset(w * 0.69f, h * 0.70f)
            val badgeR = w * 0.21f
            drawCircle(
                color = Color.White,
                radius = badgeR + w * 0.03f,
                center = badgeCenter,
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF7245), Color(0xFFEA4C20)),
                    start = Offset(badgeCenter.x - badgeR, badgeCenter.y - badgeR),
                    end = Offset(badgeCenter.x + badgeR, badgeCenter.y + badgeR),
                ),
                radius = badgeR,
                center = badgeCenter,
            )
            // Circular counter-clockwise restore arrow inside badge
            val arcR = badgeR * 0.52f
            drawArc(
                color = Color.White,
                startAngle = -55f,
                sweepAngle = 275f,
                useCenter = false,
                topLeft = Offset(badgeCenter.x - arcR, badgeCenter.y - arcR),
                size = Size(arcR * 2, arcR * 2),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
            )
            // Arrow head
            val arrow = Path().apply {
                moveTo(badgeCenter.x + arcR * 0.35f, badgeCenter.y - arcR * 1.05f)
                lineTo(badgeCenter.x + arcR * 0.92f, badgeCenter.y - arcR * 0.58f)
                lineTo(badgeCenter.x + arcR * 0.28f, badgeCenter.y - arcR * 0.35f)
                close()
            }
            drawPath(path = arrow, color = Color.White)
        }
    }
}

/**
 * Hero illustration for Screen 3 (Smart Shield):
 * Soft peach aura + Coral-Orange outlined shield + bold funnel glyph inside.
 */
@Composable
fun SmartShieldFunnelIllustration(modifier: Modifier = Modifier) {
    val colors = LocalVaultColors.current
    Box(
        modifier = modifier.size(124.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .clip(CircleShape)
                .background(colors.accentSoft),
        )
        Canvas(modifier = Modifier.size(88.dp)) {
            val w = size.width
            val h = size.height
            val shield = shieldPath(w, h)

            drawPath(
                path = shield,
                color = if (colors.isDark) Color(0xFF231815) else Color.White,
            )
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF7B52), Color(0xFFEA4C20)),
                ),
                style = Stroke(width = w * 0.075f, join = StrokeJoin.Round),
            )

            // Crisp funnel glyph inside shield
            val funnel = Path().apply {
                moveTo(w * 0.31f, h * 0.33f)
                lineTo(w * 0.69f, h * 0.33f)
                lineTo(w * 0.55f, h * 0.52f)
                lineTo(w * 0.55f, h * 0.69f)
                lineTo(w * 0.45f, h * 0.64f)
                lineTo(w * 0.45f, h * 0.52f)
                close()
            }
            drawPath(
                path = funnel,
                brush = Brush.verticalGradient(listOf(Color(0xFFFF6D3F), Color(0xFFEA4C20))),
            )
        }
    }
}

private fun shieldPath(w: Float, h: Float): Path = Path().apply {
    moveTo(w * 0.50f, h * 0.08f)
    lineTo(w * 0.86f, h * 0.21f)
    lineTo(w * 0.86f, h * 0.50f)
    cubicTo(
        w * 0.86f, h * 0.72f,
        w * 0.69f, h * 0.86f,
        w * 0.50f, h * 0.93f,
    )
    cubicTo(
        w * 0.31f, h * 0.86f,
        w * 0.14f, h * 0.72f,
        w * 0.14f, h * 0.50f,
    )
    lineTo(w * 0.14f, h * 0.21f)
    close()
}
