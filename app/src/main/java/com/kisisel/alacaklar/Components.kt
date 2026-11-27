package com.kisisel.alacaklar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt

/** Ekranların üstündeki gradyanlı, süslü bölüm. */
@Composable
fun Hero(brush: Brush, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(brush)
            .drawBehind {
                drawCircle(
                    Color.White.copy(alpha = 0.12f),
                    radius = size.width * 0.38f,
                    center = Offset(size.width * 0.95f, size.height * 0.02f),
                )
                drawCircle(
                    Color.White.copy(alpha = 0.07f),
                    radius = size.width * 0.22f,
                    center = Offset(size.width * 0.02f, size.height * 1.0f),
                )
                drawCircle(
                    Color.Black.copy(alpha = 0.06f),
                    radius = size.width * 0.12f,
                    center = Offset(size.width * 0.70f, size.height * 0.92f),
                )
            }
            .statusBarsPadding()
            .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 26.dp),
        content = content,
    )
}

@Composable
fun AssetBadge(asset: Asset, size: Dp = 28.dp, ring: Color? = null) {
    Box(
        modifier = Modifier
            .size(size)
            .then(if (ring != null) Modifier.border(2.dp, ring, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(asset.brush()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            asset.symbol(),
            color = asset.onColor(),
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.46f).sp,
            maxLines = 1,
        )
    }
}

@Composable
fun AmountChip(asset: Asset, value: Double, big: Boolean = false) {
    val c = asset.color()
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(c.copy(alpha = 0.14f))
            .border(1.dp, c.copy(alpha = 0.45f), shape)
            .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AssetBadge(asset, if (big) 26.dp else 20.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            Money.format(value, asset),
            color = c,
            style = if (big) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
        )
    }
}

fun initials(name: String): String = name.trim()
    .split(Regex("\\s+"))
    .filter { it.isNotEmpty() }
    .take(2)
    .joinToString("") { it.take(1).uppercase(TR) }
    .ifEmpty { "?" }

@Composable
fun Avatar(name: String, size: Dp, ring: Color? = null) {
    val (a, b) = avatarColors(name)
    Box(
        modifier = Modifier
            .size(size)
            .then(if (ring != null) Modifier.border(3.dp, ring, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(a, b))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials(name),
            style = TextStyle(
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = (size.value * 0.38f).sp,
                shadow = Shadow(Color.Black.copy(alpha = 0.35f), Offset(0f, 2f), 6f),
            ),
        )
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Text(
        text.uppercase(TR),
        color = color,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun SectionHeader(text: String, accent: Color = Palette.TextDim, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(TR), style = MaterialTheme.typography.labelSmall, color = Palette.TextDim)
    }
}

@Composable
fun KindIcon(kind: EntryKind, size: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(kind.color().copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(kind.icon(), contentDescription = null, tint = kind.color(), modifier = Modifier.size(size * 0.55f))
    }
}

/** Geçmiş / takı listesindeki tek satır. [avatarName] verilirse solda kişinin avatarı çıkar. */
@Composable
fun EntryRow(entry: Entry, title: String, subtitle: String, avatarName: String?, onClick: () -> Unit) {
    val sign = when (entry.kind) {
        EntryKind.LOAN -> "+"
        EntryKind.PAYMENT -> "−"
        EntryKind.GIFT -> ""
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Palette.Surface,
        border = BorderStroke(1.dp, Palette.Outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (avatarName != null) Avatar(avatarName, 42.dp) else KindIcon(entry.kind, 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextDim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssetBadge(entry.asset, 18.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    sign + Money.format(entry.amount, entry.asset),
                    style = MaterialTheme.typography.titleMedium,
                    color = entry.kind.color(),
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, unit: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 9.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Palette.Text, maxLines = 1)
        Text(unit, style = MaterialTheme.typography.bodySmall, color = Palette.TextDim, maxLines = 1)
    }
}

@Composable
fun PaymentCard(stats: PaymentStats, monthCounts: Map<Int, Int>, hasDebt: Boolean, modifier: Modifier = Modifier) {
    val late = hasDebt && stats.isLate
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Palette.Surface,
        border = BorderStroke(1.dp, if (late) Palette.Red.copy(alpha = 0.5f) else Palette.Outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ödeme düzeni", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                when {
                    late -> StatusPill("Gecikti", Palette.Red)
                    stats.count > 0 && hasDebt -> StatusPill("Ödüyor", Palette.Mint)
                    stats.count == 0 && hasDebt -> StatusPill("Ödeme yok", Palette.Gold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("ÖDEME", "${stats.count}", "kez", Palette.Mint, Modifier.weight(1f))
                StatTile(
                    "ORTALAMA",
                    stats.averageIntervalDays?.let { "${it.roundToInt()}" } ?: "–",
                    if (stats.averageIntervalDays != null) "günde bir" else "veri az",
                    Palette.Sky,
                    Modifier.weight(1f),
                )
                val since = stats.daysSinceLast
                StatTile(
                    "SON ÖDEME",
                    when (since) {
                        null -> "–"
                        0L -> "Bugün"
                        else -> "$since"
                    },
                    if (since == null || since == 0L) " " else "gün önce",
                    Palette.Gold,
                    Modifier.weight(1f),
                )
            }
            if (late) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.Red.copy(alpha = 0.14f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Palette.Red, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Son ödemeden bu yana alışılandan çok daha uzun süre geçti.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.Red,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionHeader("Son 12 ay", accent = Palette.Mint)
            Spacer(Modifier.height(10.dp))
            val months = Dates.lastMonths(12)
            val peak = max(1, months.maxOf { monthCounts[it.first] ?: 0 })
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                months.forEach { (key, _) ->
                    val c = monthCounts[key] ?: 0
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (c > 0) {
                            Text("$c", fontSize = 10.sp, color = Palette.Mint, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(if (c == 0) 6.dp else (16f + 54f * c / peak).dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (c > 0) Brushes.MintBar else Brush.linearGradient(listOf(Palette.SurfaceHigh, Palette.SurfaceHigh))),
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                months.forEach { (_, label) ->
                    Text(
                        label,
                        fontSize = 9.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        color = Palette.TextDim,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Gradyan kenarlıklı, chip'li özet kartı (ör. "Ona taktığım takılar"). */
@Composable
fun ChipCard(title: String, values: Map<Asset, Double>, accent: Color, border: Brush, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Palette.Surface,
        border = BorderStroke(1.5.dp, border),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            SectionHeader(title, accent = accent)
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                values.forEach { (a, v) -> AmountChip(a, v, big = true) }
            }
        }
    }
}
