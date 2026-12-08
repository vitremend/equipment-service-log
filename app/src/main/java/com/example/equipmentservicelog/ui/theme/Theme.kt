package com.example.equipmentservicelog.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5EAFF),
    onPrimaryContainer = Color(0xFF183990),
    secondary = Color(0xFF59616E),
    secondaryContainer = Color(0xFFE8E9ED),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF8A5E19),
    tertiaryContainer = Color(0xFFFFEDCC),
    onTertiaryContainer = Color(0xFF68460C),
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFECEDEF),
    onSurfaceVariant = Color(0xFF5C6370),
    outline = Color(0xFF737A86),
    outlineVariant = Color(0xFFD8DBE1)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8BCFF),
    onPrimary = Color(0xFF132451),
    primaryContainer = Color(0xFF233056),
    onPrimaryContainer = Color(0xFFD6DFFF),
    secondary = Steel,
    secondaryContainer = Color(0xFF292E38),
    onSecondaryContainer = Color(0xFFE2E5EC),
    tertiary = Color(0xFFE8BF72),
    tertiaryContainer = Color(0xFF3D3220),
    onTertiaryContainer = Color(0xFFF5D89F),
    background = Graphite,
    onBackground = Color(0xFFF1F2F5),
    surface = Panel,
    onSurface = Color(0xFFF1F2F5),
    surfaceVariant = Color(0xFF22262E),
    onSurfaceVariant = Steel,
    outline = Color(0xFF747C8C),
    outlineVariant = Color(0xFF303640)
)

@Composable
fun EquipmentServiceLogTheme(
    darkTheme: Boolean = true,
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
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(8.dp),
            large = RoundedCornerShape(10.dp)
        ),
        content = content
    )
}
