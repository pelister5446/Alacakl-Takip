package com.kisisel.alacaklar

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

internal val TR: Locale = Locale.forLanguageTag("tr-TR")

/** Tarihler, günün UTC gece yarısı olarak saklanır (DatePicker ile uyumlu). */
object Dates {
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")
    private const val DAY = 86_400_000L

    fun today(): Long {
        val local = Calendar.getInstance()
        val c = Calendar.getInstance(utc)
        c.clear()
        c.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        return c.timeInMillis
    }

    fun daysBetween(from: Long, to: Long): Long = ((to - from).toDouble() / DAY).roundToLong()

    fun format(ms: Long): String =
        SimpleDateFormat("d MMMM yyyy", TR).apply { timeZone = utc }.format(Date(ms))

    /** "Kasım 2026" */
    fun monthTitle(ms: Long): String =
        SimpleDateFormat("LLLL yyyy", TR).apply { timeZone = utc }.format(Date(ms))

    fun monthKey(ms: Long): Int {
        val c = Calendar.getInstance(utc)
        c.timeInMillis = ms
        return c.get(Calendar.YEAR) * 12 + c.get(Calendar.MONTH)
    }

    /** Son [n] ay, eskiden yeniye: (ay anahtarı, kısa ay adı). */
    fun lastMonths(n: Int): List<Pair<Int, String>> {
        val fmt = SimpleDateFormat("MMM", TR).apply { timeZone = utc }
        val c = Calendar.getInstance(utc)
        c.timeInMillis = today()
        c.set(Calendar.DAY_OF_MONTH, 1)
        c.add(Calendar.MONTH, -(n - 1))
        return (0 until n).map {
            val item = monthKey(c.timeInMillis) to fmt.format(c.time).take(3)
            c.add(Calendar.MONTH, 1)
            item
        }
    }

    fun relative(days: Long): String = when {
        days < 0 -> "${-days} gün sonra"
        days == 0L -> "bugün"
        days == 1L -> "dün"
        days < 30 -> "$days gün önce"
        days < 365 -> "${days / 30} ay önce"
        else -> "${days / 365} yıl önce"
    }
}

object Money {
    fun format(value: Double, asset: Asset): String {
        val nf = NumberFormat.getNumberInstance(TR).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
        return "${nf.format(value)} ${asset.suffix}"
    }

    fun formatAll(values: Map<Asset, Double>): String =
        values.entries.joinToString(" · ") { format(it.value, it.key) }

    /** Düzenleme alanı için: "1500,5" gibi, binlik ayırıcı yok. */
    fun plain(value: Double): String {
        val nf = NumberFormat.getNumberInstance(TR).apply {
            isGroupingUsed = false
            maximumFractionDigits = 4
            minimumFractionDigits = 0
        }
        return nf.format(value)
    }

    /** "1.500,50", "1500,5", "1500.5", "1.500" hepsini anlar. */
    fun parse(input: String): Double? {
        var s = input.trim().replace(" ", "").replace(" ", "")
        if (s.isEmpty()) return null
        val hasDot = '.' in s
        val hasComma = ',' in s
        s = when {
            hasDot && hasComma ->
                if (s.lastIndexOf(',') > s.lastIndexOf('.')) s.replace(".", "").replace(',', '.')
                else s.replace(",", "")
            hasComma -> s.replace(',', '.')
            hasDot && Regex("""^\d{1,3}(\.\d{3})+$""").matches(s) -> s.replace(".", "")
            else -> s
        }
        return s.toDoubleOrNull()
    }
}
