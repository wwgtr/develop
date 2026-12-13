// Ported from Kyant0/AndroidLiquidGlass (Apache-2.0), see LICENSE in this folder. Modified for ArchiveTune.
package moe.rukamori.archivetune.liquid

import androidx.compose.runtime.Composable

@Composable
fun Block(content: @Composable () -> Unit) {
    content()
}
