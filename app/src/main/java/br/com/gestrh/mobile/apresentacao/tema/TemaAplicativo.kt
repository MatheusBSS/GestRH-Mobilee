package br.com.gestrh.mobile.apresentacao.tema

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val coresDoAplicativo = lightColorScheme(
    primary = Color(0xFF155E75),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EEF4),
    onPrimaryContainer = Color(0xFF103F50),
    secondary = Color(0xFF42616C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEAF0),
    onSecondaryContainer = Color(0xFF233F49),
    tertiary = Color(0xFF426656),
    onTertiary = Color.White,
    background = Color(0xFFF5F8FA),
    onBackground = Color(0xFF182C34),
    surface = Color.White,
    onSurface = Color(0xFF182C34),
    surfaceVariant = Color(0xFFE7EEF1),
    onSurfaceVariant = Color(0xFF465C66),
    surfaceContainer = Color(0xFFEDF3F6),
    outline = Color(0xFF71858E),
    outlineVariant = Color(0xFFCAD7DD),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val tipografia = Typography(
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 28.sp, lineHeight = 36.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
)

private val formas = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TemaGestRH(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = coresDoAplicativo, typography = tipografia,
        shapes = formas, content = content)
}
