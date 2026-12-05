package app.kristallkammer.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow(
        prefs.getString(KEY_CURRENCY, null)?.takeIf { it in CURRENCIES } ?: DEFAULT_CURRENCY
    )
    val currency: StateFlow<String> = _currency

    fun setCurrency(code: String) {
        prefs.edit().putString(KEY_CURRENCY, code).apply()
        _currency.value = code
    }

    private val _lastBackup = MutableStateFlow(prefs.getLong(KEY_LAST_BACKUP, 0L).takeIf { it > 0 })
    /** Zeitpunkt der letzten erfolgreichen Sicherung (null = noch nie) */
    val lastBackup: StateFlow<Long?> = _lastBackup

    fun setLastBackup(millis: Long) {
        prefs.edit().putLong(KEY_LAST_BACKUP, millis).apply()
        _lastBackup.value = millis
    }

    companion object {
        private const val KEY_CURRENCY = "currency"
        private const val KEY_LAST_BACKUP = "last_backup"
        const val DEFAULT_CURRENCY = "CHF"
        val CURRENCIES = listOf("CHF", "EUR", "USD")
    }
}

object Format {
    private val locale: Locale get() = Locale.getDefault()

    fun money(value: Double?, currency: String): String {
        if (value == null) return "–"
        val nf = NumberFormat.getCurrencyInstance(locale)
        try {
            nf.currency = Currency.getInstance(currency)
        } catch (_: Exception) {
        }
        return nf.format(value)
    }

    fun number(value: Double?, maxDecimals: Int = 2): String {
        if (value == null) return "–"
        val nf = NumberFormat.getNumberInstance(locale)
        nf.maximumFractionDigits = maxDecimals
        nf.minimumFractionDigits = 0
        return nf.format(value)
    }

    /** Gewicht in Gramm, bei kleinen Steinen zusätzlich in Karat (1 ct = 0,2 g). */
    fun weight(grams: Double?): String {
        if (grams == null) return "–"
        return if (grams < 20) "${number(grams)} g  (${number(grams * 5, 1)} ct)"
        else if (grams >= 1000) "${number(grams / 1000, 2)} kg"
        else "${number(grams, 1)} g"
    }

    fun size(l: Double?, w: Double?, h: Double?): String? {
        val parts = listOfNotNull(l, w, h)
        if (parts.isEmpty()) return null
        return parts.joinToString(" × ") { number(it, 1) } + " mm"
    }

    fun inventory(nr: Int): String = "#" + nr.toString().padStart(4, '0')

    fun dateTime(millis: Long?): String {
        if (millis == null) return "–"
        val df = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT, locale)
        return df.format(java.util.Date(millis))
    }

    /** "heute", "gestern", "vor 5 Tagen" */
    fun ago(millis: Long): String {
        val zone = java.time.ZoneId.systemDefault()
        val then = java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        val days = java.time.temporal.ChronoUnit.DAYS.between(then, java.time.LocalDate.now(zone))
        return when {
            days <= 0 -> "heute"
            days == 1L -> "gestern"
            else -> "vor $days Tagen"
        }
    }

    fun date(millis: Long?): String {
        if (millis == null) return "–"
        val df = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM, locale)
        return df.format(java.util.Date(millis))
    }

    /** Akzeptiert "12,5" und "12.5". Leere Eingabe → null. */
    fun parseNumber(text: String): Double? {
        val t = text.trim().replace(" ", "")
        if (t.isEmpty()) return null
        // Tausenderpunkte ("1.250,50") behandeln: wenn Komma vorkommt, sind Punkte Tausendertrenner
        val normalized = if (t.contains(',')) t.replace(".", "").replace(',', '.') else t
        return normalized.toDoubleOrNull()?.takeIf { !it.isNaN() && !it.isInfinite() && it >= 0 }
    }

    /** Zahl für ein Eingabefeld (ohne Tausendertrenner, mit Dezimalkomma bei deutscher Sprache). */
    fun editable(value: Double?): String {
        if (value == null) return ""
        val s = if (value == Math.floor(value) && value < 1e12) value.toLong().toString()
        else java.math.BigDecimal(value).setScale(4, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        val sep = java.text.DecimalFormatSymbols.getInstance(locale).decimalSeparator
        return if (sep == ',') s.replace('.', ',') else s
    }
}
