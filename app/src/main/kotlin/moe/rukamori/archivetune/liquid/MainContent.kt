// Ported from Kyant0/AndroidLiquidGlass (Apache-2.0), see LICENSE in this folder. Modified for ArchiveTune.
package moe.rukamori.archivetune.liquid

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import moe.rukamori.archivetune.liquid.destinations.AdaptiveLuminanceGlassContent
import moe.rukamori.archivetune.liquid.destinations.BottomTabsContent
import moe.rukamori.archivetune.liquid.destinations.ButtonsContent
import moe.rukamori.archivetune.liquid.destinations.ControlCenterContent
import moe.rukamori.archivetune.liquid.destinations.DialogContent
import moe.rukamori.archivetune.liquid.destinations.GlassPlaygroundContent
import moe.rukamori.archivetune.liquid.destinations.HomeContent
import moe.rukamori.archivetune.liquid.destinations.LazyScrollContainerContent
import moe.rukamori.archivetune.liquid.destinations.LockScreenContent
import moe.rukamori.archivetune.liquid.destinations.MagnifierContent
import moe.rukamori.archivetune.liquid.destinations.ProgressiveBlurContent
import moe.rukamori.archivetune.liquid.destinations.ScrollContainerContent
import moe.rukamori.archivetune.liquid.destinations.SliderContent
import moe.rukamori.archivetune.liquid.destinations.ToggleContent
import moe.rukamori.archivetune.liquid.utils.BackHandler

@Composable
fun MainContent() {
    val isLightTheme = !isSystemInDarkTheme()

    CompositionLocalProvider(
        LocalIndication provides ripple(color = if (isLightTheme) Color.Black else Color.White)
    ) {
        var destination by rememberSaveable { mutableStateOf(CatalogDestination.Home) }

        when (destination) {
            CatalogDestination.Home -> HomeContent(onNavigate = { destination = it })

            CatalogDestination.Buttons -> ButtonsContent()
            CatalogDestination.Toggle -> ToggleContent()
            CatalogDestination.Slider -> SliderContent()
            CatalogDestination.BottomTabs -> BottomTabsContent()
            CatalogDestination.Dialog -> DialogContent()

            CatalogDestination.LockScreen -> LockScreenContent()
            CatalogDestination.ControlCenter -> ControlCenterContent()
            CatalogDestination.Magnifier -> MagnifierContent()

            CatalogDestination.GlassPlayground -> GlassPlaygroundContent()
            CatalogDestination.AdaptiveLuminanceGlass -> AdaptiveLuminanceGlassContent()
            CatalogDestination.ProgressiveBlur -> ProgressiveBlurContent()
            CatalogDestination.ScrollContainer -> ScrollContainerContent()
            CatalogDestination.LazyScrollContainer -> LazyScrollContainerContent()
        }

        BackHandler(destination != CatalogDestination.Home) {
            destination = CatalogDestination.Home
        }
    }
}
