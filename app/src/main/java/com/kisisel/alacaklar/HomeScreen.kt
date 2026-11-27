package com.kisisel.alacaklar

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    tab: Int,
    onTab: (Int) -> Unit,
    onOpenPerson: (String) -> Unit,
    onNewEntry: (EntryKind) -> Unit,
    onEditEntry: (String) -> Unit,
) {
    val context = LocalContext.current
    var confirmImport by remember { mutableStateOf(false) }
    var ratesOpen by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use {
                    it.write(Store.exportJson().toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            Toast.makeText(context, if (ok) "Yedek kaydedildi" else "Yedek kaydedilemedi", Toast.LENGTH_SHORT).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val ok = runCatching {
                val text = context.contentResolver.openInputStream(uri)!!
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
                Store.importJson(text)
            }.isSuccess
            Toast.makeText(
                context,
                if (ok) "Yedek geri yüklendi" else "Bu dosya okunamadı, hiçbir şey değişmedi",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    val menu: @Composable (Color) -> Unit = { tint ->
        var open by remember { mutableStateOf(false) }
        Box {
            IconButton(onClick = { open = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menü", tint = tint)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                DropdownMenuItem(
                    text = { Text("Kurlar (TL karşılığı)") },
                    onClick = {
                        open = false
                        ratesOpen = true
                    },
                )
                DropdownMenuItem(
                    text = { Text("Yedeği dışa aktar") },
                    onClick = {
                        open = false
                        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        exportLauncher.launch("alacaklar-yedek-$day.json")
                    },
                )
                DropdownMenuItem(
                    text = { Text("Yedekten geri yükle") },
                    onClick = {
                        open = false
                        confirmImport = true
                    },
                )
            }
        }
    }

    val accent = if (tab == 0) Palette.Gold else Palette.Pink
    Scaffold(
        containerColor = Palette.Bg,
        bottomBar = {
            NavigationBar(containerColor = Palette.Surface, tonalElevation = 0.dp) {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { onTab(0) },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Alacaklar") },
                    colors = navColors(Palette.Gold, Palette.Ink),
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { onTab(1) },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("Takılar") },
                    colors = navColors(Palette.Pink, Color.White),
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNewEntry(if (tab == 0) EntryKind.LOAN else EntryKind.GIFT) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(if (tab == 0) "Kayıt ekle" else "Takı ekle", style = MaterialTheme.typography.labelLarge) },
                containerColor = accent,
                contentColor = if (tab == 0) Palette.Ink else Color.White,
                shape = RoundedCornerShape(20.dp),
            )
        },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(bottom = padding.calculateBottomPadding())
        val editRates = { ratesOpen = true }
        if (tab == 0) DebtsTab(modifier, onOpenPerson, menu, editRates) else GiftsTab(modifier, onEditEntry, menu, editRates)
    }

    if (ratesOpen) RatesDialog(onDismiss = { ratesOpen = false })

    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            title = { Text("Yedekten geri yükle") },
            text = { Text("Şu anki tüm kayıtlar, seçeceğin yedek dosyasındakilerle değiştirilecek.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmImport = false
                    importLauncher.launch(arrayOf("*/*"))
                }) { Text("Dosya seç") }
            },
            dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("Vazgeç") } },
        )
    }
}

@Composable
private fun navColors(accent: Color, onAccent: Color) = NavigationBarItemDefaults.colors(
    selectedIconColor = onAccent,
    selectedTextColor = accent,
    indicatorColor = accent,
    unselectedIconColor = Palette.TextDim,
    unselectedTextColor = Palette.TextDim,
)

private data class PersonRow(
    val person: Person,
    val owed: Map<Asset, Double>,
    val stats: PaymentStats,
) {
    val late: Boolean get() = owed.isNotEmpty() && stats.isLate
}

@Composable
private fun HeroTitle(title: String, color: Color, menu: @Composable (Color) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = color, modifier = Modifier.weight(1f))
        menu(color)
    }
}

@Composable
private fun HeroPill(text: String, color: Color) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

/** Hero içindeki büyük tutarlar: rozet + kocaman rakam. */
@Composable
private fun BigTotals(values: Map<Asset, Double>, textColor: Color, ring: Color, empty: String) {
    if (values.isEmpty()) {
        Text(empty, style = MaterialTheme.typography.titleLarge, color = textColor)
        return
    }
    values.forEach { (asset, v) ->
        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            AssetBadge(asset, 34.dp, ring = ring)
            Spacer(Modifier.width(12.dp))
            Text(Money.format(v, asset), style = MaterialTheme.typography.headlineMedium, color = textColor)
        }
    }
}

@Composable
private fun DebtsTab(modifier: Modifier, onOpenPerson: (String) -> Unit, menu: @Composable (Color) -> Unit, onEditRates: () -> Unit) {
    val people = Store.people
    val entries = Store.entries
    val total = remember(entries) { Store.balance(null).filterValues { it > 0 } }
    val rows = remember(people, entries) {
        people
            .map { p -> PersonRow(p, Store.balance(p.id).filterValues { it > 0 }, Store.paymentStats(p.id)) }
            .sortedWith(
                compareBy<PersonRow> { it.owed.isEmpty() }
                    .thenByDescending { it.late }
                    .thenBy(Store.collator) { it.person.name },
            )
    }
    val debtors = rows.count { it.owed.isNotEmpty() }
    val lateCount = rows.count { it.late }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Hero(Brushes.Gold) {
                HeroTitle("Alacaklarım", Palette.Ink, menu)
                Spacer(Modifier.height(14.dp))
                Text("TOPLAM ALACAĞIN", style = MaterialTheme.typography.labelSmall, color = Palette.Ink.copy(alpha = 0.65f))
                Spacer(Modifier.height(6.dp))
                BigTotals(total, Palette.Ink, Color.White, "Kimseden alacağın yok ✓")
                TryTotalBlock(total, Palette.Ink, onEditRates)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroPill("$debtors kişide alacak", Palette.Ink)
                    if (lateCount > 0) HeroPill("$lateCount kişi gecikti", Color(0xFF8A1030))
                }
            }
        }

        item {
            SectionHeader("Kişiler", accent = Palette.Gold, modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 2.dp))
        }

        if (rows.isEmpty()) {
            item {
                EmptyState(
                    "Henüz kimse yok",
                    "Sağ alttaki \"Kayıt ekle\" butonuyla ilk borcu gir.",
                    Palette.Gold,
                )
            }
        }

        items(rows, key = { it.person.id }) { row ->
            PersonCard(row, onClick = { onOpenPerson(row.person.id) })
        }
    }
}

@Composable
private fun PersonCard(row: PersonRow, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Palette.Surface,
        border = BorderStroke(
            if (row.late) 1.5.dp else 1.dp,
            if (row.late) Palette.Red.copy(alpha = 0.6f) else Palette.Outline.copy(alpha = 0.7f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Avatar(row.person.name, 50.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.person.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    when {
                        row.owed.isEmpty() -> StatusPill("Kapandı", Palette.Mint)
                        row.late -> StatusPill("Gecikti", Palette.Red)
                        row.stats.count == 0 -> StatusPill("Ödemedi", Palette.Gold)
                        else -> StatusPill("Ödüyor", Palette.Mint)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (row.owed.isEmpty()) {
                    Text("Borcu yok", style = MaterialTheme.typography.bodyMedium, color = Palette.TextDim)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.owed.forEach { (a, v) -> AmountChip(a, v) }
                    }
                    if (row.owed.keys.any { it != Asset.TRY }) {
                        val t = Store.toTry(row.owed)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Toplam ${Money.format(t.total, Asset.TRY)}" + if (t.missing.isNotEmpty()) " + kuru girilmeyenler" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.Text,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (row.stats.count == 0) "Henüz ödeme yapmadı"
                    else "Son ödeme ${Dates.relative(row.stats.daysSinceLast!!)} · ${row.stats.count} ödeme",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (row.late) Palette.Red else Palette.TextDim,
                )
            }
        }
    }
}

@Composable
private fun GiftsTab(modifier: Modifier, onEditEntry: (String) -> Unit, menu: @Composable (Color) -> Unit, onEditRates: () -> Unit) {
    val people = Store.people
    val entries = Store.entries
    val total = remember(entries) { Store.gifts(null) }
    val gifts = remember(entries) { entries.filter { it.kind == EntryKind.GIFT }.sortedByDescending { it.date } }
    val groups = remember(gifts) { gifts.groupBy { it.event.trim().ifBlank { "Etkinlik belirtilmemiş" } } }
    val names = remember(people) { people.associate { it.id to it.name } }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Hero(Brushes.Gift) {
                HeroTitle("Takılarım", Color.White, menu)
                Spacer(Modifier.height(14.dp))
                Text("TOPLAM TAKTIĞIM", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
                Spacer(Modifier.height(6.dp))
                BigTotals(total, Color.White, Color.White, "Henüz takı kaydı yok")
                TryTotalBlock(total, Color.White, onEditRates)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroPill("${groups.size} etkinlik", Color.White)
                    HeroPill("${gifts.size} takı", Color.White)
                }
            }
        }

        if (gifts.isEmpty()) {
            item {
                EmptyState(
                    "Takı kaydı yok",
                    "Düğünlerde taktığın takıları \"Takı ekle\" ile kaydedebilirsin.",
                    Palette.Pink,
                )
            }
        }

        groups.forEach { (event, list) ->
            item(key = "baslik_$event") {
                SectionHeader(event, accent = Palette.Pink, modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 2.dp))
            }
            items(list, key = { it.id }) { e ->
                val name = names[e.personId] ?: "?"
                Box(Modifier.padding(horizontal = 16.dp)) {
                    EntryRow(
                        entry = e,
                        title = name,
                        subtitle = listOf(Dates.format(e.date), e.note).filter { it.isNotBlank() }.joinToString(" · "),
                        avatarName = name,
                        onClick = { onEditEntry(e.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
            Spacer(Modifier.height(6.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = Palette.TextDim)
        }
    }
}
