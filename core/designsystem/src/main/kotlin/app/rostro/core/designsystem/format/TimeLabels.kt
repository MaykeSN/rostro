package app.rostro.core.designsystem.format

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeLabels {
    private val locale = Locale.forLanguageTag("pt-BR")

    fun clock(at: Long): String = SimpleDateFormat("HH:mm", locale).format(Date(at))

    fun date(at: Long): String = SimpleDateFormat("d 'de' MMM 'de' yyyy", locale).format(Date(at))

    fun day(at: Long, now: Long = System.currentTimeMillis()): String {
        val days = (startOfDay(now) - startOfDay(at)) / DAY_MS
        return when (days) {
            0L -> "Hoje"
            1L -> "Ontem"
            else -> SimpleDateFormat("EEEE, d 'de' MMMM", locale).format(Date(at)).replaceFirstChar { it.uppercase() }
        }
    }

    fun relative(at: Long, now: Long = System.currentTimeMillis()): String {
        val minutes = (now - at) / 60_000
        return when {
            minutes < 1 -> "agora"
            minutes < 60 -> "há $minutes min"
            startOfDay(at) == startOfDay(now) -> "hoje, ${clock(at)}"
            else -> "${day(at, now).lowercase(locale)}, ${clock(at)}"
        }
    }

    fun startOfDay(at: Long): Long = Calendar.getInstance().apply {
        timeInMillis = at
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private const val DAY_MS = 86_400_000L
}
