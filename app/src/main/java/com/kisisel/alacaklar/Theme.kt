package com.kisisel.alacaklar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Gece mavisi zemin + altın / nane / pembe vurgular. */
object Palette {
    val Bg = Color(0xFF0B0F1C)
    val Surface = Color(0xFF151A2C)
    val SurfaceHigh = Color(0xFF1F2640)
    val Outline = Color(0xFF2C3557)
    val Text = Color(0xFFF4F6FF)
    val TextDim = Color(0xFF98A2C8)
    val Ink = Color(0xFF1A1200)

    val Gold = Color(0xFFFFC145)
    val GoldDeep = Color(0xFFFF8A00)
    val Mint = Color(0xFF2EE6A6)
    val MintDeep = Color(0xFF14B8A6)
    val Pink = Color(0xFFFF4D8D)
    val Violet = Color(0xFF8B5CFF)
    val Sky = Color(0xFF3DA9FC)
    val Coral = Color(0xFFFF7A59)
    val Red = Color(0xFFFF5470)
}

object Brushes {
    val Gold = Brush.linearGradient(listOf(Color(0xFFFFD66E), Palette.GoldDeep))
    val Mint = Brush.linearGradient(listOf(Color(0xFF7CFFCB), Palette.MintDeep))
    val Gift = Brush.linearGradient(listOf(Palette.Pink, Palette.Violet))
    val MintBar = Brush.verticalGradient(listOf(Color(0xFF7CFFCB), Palette.MintDeep))
}

private val colors = darkColorScheme(
    primary = Palette.Gold,
    onPrimary = Palette.Ink,
    primaryContainer = Color(0xFF3A2C08),
    onPrimaryContainer = Palette.Gold,
    secondary = Palette.Pink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A1229),
    onSecondaryContainer = Palette.Pink,
    tertiary = Palette.Mint,
    onTertiary = Color(0xFF00281B),
    background = Palette.Bg,
    onBackground = Palette.Text,
    surface = Palette.Bg,
    onSurface = Palette.Text,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.TextDim,
    surfaceContainerLowest = Palette.Bg,
    surfaceContainerLow = Palette.Surface,
    surfaceContainer = Palette.Surface,
    surfaceContainerHigh = Palette.SurfaceHigh,
    surfaceContainerHighest = Palette.SurfaceHigh,
    outline = Palette.Outline,
    outlineVariant = Palette.Outline,
    error = Palette.Red,
    onError = Color.White,
)

private val base = Typography()
private val typography = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Black, letterSpacing = (-1).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge,
    bodyMedium = base.bodyMedium,
    bodySmall = base.bodySmall,
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.4.sp),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}

// ---------- Cinslerin renkleri ----------

fun Asset.color(): Color = when (this) {
    Asset.TRY -> Color(0xFFB794FF)
    Asset.USD -> Color(0xFF4ADE80)
    Asset.EUR -> Palette.Sky
    Asset.BILEZIK -> Color(0xFFFFA94D)
    else -> Palette.Gold
}

fun Asset.brush(): Brush = when (this) {
    Asset.TRY -> Brush.linearGradient(listOf(Color(0xFFD4BCFF), Color(0xFF7C4DFF)))
    Asset.USD -> Brush.linearGradient(listOf(Color(0xFF9BF5B8), Color(0xFF16A34A)))
    Asset.EUR -> Brush.linearGradient(listOf(Color(0xFF8CCBFF), Color(0xFF2563EB)))
    Asset.BILEZIK -> Brush.linearGradient(listOf(Color(0xFFFFD29B), Color(0xFFE8711A)))
    else -> Brush.linearGradient(listOf(Color(0xFFFFE89A), Color(0xFFFFA800)))
}

fun Asset.onColor(): Color = when (this) {
    Asset.TRY, Asset.EUR -> Color.White
    else -> Palette.Ink
}

fun Asset.symbol(): String = when (this) {
    Asset.TRY -> "₺"
    Asset.USD -> "$"
    Asset.EUR -> "€"
    Asset.GRAM -> "g"
    Asset.CEYREK -> "¼"
    Asset.YARIM -> "½"
    Asset.TAM -> "1"
    Asset.CUMHURIYET -> "C"
    Asset.BILEZIK -> "B"
}

// ---------- Kayıt türlerinin renkleri ----------

fun EntryKind.color(): Color = when (this) {
    EntryKind.LOAN -> Palette.Gold
    EntryKind.PAYMENT -> Palette.Mint
    EntryKind.GIFT -> Palette.Pink
}

fun EntryKind.brush(): Brush = when (this) {
    EntryKind.LOAN -> Brushes.Gold
    EntryKind.PAYMENT -> Brushes.Mint
    EntryKind.GIFT -> Brushes.Gift
}

fun EntryKind.onColor(): Color = when (this) {
    EntryKind.GIFT -> Color.White
    else -> Palette.Ink
}

fun EntryKind.icon(): ImageVector = when (this) {
    EntryKind.LOAN -> Icons.Default.Add
    EntryKind.PAYMENT -> Icons.Default.Check
    EntryKind.GIFT -> Icons.Default.Star
}

fun EntryKind.shortLabel(): String = when (this) {
    EntryKind.LOAN -> "Borç"
    EntryKind.PAYMENT -> "Ödeme"
    EntryKind.GIFT -> "Takı"
}

// ---------- Kişi renkleri (isme göre sabit) ----------

private val avatarPairs = listOf(
    Palette.Gold to Palette.GoldDeep,
    Palette.Pink to Palette.Violet,
    Palette.Sky to Palette.Violet,
    Palette.Mint to Palette.Sky,
    Palette.Coral to Palette.Pink,
    Palette.Violet to Palette.Sky,
    Color(0xFF4ADE80) to Palette.MintDeep,
)

fun avatarColors(name: String): Pair<Color, Color> =
    avatarPairs[Math.floorMod(name.trim().lowercase().hashCode(), avatarPairs.size)]

/** Kişi ekranının üst kısmı için koyulaştırılmış gradyan (beyaz yazı okunsun diye). */
fun heroBrushFor(name: String): Brush {
    val (a, b) = avatarColors(name)
    return Brush.linearGradient(listOf(lerp(a, Color.Black, 0.35f), lerp(b, Color.Black, 0.55f)))
}
