package com.somebody.quarkvedio.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = QuarkPrimary,
    onPrimary = QuarkOnPrimary,
    primaryContainer = QuarkPrimaryContainer,
    onPrimaryContainer = QuarkOnPrimaryContainer,
    secondary = QuarkSecondary,
    onSecondary = QuarkOnSecondary,
    secondaryContainer = QuarkSecondaryContainer,
    onSecondaryContainer = QuarkOnSecondaryContainer,
    tertiary = QuarkTertiary,
    onTertiary = QuarkOnTertiary,
    tertiaryContainer = QuarkTertiaryContainer,
    onTertiaryContainer = QuarkOnTertiaryContainer,
    error = QuarkError,
    onError = QuarkOnError,
    errorContainer = QuarkErrorContainer,
    onErrorContainer = QuarkOnErrorContainer,
    background = QuarkBackground,
    onBackground = QuarkOnBackground,
    surface = QuarkSurface,
    onSurface = QuarkOnSurface,
    surfaceVariant = QuarkSurfaceVariant,
    onSurfaceVariant = QuarkOnSurfaceVariant,
    outline = QuarkOutline,
    outlineVariant = QuarkOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = QuarkPrimaryDark,
    onPrimary = QuarkOnPrimaryDark,
    primaryContainer = QuarkPrimaryContainerDark,
    onPrimaryContainer = QuarkOnPrimaryContainerDark,
    secondary = QuarkSecondaryDark,
    onSecondary = QuarkOnSecondaryDark,
    secondaryContainer = QuarkSecondaryContainerDark,
    onSecondaryContainer = QuarkOnSecondaryContainerDark,
    tertiary = QuarkTertiaryDark,
    onTertiary = QuarkOnTertiaryDark,
    tertiaryContainer = QuarkTertiaryContainerDark,
    onTertiaryContainer = QuarkOnTertiaryContainerDark,
    error = QuarkErrorDark,
    onError = QuarkOnErrorDark,
    errorContainer = QuarkErrorContainerDark,
    onErrorContainer = QuarkOnErrorContainerDark,
    background = QuarkBackgroundDark,
    onBackground = QuarkOnBackgroundDark,
    surface = QuarkSurfaceDark,
    onSurface = QuarkOnSurfaceDark,
    surfaceVariant = QuarkSurfaceVariantDark,
    onSurfaceVariant = QuarkOnSurfaceVariantDark,
    outline = QuarkOutlineDark,
    outlineVariant = QuarkOutlineVariantDark
)

@Composable
fun QuarkVedioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
