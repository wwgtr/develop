@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package moe.rukamori.archivetune.liquid.material

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import moe.rukamori.archivetune.liquid.components.LiquidButton

private val EmptyDraw: DrawScope.() -> Unit = {}

/**
 * Every app button is a [LiquidButton]. Buttons sit inside scrolling pages, so they use their own
 * empty backdrop: sampling the page they belong to would draw the page into itself.
 */
@Composable
internal fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    container: Color,
    content: Color,
    filled: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    minWidth: Dp = 58.dp,
    minHeight: Dp = 40.dp,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    body: @Composable RowScope.() -> Unit,
) {
    val visible = container.alpha > 0f
    LiquidButton(
        onClick = onClick,
        backdrop = rememberCanvasBackdrop(EmptyDraw),
        modifier = modifier.minimumInteractiveComponentSize().alpha(if (enabled) 1f else 0.38f),
        isInteractive = enabled,
        tint = if (filled && visible) container else Color.Unspecified,
        surfaceColor =
            when {
                filled && visible -> Color.Unspecified
                visible -> container.copy(alpha = container.alpha * 0.7f)
                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            },
        enabled = enabled,
        onLongClick = onLongClick,
        interactionSource = interactionSource,
        refract = false,
        minWidth = minWidth,
        minHeight = minHeight,
        contentPadding = contentPadding,
        spacing = 0.dp,
    ) {
        CompositionLocalProvider(LocalContentColor provides content) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) { body() }
        }
    }
}

@Composable
private fun FromColors(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: ButtonColors,
    filled: Boolean,
    contentPadding: PaddingValues,
    interactionSource: MutableInteractionSource?,
    body: @Composable RowScope.() -> Unit,
) = GlassButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    container = if (enabled) colors.containerColor else colors.disabledContainerColor,
    content = if (enabled) colors.contentColor else colors.disabledContentColor,
    filled = filled,
    interactionSource = interactionSource,
    contentPadding = contentPadding,
    body = body,
)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = FromColors(onClick, modifier, enabled, colors, true, contentPadding, interactionSource, content)

@Composable
fun ElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: ButtonColors = ButtonDefaults.elevatedButtonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = FromColors(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = FromColors(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = FromColors(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = FromColors(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

@Composable
private fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: IconButtonColors,
    filled: Boolean,
    interactionSource: MutableInteractionSource?,
    content: @Composable () -> Unit,
) = GlassButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    container = if (enabled) colors.containerColor else colors.disabledContainerColor,
    content = if (enabled) colors.contentColor else colors.disabledContentColor,
    filled = filled,
    interactionSource = interactionSource,
    minWidth = 40.dp,
    contentPadding = PaddingValues(0.dp),
) { content() }

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: Any? = null,
    shape: Any? = null,
    content: @Composable () -> Unit,
) = GlassIconButton(onClick, modifier, enabled, colors, false, interactionSource, content)

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = GlassIconButton(onClick, modifier, enabled, colors, true, interactionSource, content)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = GlassIconButton(onClick, modifier, enabled, colors, false, interactionSource, content)

@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: IconButtonColors = IconButtonDefaults.outlinedIconButtonColors(),
    border: Any? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = GlassIconButton(onClick, modifier, enabled, colors, false, interactionSource, content)

private fun Modifier.toggled(checked: Boolean) =
    semantics {
        toggleableState = ToggleableState(checked)
    }

@Composable
fun ToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    colors: ToggleButtonColors = ToggleButtonDefaults.toggleButtonColors(),
    elevation: Any? = null,
    border: Any? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = GlassButton(
    onClick = { onCheckedChange(!checked) },
    modifier = modifier.toggled(checked),
    enabled = enabled,
    container = if (checked) colors.checkedContainerColor else colors.containerColor,
    content = if (checked) colors.checkedContentColor else colors.contentColor,
    filled = checked,
    interactionSource = interactionSource,
    contentPadding = contentPadding,
    body = content,
)

@Composable
private fun GlassIconToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: IconToggleButtonColors,
    interactionSource: MutableInteractionSource?,
    content: @Composable () -> Unit,
) = GlassButton(
    onClick = { onCheckedChange(!checked) },
    modifier = modifier.toggled(checked),
    enabled = enabled,
    container = if (checked) colors.checkedContainerColor else colors.containerColor,
    content = if (checked) colors.checkedContentColor else colors.contentColor,
    filled = checked,
    interactionSource = interactionSource,
    minWidth = 40.dp,
    contentPadding = PaddingValues(0.dp),
) { content() }

@Composable
fun IconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconToggleButtonColors = IconButtonDefaults.iconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: Any? = null,
    content: @Composable () -> Unit,
) = GlassIconToggle(checked, onCheckedChange, modifier, enabled, colors, interactionSource, content)

@Composable
fun FilledTonalIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: Any? = null,
    shape: Any? = null,
    colors: IconToggleButtonColors = IconButtonDefaults.filledTonalIconToggleButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = GlassIconToggle(checked, onCheckedChange, modifier, enabled, colors, interactionSource, content)

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Any? = null,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = GlassButton(
    onClick = onClick,
    modifier = modifier,
    enabled = true,
    container = containerColor,
    content = contentColor,
    filled = true,
    interactionSource = interactionSource,
    minWidth = 56.dp,
    minHeight = 56.dp,
    contentPadding = PaddingValues(0.dp),
) { content() }

@Composable
fun ExtendedFloatingActionButton(
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    shape: Any? = null,
    containerColor: Color = FloatingActionButtonDefaults.containerColor,
    contentColor: Color = contentColorFor(containerColor),
) = GlassButton(
    onClick = onClick,
    modifier = modifier,
    enabled = true,
    container = containerColor,
    content = contentColor,
    filled = true,
    minWidth = 56.dp,
    minHeight = 56.dp,
    contentPadding = PaddingValues(horizontal = 16.dp),
) {
    icon()
    if (expanded) {
        Spacer(Modifier.width(12.dp))
        text()
    }
}

object LiquidSplitButton {
    @Composable
    fun LeadingButton(
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        shapes: Any? = null,
        colors: ButtonColors = ButtonDefaults.buttonColors(),
        contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
        content: @Composable RowScope.() -> Unit,
    ) = FromColors(onClick, modifier, enabled, colors, true, contentPadding, null, content)

    @Composable
    fun TonalLeadingButton(
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        shapes: Any? = null,
        colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
        contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
        content: @Composable RowScope.() -> Unit,
    ) = FromColors(onClick, modifier, enabled, colors, false, contentPadding, null, content)

    @Composable
    fun TrailingButton(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        shapes: Any? = null,
        colors: ButtonColors = ButtonDefaults.buttonColors(),
        contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
        content: @Composable RowScope.() -> Unit,
    ) = FromColors({ onCheckedChange(!checked) }, modifier.toggled(checked), enabled, colors, true, contentPadding, null, content)

    @Composable
    fun TonalTrailingButton(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        shapes: Any? = null,
        colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
        contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
        content: @Composable RowScope.() -> Unit,
    ) = FromColors({ onCheckedChange(!checked) }, modifier.toggled(checked), enabled, colors, false, contentPadding, null, content)
}
