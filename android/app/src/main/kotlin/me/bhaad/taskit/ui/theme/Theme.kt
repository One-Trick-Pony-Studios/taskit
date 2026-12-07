package me.bhaad.taskit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import me.bhaad.taskit.R

val TaskItGreen = Color(0xFF01A414)
val GradientYellow80 = Color(0x80FDFF8E)
val GradientLime80 = Color(0x80A8D16A)
val GradientGreen80 = Color(0x8001A414)

val GradientYellow4D = Color(0x4DFDFF8E)
val GradientLime4D = Color(0x4DA8D16A)
val GradientGreen4D = Color(0x4D01A414)

val GradientYellow66 = Color(0x66FDFF8E)
val GradientLime66 = Color(0x66A8D16A)
val GradientGreen66 = Color(0x6601A414)

val OnboardingBgTop = Color(0xFFF9FFF9)
val OnboardingBgBottom = Color(0xFFE8F5E9)

val RhodiumLibreFontFamily = FontFamily(
    Font(R.font.rhodium_libre_regular)
)

private val TaskItLightColorScheme = lightColorScheme(
    primary = TaskItGreen,
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
)

@Composable
fun TaskItTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TaskItLightColorScheme,
        content = content
    )
}
