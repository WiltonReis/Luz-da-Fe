package br.com.fatcatstudio.luzdafe.feature.prayer.domain

/** Orações ficam sempre disponíveis (acervo permanente, não diário). */
data class Prayer(
    val id: String,
    val title: String,
    val body: String,
    /** Momento/tema; `null` para orações tradicionais. */
    val category: PrayerCategory?,
    val collection: PrayerCollection = PrayerCollection.EVERYDAY,
    /** Origem exibida ao usuário (ex.: "Símbolo dos Apóstolos"); obrigatória nas tradicionais. */
    val source: String? = null,
)

enum class PrayerCollection {
    /** Orações autorais para cada momento do dia, organizadas por [PrayerCategory]. */
    EVERYDAY,

    /** Orações clássicas da tradição cristã (Pai Nosso, Ave-Maria, Credo…). */
    TRADITIONAL,
}

enum class PrayerCategory {
    MORNING,
    AFTERNOON,
    NIGHT,
    MEAL,
    GRATITUDE,
    PROTECTION,
    FAMILY,
    HEALING,
    PEACE,
}

private const val READING_WORDS_PER_MINUTE = 180

/** Tempo de leitura em minutos (arredonda para cima, mínimo 1). */
fun Prayer.readingMinutes(): Int {
    val words = body.split(Regex("\\s+")).count { it.isNotBlank() }
    return maxOf(1, (words + READING_WORDS_PER_MINUTE - 1) / READING_WORDS_PER_MINUTE)
}
