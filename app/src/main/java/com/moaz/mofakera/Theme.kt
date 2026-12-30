package com.moaz.mofakera

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF0B0B0F)
val BgSoft = Color(0xFF101017)
val Card = Color(0xFF15151C)
val CardHi = Color(0xFF1D1D26)
val Gold = Color(0xFFE8B65A)
val GoldSoft = Color(0x2EE8B65A)
val TextMain = Color(0xFFF4F1EA)
val TextDim = Color(0xFF8C8A96)
val TextFaint = Color(0xFF55535F)
val Line = Color(0xFF262630)
val OnGold = Color(0xFF191206)
val Danger = Color(0xFFE4695B)

val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

fun ts(
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = TextMain,
    lineHeight: Int = 0
): TextStyle = TextStyle(
    fontFamily = Tajawal,
    fontSize = size.sp,
    fontWeight = weight,
    color = color,
    lineHeight = if (lineHeight > 0) lineHeight.sp else TextUnit.Unspecified
)

private val scheme = darkColorScheme(
    primary = Gold,
    onPrimary = OnGold,
    background = Bg,
    onBackground = TextMain,
    surface = Card,
    onSurface = TextMain,
    surfaceVariant = CardHi,
    onSurfaceVariant = TextDim,
    error = Danger,
    onError = Color(0xFF190706)
)

@Composable
fun MofakeraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalTextStyle provides ts(16)) {
            content()
        }
    }
}
