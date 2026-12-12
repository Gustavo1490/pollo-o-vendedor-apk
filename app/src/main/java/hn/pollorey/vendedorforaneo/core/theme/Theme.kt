package hn.pollorey.vendedorforaneo.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object PolloReyColors {
    val CrimsonPrimary = Color(0xFFB71C1C)
    val CrimsonDark = Color(0xFF8E1414)
    val CrimsonSoft = Color(0xFFFFEBEE)
    val AmberSecondary = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val AmberDark = Color(0xFF92400E)

    val SurfaceBackground = Color(0xFFF6F5F2)
    val CardWhite = Color(0xFFFFFFFF)
    val BorderSubtle = Color(0xFFE5E2DC)

    val TextPrimary = Color(0xFF1F2421)
    val TextSecondary = Color(0xFF5A625E)

    val SuccessGreen = Color(0xFF15803D)
    val SuccessSoft = Color(0xFFDCFCE7)
    val WarningAmber = Color(0xFFB45309)
    val WarningSoft = Color(0xFFFEF3C7)
    val ErrorRed = Color(0xFFDC2626)
    val ErrorSoft = Color(0xFFFEE2E2)
    val InfoBlue = Color(0xFF1D4ED8)
    val InfoSoft = Color(0xFFDBEAFE)
    val OfflineBarBg = Color(0xFF1E293B)
    val OfflineBarText = Color(0xFFFDE68A)
}

private val LightColors = lightColorScheme(
    primary = PolloReyColors.CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = PolloReyColors.CrimsonSoft,
    onPrimaryContainer = PolloReyColors.CrimsonDark,
    secondary = PolloReyColors.AmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = PolloReyColors.AmberSoft,
    onSecondaryContainer = PolloReyColors.AmberDark,
    background = PolloReyColors.SurfaceBackground,
    onBackground = PolloReyColors.TextPrimary,
    surface = PolloReyColors.CardWhite,
    onSurface = PolloReyColors.TextPrimary,
    surfaceVariant = Color(0xFFF1EFEA),
    onSurfaceVariant = PolloReyColors.TextSecondary,
    outline = PolloReyColors.BorderSubtle,
    error = PolloReyColors.ErrorRed,
    onError = Color.White,
    errorContainer = PolloReyColors.ErrorSoft,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val PolloReyTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun PolloReyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = PolloReyTypography,
        content = content
    )
}
