package com.kisisel.alacaklar

/** Borcun / takının cinsi. */
enum class Asset(val label: String, val suffix: String, val amountLabel: String) {
    TRY("TL", "₺", "Tutar"),
    USD("Dolar", "$", "Tutar"),
    EUR("Euro", "€", "Tutar"),
    GRAM("Gram altın", "gr altın", "Gram"),
    CEYREK("Çeyrek", "çeyrek", "Adet"),
    YARIM("Yarım", "yarım", "Adet"),
    TAM("Tam", "tam", "Adet"),
    CUMHURIYET("Cumhuriyet", "cumhuriyet", "Adet"),
    BILEZIK("Bilezik (22 ayar)", "gr bilezik", "Gram"),
}

enum class EntryKind(val label: String) {
    LOAN("Borç verdim"),
    PAYMENT("Ödeme aldım"),
    GIFT("Takı taktım"),
}

data class Person(
    val id: String,
    val name: String,
    val createdAt: Long,
)

data class Entry(
    val id: String,
    val personId: String,
    val kind: EntryKind,
    val asset: Asset,
    val amount: Double,
    /** Günün UTC gece yarısı (ms). */
    val date: Long,
    val note: String,
    /** Sadece takılar için: "Ahmet'in düğünü" gibi. */
    val event: String,
)

data class PaymentStats(
    val count: Int,
    val lastDate: Long?,
    val daysSinceLast: Long?,
    val averageIntervalDays: Double?,
) {
    /** Son ödemenin üzerinden ortalama aralığın 1,5 katından fazla zaman geçtiyse. */
    val isLate: Boolean
        get() = daysSinceLast != null && averageIntervalDays != null &&
            averageIntervalDays >= 1.0 && daysSinceLast > averageIntervalDays * 1.5
}

data class TryTotal(val total: Double, val missing: List<Asset>)
