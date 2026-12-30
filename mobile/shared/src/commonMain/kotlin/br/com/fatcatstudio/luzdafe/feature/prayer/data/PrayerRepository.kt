package br.com.fatcatstudio.luzdafe.feature.prayer.data

import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCollection

/** Hoje: dados de exemplo (protótipo). Depois: API `/api/v1/prayers` com cache local. */
interface PrayerRepository {
    suspend fun getPrayers(collection: PrayerCollection, category: PrayerCategory? = null): List<Prayer>
    suspend fun getPrayer(id: String): Prayer?
}
