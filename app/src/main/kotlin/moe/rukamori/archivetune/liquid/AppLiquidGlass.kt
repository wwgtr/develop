package moe.rukamori.archivetune.liquid

import android.os.Build
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import moe.rukamori.archivetune.liquid.components.LiquidSlider
import moe.rukamori.archivetune.liquid.components.LiquidToggle

/** Refraction needs AGSL shaders, so the app only switches to liquid glass on Android 13+. */
val isLiquidGlassSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** The page content behind the floating bars. Only provide it outside the recorded content. */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@Composable
private fun rememberFlatBackdrop(color: Color): Backdrop {
    val onDraw: DrawScope.() -> Unit = remember(color) { { drawRect(color) } }
    return rememberCanvasBackdrop(onDraw)
}

@Composable
fun AppLiquidSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val currentChecked by rememberUpdatedState(checked)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnChange by rememberUpdatedState(onCheckedChange)
    LiquidToggle(
        selected = remember { { currentChecked } },
        onSelect = remember {
            { value: Boolean -> if (currentEnabled && value != currentChecked) currentOnChange(value) }
        },
        backdrop = rememberFlatBackdrop(MaterialTheme.colorScheme.surface),
        modifier =
            Modifier
                .alpha(if (enabled) 1f else 0.38f)
                // Keeps a horizontal drag from also clicking the preference row.
                .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> change.consume() } },
        tapEnabled = false,
    )
}

@Composable
fun AppLiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    onValueChangeFinished: () -> Unit = {},
) {
    val currentValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    Box(modifier.height(44.dp), contentAlignment = Alignment.CenterStart) {
        LiquidSlider(
            value = remember { { currentValue } },
            onValueChange = remember { { updated: Float -> currentOnChange(updated) } },
            valueRange = valueRange,
            visibilityThreshold = (valueRange.endInclusive - valueRange.start) / 1000f,
            backdrop = rememberFlatBackdrop(Color.Transparent),
            activeColor = activeColor,
            inactiveColor = activeColor.copy(alpha = 0.3f),
            onValueChangeFinished = remember { { currentOnFinished() } },
        )
    }
}
