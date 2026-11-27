package com.kisisel.alacaklar

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.Collator
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

/**
 * Tüm veriler telefonun içinde tek bir JSON dosyasında tutulur.
 * İnternet kullanılmaz.
 */
object Store {
    private var file: File? = null

    var people by mutableStateOf<List<Person>>(emptyList())
        private set
    var entries by mutableStateOf<List<Entry>>(emptyList())
        private set

    /** 1 birim = kaç TL. Girilmemiş cinsler toplamın dışında kalır. */
    val defaultRates: Map<Asset, Double> = mapOf(Asset.USD to 50.67, Asset.EUR to 55.79)
    var rates by mutableStateOf(defaultRates)
        private set

    val collator: Collator = Collator.getInstance(Locale.forLanguageTag("tr-TR"))

    fun init(context: Context) {
        if (file != null) return
        val f = File(context.filesDir, "alacaklar.json")
        file = f
        if (!f.exists()) return
        runCatching { parse(f.readText()) }
            .onSuccess { d ->
                people = d.people
                entries = d.entries
                rates = d.rates
            }
            .onFailure {
                // Dosya bozulduysa üzerine yazmadan önce bir kopyasını sakla.
                runCatching {
                    f.copyTo(File(f.parentFile, "alacaklar-bozuk-${System.currentTimeMillis()}.json"), overwrite = true)
                }
            }
    }

    fun newId(): String = UUID.randomUUID().toString()

    fun person(id: String?): Person? = people.firstOrNull { it.id == id }
    fun entry(id: String?): Entry? = entries.firstOrNull { it.id == id }

    fun findOrCreatePerson(name: String): Person {
        val clean = name.trim()
        people.firstOrNull { it.name.trim().equals(clean, ignoreCase = true) }?.let { return it }
        val p = Person(newId(), clean, System.currentTimeMillis())
        people = people + p
        save()
        return p
    }

    fun renamePerson(id: String, name: String) {
        people = people.map { if (it.id == id) it.copy(name = name.trim()) else it }
        save()
    }

    fun deletePerson(id: String) {
        people = people.filterNot { it.id == id }
        entries = entries.filterNot { it.personId == id }
        save()
    }

    fun upsertEntry(e: Entry) {
        entries = if (entries.any { it.id == e.id }) {
            entries.map { if (it.id == e.id) e else it }
        } else {
            entries + e
        }
        save()
    }

    fun deleteEntry(id: String) {
        entries = entries.filterNot { it.id == id }
        save()
    }

    fun entriesOf(personId: String): List<Entry> =
        entries.filter { it.personId == personId }.sortedByDescending { it.date }

    /** Kalan borç: verilen borçlar − alınan ödemeler (cins bazında). personId null ise herkes. */
    fun balance(personId: String? = null): Map<Asset, Double> = sumBy(personId) {
        when (it.kind) {
            EntryKind.LOAN -> it.amount
            EntryKind.PAYMENT -> -it.amount
            EntryKind.GIFT -> 0.0
        }
    }

    /** Taktığım takıların toplamı (borca dahil değil). */
    fun gifts(personId: String? = null): Map<Asset, Double> = sumBy(personId) {
        if (it.kind == EntryKind.GIFT) it.amount else 0.0
    }

    private fun sumBy(personId: String?, value: (Entry) -> Double): Map<Asset, Double> {
        val sums = DoubleArray(Asset.entries.size)
        for (e in entries) {
            if (personId == null || e.personId == personId) sums[e.asset.ordinal] += value(e)
        }
        return Asset.entries
            .filter { abs(sums[it.ordinal]) > 0.000001 }
            .associateWith { sums[it.ordinal] }
    }

    fun updateRates(newRates: Map<Asset, Double>) {
        rates = newRates.filterKeys { it != Asset.TRY }
        save()
    }

    fun rateOf(asset: Asset): Double? = if (asset == Asset.TRY) 1.0 else rates[asset]

    /** Cins cins tutarları TL'ye çevirip toplar; kuru olmayan cinsleri [TryTotal.missing] içinde döner. */
    fun toTry(values: Map<Asset, Double>): TryTotal {
        var total = 0.0
        val missing = mutableListOf<Asset>()
        for ((asset, v) in values) {
            val r = rateOf(asset)
            if (r == null) missing += asset else total += v * r
        }
        return TryTotal(total, missing)
    }

    fun paymentStats(personId: String): PaymentStats {
        val dates = entries
            .filter { it.personId == personId && it.kind == EntryKind.PAYMENT }
            .map { it.date }
            .sorted()
        if (dates.isEmpty()) return PaymentStats(0, null, null, null)
        val last = dates.last()
        val days = dates.distinct()
        val avg = if (days.size >= 2) {
            Dates.daysBetween(days.first(), days.last()).toDouble() / (days.size - 1)
        } else {
            null
        }
        return PaymentStats(dates.size, last, Dates.daysBetween(last, Dates.today()), avg)
    }

    /** Ay anahtarı → o ay yapılan ödeme sayısı. */
    fun paymentCountsByMonth(personId: String): Map<Int, Int> = entries
        .filter { it.personId == personId && it.kind == EntryKind.PAYMENT }
        .groupingBy { Dates.monthKey(it.date) }
        .eachCount()

    fun events(): List<String> = entries
        .filter { it.kind == EntryKind.GIFT && it.event.isNotBlank() }
        .sortedByDescending { it.date }
        .map { it.event.trim() }
        .distinct()

    // ---------- Kaydetme / yedek ----------

    fun exportJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        val pa = JSONArray()
        for (p in people) {
            pa.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("createdAt", p.createdAt),
            )
        }
        val ea = JSONArray()
        for (e in entries) {
            ea.put(
                JSONObject()
                    .put("id", e.id)
                    .put("personId", e.personId)
                    .put("kind", e.kind.name)
                    .put("asset", e.asset.name)
                    .put("amount", e.amount)
                    .put("date", e.date)
                    .put("note", e.note)
                    .put("event", e.event),
            )
        }
        val ra = JSONObject()
        for ((a, r) in rates) ra.put(a.name, r)
        root.put("rates", ra)
        root.put("people", pa)
        root.put("entries", ea)
        return root.toString(2)
    }

    /** Hatalı dosyada exception fırlatır; o durumda mevcut veriye dokunulmaz. */
    fun importJson(text: String) {
        val d = parse(text)
        people = d.people
        entries = d.entries
        rates = d.rates
        save()
    }

    private class Data(val people: List<Person>, val entries: List<Entry>, val rates: Map<Asset, Double>)

    private fun parse(text: String): Data {
        val root = JSONObject(text)
        val pa = root.getJSONArray("people")
        val ea = root.getJSONArray("entries")
        val p = (0 until pa.length()).map { i ->
            val o = pa.getJSONObject(i)
            Person(o.getString("id"), o.getString("name"), o.optLong("createdAt"))
        }
        val ids = p.map { it.id }.toSet()
        val e = (0 until ea.length()).map { i ->
            val o = ea.getJSONObject(i)
            Entry(
                id = o.getString("id"),
                personId = o.getString("personId"),
                kind = EntryKind.valueOf(o.getString("kind")),
                asset = Asset.valueOf(o.getString("asset")),
                amount = o.getDouble("amount"),
                date = o.getLong("date"),
                note = o.optString("note"),
                event = o.optString("event"),
            )
        }.filter { it.personId in ids }
        val ro = root.optJSONObject("rates")
        val r = if (ro == null) {
            defaultRates
        } else {
            Asset.entries
                .filter { it != Asset.TRY && ro.has(it.name) }
                .associateWith { ro.getDouble(it.name) }
        }
        return Data(p, e, r)
    }

    private fun save() {
        val f = file ?: return
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.writeText(exportJson())
        if (!tmp.renameTo(f)) {
            f.writeText(tmp.readText())
            tmp.delete()
        }
    }
}
