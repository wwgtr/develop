// Ported from Kyant0/AndroidLiquidGlass (Apache-2.0), see LICENSE in this folder. Modified for ArchiveTune.
package moe.rukamori.archivetune.liquid.utils

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
fun BackHandler(
    enabled: Boolean,
    onBack: () -> Unit
) {
    BackHandler(enabled, onBack)
}
