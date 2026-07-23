package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val SophisticatedDarkScheme =
  darkColorScheme(
    primary = PrimaryPurple,
    onPrimary = PrimaryContainerDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = PrimaryPurple,
    secondary = PrimaryPurple,
    background = BgDark,
    surface = SurfaceDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = OutlineDark,
    surfaceVariant = SurfaceDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = SophisticatedDarkScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
