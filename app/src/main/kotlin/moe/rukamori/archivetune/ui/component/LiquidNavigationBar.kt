package moe.rukamori.archivetune.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.kyant.backdrop.Backdrop
import moe.rukamori.archivetune.liquid.components.LiquidBottomTab
import moe.rukamori.archivetune.liquid.components.LiquidBottomTabs
import moe.rukamori.archivetune.ui.screens.Screens

@Composable
fun LiquidNavigationBar(
    items: List<Screens>,
    backdrop: Backdrop,
    isSelected: (Screens) -> Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onSearchItemDoubleClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val selected = items.indexOfFirst(isSelected)
    var lastSelected by remember { mutableIntStateOf(0) }
    if (selected >= 0 && selected != lastSelected) lastSelected = selected
    val index by rememberUpdatedState(lastSelected)
    val colorScheme = MaterialTheme.colorScheme

    LiquidBottomTabs(
        selectedTabIndex = remember { { index } },
        onTabSelected = { target ->
            // Fires after a drag; taps and outside navigation already show the right screen.
            val screen = items.getOrNull(target)
            if (screen != null && items.any(isSelected) && !isSelected(screen)) onItemClick(screen, false)
        },
        backdrop = backdrop,
        tabsCount = items.size,
        modifier = modifier,
        isLightTheme = colorScheme.surface.luminance() > colorScheme.onSurface.luminance(),
        tintColor = colorScheme.primary,
    ) {
        items.forEach { screen ->
            val itemSelected = isSelected(screen)
            LiquidBottomTab(
                onClick = rememberNavigationItemClick(screen, itemSelected, onItemClick, onSearchItemDoubleClick),
            ) {
                Icon(
                    painter = painterResource(if (itemSelected) screen.iconIdActive else screen.iconIdInactive),
                    contentDescription = null,
                    tint = colorScheme.onSurface,
                )
                Text(
                    text = stringResource(screen.titleId),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}
