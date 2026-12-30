package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.PaletteId

val LocalVisionPalette = staticCompositionLocalOf { TerracottaPalette }

val VisionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Horizon2027Theme(
    paletteId: PaletteId = PaletteId.TERRACOTTA,
    content: @Composable () -> Unit
) {
    val paletteSpec = paletteSpecFor(paletteId)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !paletteSpec.isDark
                controller.isAppearanceLightNavigationBars = !paletteSpec.isDark
            }
        }
    }

    CompositionLocalProvider(LocalVisionPalette provides paletteSpec) {
        MaterialTheme(
            colorScheme = paletteSpec.colorScheme,
            typography = VisionTypography,
            shapes = VisionShapes,
            content = content
        )
    }
}
