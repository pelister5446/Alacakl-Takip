package com.kisisel.alacaklar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * Tutarların altına çizgiyle ayrılmış "TOPLAM (TL KARŞILIĞI)" satırı.
 * Sadece TL dışında bir cins varsa gösterilir (yalnız TL varsa toplam zaten odur).
 */
@Composable
fun TryTotalBlock(values: Map<Asset, Double>, textColor: Color, onEditRates: () -> Unit) {
    if (values.keys.none { it != Asset.TRY }) return
    val t = Store.toTry(values)
    Spacer(Modifier.height(14.dp))
    Spacer(
        Modifier
            .padding(end = 8.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(textColor.copy(alpha = 0.3f)),
    )
    Spacer(Modifier.height(12.dp))
    Text("TOPLAM (TL KARŞILIĞI)", style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.7f))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        AssetBadge(Asset.TRY, 38.dp, ring = Color.White)
        Spacer(Modifier.width(12.dp))
        Text(Money.format(t.total, Asset.TRY), style = MaterialTheme.typography.headlineLarge, color = textColor)
    }
    val used = values.keys.filter { it != Asset.TRY && it !in t.missing }
    val info = buildList {
        if (used.isNotEmpty()) add(used.joinToString(" · ") { "1 ${it.suffix} = ${Money.format(Store.rateOf(it)!!, Asset.TRY)}" })
        if (t.missing.isNotEmpty()) add("${t.missing.joinToString(", ") { it.label }} hariç (kur girilmemiş)")
    }.joinToString("\n")
    Text(
        "$info  ·  Kurları düzenle",
        style = MaterialTheme.typography.bodySmall,
        color = textColor.copy(alpha = 0.8f),
        modifier = Modifier
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onEditRates)
            .padding(vertical = 4.dp),
    )
}

/** 1 birimin kaç TL olduğunu elle girmek için pencere. Boş bırakılan cins toplama katılmaz. */
@Composable
fun RatesDialog(onDismiss: () -> Unit) {
    val texts = remember {
        mutableStateMapOf<Asset, String>().apply {
            Asset.entries.filter { it != Asset.TRY }.forEach { a ->
                put(a, Store.rates[a]?.let { Money.plain(it) } ?: "")
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kurlar") },
        text = {
            Column(
                Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "1 birimin kaç TL ettiğini yaz. Boş bıraktığın cins TL toplamına katılmaz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextDim,
                )
                Asset.entries.filter { it != Asset.TRY }.forEach { a ->
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AssetBadge(a, 30.dp)
                        Spacer(Modifier.width(10.dp))
                        OutlinedTextField(
                            value = texts[a] ?: "",
                            onValueChange = { texts[a] = it },
                            label = { Text("1 ${a.label}") },
                            suffix = { Text("₺") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = fieldColors(a.color()),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = texts.mapNotNull { (a, t) -> Money.parse(t)?.takeIf { it > 0 }?.let { a to it } }.toMap()
                Store.updateRates(parsed)
                onDismiss()
            }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
