package com.morphbar

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * How the container is painted (solid, glass, neon, neumorphic...).
 * Platform-specific materials live in `morphbar-effects`.
 */
@Stable
interface BarMaterial {
    fun DrawScope.drawContainer(path: Path, colors: BarColors)
}

/** Plain fill with [BarColors.container]. */
object SolidMaterial : BarMaterial {
    override fun DrawScope.drawContainer(path: Path, colors: BarColors) {
        drawPath(path, colors.container)
    }
}
