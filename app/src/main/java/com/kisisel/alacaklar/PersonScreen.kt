package com.kisisel.alacaklar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PersonScreen(
    personId: String,
    onBack: () -> Unit,
    onNewEntry: (EntryKind) -> Unit,
    onEditEntry: (String) -> Unit,
) {
    val person = Store.people.firstOrNull { it.id == personId }
    if (person == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val entries = Store.entries
    val history = remember(entries) { Store.entriesOf(personId) }
    val months = remember(history) { history.groupBy { Dates.monthTitle(it.date) } }
    val balance = remember(entries) { Store.balance(personId) }
    val gifts = remember(entries) { Store.gifts(personId) }
    val stats = remember(entries) { Store.paymentStats(personId) }
    val counts = remember(entries) { Store.paymentCountsByMonth(personId) }
    val hasDebt = balance.values.any { it > 0 }

    var renameOpen by remember { mutableStateOf(false) }
    var deleteOpen by remember { mutableStateOf(false) }
    var ratesOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Hero(heroBrushFor(person.name)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 0.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { renameOpen = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Adı düzenle", tint = Color.White)
                    }
                    IconButton(onClick = { deleteOpen = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Kişiyi sil", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(person.name, 68.dp, ring = Color.White.copy(alpha = 0.9f))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(person.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text(
                            when {
                                !hasDebt -> "Borcu kapandı"
                                stats.isLate -> "Ödemeleri gecikti"
                                stats.count == 0 -> "Henüz hiç ödemedi"
                                else -> "Düzenli ödüyor"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("KALAN BORCU", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                Spacer(Modifier.height(6.dp))
                if (balance.isEmpty()) {
                    Text("Borcu kalmadı ✓", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                } else {
                    balance.forEach { (asset, v) ->
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssetBadge(asset, 32.dp, ring = Color.White)
                            Spacer(Modifier.width(12.dp))
                            Text(Money.format(v, asset), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            if (v < 0) {
                                Spacer(Modifier.width(8.dp))
                                StatusPill("Fazla ödeme", Color.White)
                            }
                        }
                    }
                    TryTotalBlock(balance.filterValues { it > 0 }, Color.White) { ratesOpen = true }
                }
            }
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionTile(EntryKind.LOAN, "Borç ver", Modifier.weight(1f)) { onNewEntry(EntryKind.LOAN) }
                ActionTile(EntryKind.PAYMENT, "Ödeme al", Modifier.weight(1f)) { onNewEntry(EntryKind.PAYMENT) }
                ActionTile(EntryKind.GIFT, "Takı ekle", Modifier.weight(1f)) { onNewEntry(EntryKind.GIFT) }
            }
        }

        item { PaymentCard(stats, counts, hasDebt, Modifier.padding(horizontal = 16.dp)) }

        if (gifts.isNotEmpty()) {
            item {
                ChipCard(
                    "Ona taktığım takılar",
                    gifts,
                    accent = Palette.Pink,
                    border = Brushes.Gift,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        if (history.isEmpty()) {
            item {
                Text(
                    "Henüz kayıt yok",
                    color = Palette.TextDim,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
        }

        months.forEach { (month, list) ->
            item(key = "ay_$month") {
                SectionHeader(month, accent = Palette.Violet, modifier = Modifier.padding(start = 20.dp, top = 10.dp))
            }
            items(list, key = { it.id }) { e ->
                val title = if (e.kind == EntryKind.GIFT && e.event.isNotBlank()) "Takı · ${e.event}" else e.kind.label
                Box(Modifier.padding(horizontal = 16.dp)) {
                    EntryRow(
                        entry = e,
                        title = title,
                        subtitle = listOf(Dates.format(e.date), e.note).filter { it.isNotBlank() }.joinToString(" · "),
                        avatarName = null,
                        onClick = { onEditEntry(e.id) },
                    )
                }
            }
        }
    }

    if (ratesOpen) RatesDialog(onDismiss = { ratesOpen = false })

    if (renameOpen) {
        var text by remember { mutableStateOf(person.name) }
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text("Adı düzenle") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, colors = fieldColors(Palette.Gold)) },
            confirmButton = {
                TextButton(
                    enabled = text.isNotBlank(),
                    onClick = {
                        Store.renamePerson(personId, text)
                        renameOpen = false
                    },
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { renameOpen = false }) { Text("Vazgeç") } },
        )
    }

    if (deleteOpen) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text("Kişiyi sil") },
            text = { Text("${person.name} ve tüm kayıtları (borçlar, ödemeler, takılar) silinecek. Bu geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    Store.deletePerson(personId) // ekran kendiliğinden kapanır
                }) { Text("Sil", color = Palette.Red) }
            },
            dismissButton = { TextButton(onClick = { deleteOpen = false }) { Text("Vazgeç") } },
        )
    }
}

@Composable
private fun ActionTile(kind: EntryKind, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(kind.brush())
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(kind.icon(), contentDescription = null, tint = kind.onColor(), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = kind.onColor(), maxLines = 1)
    }
}
