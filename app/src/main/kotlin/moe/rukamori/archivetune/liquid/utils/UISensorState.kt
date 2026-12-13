// Ported from Kyant0/AndroidLiquidGlass (Apache-2.0), see LICENSE in this folder. Modified for ArchiveTune.
package moe.rukamori.archivetune.liquid.utils

import androidx.compose.ui.geometry.Offset

interface UISensor {

    val gravityAngle: Float

    val gravity: Offset

    fun start()

    fun stop()
}
