package com.example.grocerystorefinder.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LilacAsh,
    onPrimary = NightSlate,
    primaryContainer = CharcoalPlum,
    onPrimaryContainer = LavenderMist,
    secondary = PaleSlate,
    onSecondary = NightSlate,
    secondaryContainer = NightElevated,
    onSecondaryContainer = PaleSlate,
    tertiary = GreyOlive,
    onTertiary = NightSlate,
    background = NightSlate,
    onBackground = LavenderMist,
    surface = NightSlate,
    onSurface = LavenderMist,
    surfaceVariant = NightCard,
    onSurfaceVariant = PaleSlate,
    outline = GreyOlive,
    outlineVariant = NightElevated,
    inverseSurface = LavenderMist,
    inverseOnSurface = DeepSlateInk
)

private val LightColorScheme = lightColorScheme(
    primary = CharcoalPlum,
    onPrimary = LavenderMist,
    primaryContainer = LilacAsh,
    onPrimaryContainer = DeepSlateInk,
    secondary = GreyOlive,
    onSecondary = LavenderMist,
    secondaryContainer = PaleSlate,
    onSecondaryContainer = DeepSlateInk,
    tertiary = LilacAsh,
    onTertiary = DeepSlateInk,
    background = LavenderMist,
    onBackground = DeepSlateInk,
    surface = LavenderMist,
    onSurface = DeepSlateInk,
    surfaceVariant = PaleSlate,
    onSurfaceVariant = MutedSlateText,
    outline = GreyOlive,
    outlineVariant = SoftBorder,
    inverseSurface = DeepSlateInk,
    inverseOnSurface = LavenderMist
)

@Composable
fun GroceryStoreFinderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disabled by default so the app uses its custom palette instead of wallpaper colors.
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
