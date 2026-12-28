package com.notecalculator.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.notecalculator.app.R
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Unified 52dp top app bar with a subtle bottom hairline divider and ghost icon actions.
 */
@Composable
fun ScreenTopBar(
    title: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = NoteTheme.colors
    Column(modifier = modifier.fillMaxWidth().background(colors.surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(NoteTheme.spacing.topBarHeight)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                leading?.invoke()
                BasicText(
                    text = title,
                    style = NoteTheme.typography.title.copy(color = colors.textPrimary),
                    maxLines = 1
                )
            }
            if (trailing != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing
                )
            }
        }
        HairlineDivider()
    }
}

/**
 * Reusable 1dp horizontal hairline separator.
 */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NoteTheme.spacing.hairline)
            .background(NoteTheme.colors.border)
    )
}

/**
 * Bottom-anchored Neo-Bank sheet container with drag handle, header close icon, and scrollable body.
 */
@Composable
fun BottomSheetContainer(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = NoteTheme.colors
    val shapes = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val density = LocalDensity.current
    val containerHeightPx = LocalWindowInfo.current.containerSize.height
    val maxSheetHeight = with(density) { (containerHeightPx * SHEET_MAX_HEIGHT_RATIO).toDp() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(max = maxSheetHeight)
                    .clip(shapes)
                    .background(colors.background)
                    .border(NoteTheme.spacing.hairline, colors.border, shapes)
                    .navigationBarsPadding()
            ) {
                SheetHandleBar()
                SheetHeader(title = title, subtitle = subtitle, onDismiss = onDismiss)
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun SheetHandleBar() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(NoteTheme.colors.border)
        )
    }
}

@Composable
internal fun SheetHeader(title: String, onDismiss: () -> Unit, subtitle: String? = null) {
    val colors = NoteTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                text = title,
                style = NoteTheme.typography.title.copy(color = colors.textPrimary),
                maxLines = 1
            )
            if (!subtitle.isNullOrBlank()) {
                BasicText(
                    text = subtitle,
                    style = NoteTheme.typography.bodySmall.copy(color = colors.textMuted),
                    maxLines = 1
                )
            }
        }
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_x,
            contentDescription = NoteTheme.strings.close,
            onClick = onDismiss,
            ghost = true
        )
    }
}

/**
 * Clean non-Material pill toggle switch with instant state feedback.
 */
@Composable
fun NoteSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    val trackColor = if (checked) colors.primary else colors.border
    val alignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    Box(
        modifier = modifier
            .width(42.dp)
            .height(24.dp)
            .clip(CircleShape)
            .background(trackColor)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(3.dp),
        contentAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Minimal rotating arc spinner used exclusively for genuine async work (e.g., PNG card rendering).
 */
@Composable
fun LoadingSpinner(color: Color, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    val transition = rememberInfiniteTransition(label = "share_spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = FULL_CIRCLE_DEGREES,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SPINNER_DURATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinner_angle"
    )
    Canvas(modifier = modifier.size(size)) {
        drawArc(
            color = color.copy(alpha = TRACK_ALPHA),
            startAngle = 0f,
            sweepAngle = FULL_CIRCLE_DEGREES,
            useCenter = false,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = angle,
            sweepAngle = ARC_SWEEP_DEGREES,
            useCenter = false,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private const val SHEET_MAX_HEIGHT_RATIO = 0.88f
private const val FULL_CIRCLE_DEGREES = 360f
private const val ARC_SWEEP_DEGREES = 100f
private const val TRACK_ALPHA = 0.25f
private const val SPINNER_DURATION_MS = 800
