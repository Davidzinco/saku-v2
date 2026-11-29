package com.saku.v2.ui.liquidglass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.saku.v2.ui.theme.SakuTheme

/**
 * Provides the ambient canvas [Backdrop] to descendant glass surfaces.
 * Draws the clean solid Warm Ivory / Pure OLED Black canvas via [drawWithCache]
 * without allocating a redundant full-screen offscreen layer behind scrolling content
 * (the floating dock captures live scrolling content via `shellBackdrop` in `MainScreen`).
 */
val LocalCanvasBackdrop = staticCompositionLocalOf<Backdrop?> { null }

@Composable
fun AuroraBackground(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = SakuTheme.colors

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val canvasColor = colors.canvasGradientStart
                    onDrawBehind {
                        drawRect(color = canvasColor)
                    }
                }
        )

        CompositionLocalProvider(LocalCanvasBackdrop provides backdrop) {
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}
