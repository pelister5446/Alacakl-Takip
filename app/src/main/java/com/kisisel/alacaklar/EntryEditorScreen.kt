package com.kisisel.alacaklar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun fieldColors(accent: Color): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent,
    unfocusedBorderColor = Palette.Outline,
    focusedLabelColor = accent,
    unfocusedLabelColor = Palette.TextDim,
    cursorColor = accent,
    focusedContainerColor = Palette.Surface,
    unfocusedContainerColor = Palette.Surface,
)

@Composable
fun EntryEditorScreen(
    entryId: String?,
    presetPersonId: String?,
    presetKind: EntryKind,
    onDone: () -> Unit,
) {
    val existing = remember { Store.entry(entryId) }
    var kind by remember { mutableStateOf(existing?.kind ?: presetKind) }
    var name by remember { mutableStateOf(Store.person(existing?.personId ?: presetPersonId)?.name ?: "") }
    var asset by remember {
        mutableStateOf(existing?.asset ?: if (presetKind == EntryKind.GIFT) Asset.CEYREK else Asset.TRY)
    }
    var amountText by remember { mutableStateOf(existing?.let { Money.plain(it.amount) } ?: "") }
    var date by remember { mutableLongStateOf(existing?.date ?: Dates.today()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var event by remember { mutableStateOf(existing?.event ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var pickerOpen by remember { mutableStateOf(false) }
    var deleteOpen by remember { mutableStateOf(false) }

    val accent = kind.color()
    val onAccent = kind.onColor()

    fun save() {
        if (name.isBlank()) {
            error = "Kişinin adını yaz"
            return
        }
        val amount = Money.parse(amountText)
        if (amount == null || amount <= 0.0) {
            error = "Geçerli bir miktar yaz (ör. 1500 ya da 2,5)"
            return
        }
        val person = Store.findOrCreatePerson(name)
        Store.upsertEntry(
            Entry(
                id = existing?.id ?: Store.newId(),
                personId = person.id,
                kind = kind,
                asset = asset,
                amount = amount,
                date = date,
                note = note.trim(),
                event = if (kind == EntryKind.GIFT) event.trim() else "",
            ),
        )
        onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        // ---------- Üst bölüm: tür seçimi + büyük miktar ----------
        Hero(kind.brush()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDone) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = onAccent)
                }
                Text(
                    if (existing == null) "Yeni kayıt" else "Kaydı düzenle",
                    style = MaterialTheme.typography.titleLarge,
                    color = onAccent,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.padding(end = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EntryKind.entries.forEach { k ->
                    KindTile(k, selected = kind == k, onAccent = onAccent, modifier = Modifier.weight(1f)) { kind = k }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                asset.amountLabel.uppercase(TR),
                style = MaterialTheme.typography.labelSmall,
                color = onAccent.copy(alpha = 0.7f),
            )
            Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        error = null
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.displaySmall.copy(color = onAccent),
                    cursorBrush = SolidColor(onAccent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box {
                            if (amountText.isEmpty()) {
                                Text("0", style = MaterialTheme.typography.displaySmall, color = onAccent.copy(alpha = 0.35f))
                            }
                            inner()
                        }
                    },
                )
                Spacer(Modifier.width(8.dp))
                AssetBadge(asset, 40.dp, ring = Color.White)
            }
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .padding(end = 8.dp)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(onAccent.copy(alpha = 0.35f)),
            )
        }

        // ---------- Alanlar ----------
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionHeader("Kişi", accent = accent)
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    error = null
                },
                placeholder = { Text("Adı soyadı") },
                singleLine = true,
                leadingIcon = {
                    if (name.isNotBlank()) Avatar(name, 30.dp)
                    else Icon(Icons.Default.Person, contentDescription = null, tint = Palette.TextDim)
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = fieldColors(accent),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            val query = name.trim()
            val suggestions = Store.people
                .filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
                .filterNot { it.name.equals(query, ignoreCase = true) }
                .sortedWith(compareBy<Person, String>(Store.collator) { it.name })
                .take(8)
            if (suggestions.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestions.forEach { p -> PersonChip(p.name) { name = p.name } }
                }
            }

            SectionHeader("Cinsi", accent = accent)
            FlowRow(
                maxItemsInEachRow = 3,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Asset.entries.forEach { a ->
                    AssetTile(a, selected = asset == a, modifier = Modifier.weight(1f)) { asset = a }
                }
            }

            SectionHeader("Tarih", accent = accent)
            Surface(
                onClick = { pickerOpen = true },
                shape = RoundedCornerShape(18.dp),
                color = Palette.Surface,
                border = BorderStroke(1.dp, Palette.Outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = accent)
                    Spacer(Modifier.width(12.dp))
                    Text(Dates.format(date), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("Değiştir", style = MaterialTheme.typography.labelLarge, color = accent)
                }
            }

            if (kind == EntryKind.GIFT) {
                SectionHeader("Etkinlik", accent = accent)
                OutlinedTextField(
                    value = event,
                    onValueChange = { event = it },
                    placeholder = { Text("ör. Ahmet'in düğünü") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = fieldColors(accent),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                val eventSuggestions = Store.events()
                    .filter { event.isBlank() || it.contains(event.trim(), ignoreCase = true) }
                    .filterNot { it.equals(event.trim(), ignoreCase = true) }
                    .take(6)
                if (eventSuggestions.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        eventSuggestions.forEach { ev ->
                            Text(
                                ev,
                                style = MaterialTheme.typography.labelLarge,
                                color = Palette.Pink,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Palette.Pink.copy(alpha = 0.14f))
                                    .clickable { event = ev }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            SectionHeader("Not", accent = accent)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("İsteğe bağlı") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = fieldColors(accent),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            error?.let {
                Text(
                    it,
                    color = Palette.Red,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.Red.copy(alpha = 0.14f))
                        .padding(12.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(kind.brush())
                    .clickable { save() },
                contentAlignment = Alignment.Center,
            ) {
                Text("Kaydet", style = MaterialTheme.typography.titleMedium, color = onAccent)
            }

            if (existing != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Palette.Red.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .clickable { deleteOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Bu kaydı sil", style = MaterialTheme.typography.labelLarge, color = Palette.Red)
                }
            }
        }
    }

    if (pickerOpen) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(
            onDismissRequest = { pickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = it }
                    pickerOpen = false
                }) { Text("Tamam") }
            },
            dismissButton = { TextButton(onClick = { pickerOpen = false }) { Text("İptal") } },
        ) {
            DatePicker(state = state)
        }
    }

    if (deleteOpen && existing != null) {
        AlertDialog(
            onDismissRequest = { deleteOpen = false },
            title = { Text("Kaydı sil") },
            text = { Text("${Money.format(existing.amount, existing.asset)} tutarındaki bu kayıt silinecek.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteOpen = false
                    Store.deleteEntry(existing.id)
                    onDone()
                }) { Text("Sil", color = Palette.Red) }
            },
            dismissButton = { TextButton(onClick = { deleteOpen = false }) { Text("Vazgeç") } },
        )
    }
}

/** Hero içindeki tür seçici: seçili olan koyu zemin + renkli yazı, diğerleri yarı saydam. */
@Composable
private fun KindTile(kind: EntryKind, selected: Boolean, onAccent: Color, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) Palette.Bg else onAccent.copy(alpha = 0.12f))
            .border(1.dp, if (selected) Palette.Bg else onAccent.copy(alpha = 0.25f), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            kind.icon(),
            contentDescription = null,
            tint = if (selected) kind.color() else onAccent,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            kind.shortLabel(),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) kind.color() else onAccent,
        )
    }
}

@Composable
private fun AssetTile(asset: Asset, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = asset.color()
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .heightIn(min = 92.dp)
            .clip(shape)
            .background(if (selected) c.copy(alpha = 0.18f) else Palette.Surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) c else Palette.Outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AssetBadge(asset, 34.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            asset.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) c else Palette.Text,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun PersonChip(name: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Palette.SurfaceHigh)
            .clickable(onClick = onClick)
            .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(name, 26.dp)
        Spacer(Modifier.width(8.dp))
        Text(name, style = MaterialTheme.typography.labelLarge)
    }
}
