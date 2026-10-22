package com.palavradodia.feature.prayer.data

import com.palavradodia.feature.prayer.domain.Prayer
import com.palavradodia.feature.prayer.domain.PrayerCategory
import com.palavradodia.feature.prayer.domain.PrayerCollection

/** Hoje: dados de exemplo (protótipo). Depois: API `/api/v1/prayers` com cache local. */
interface PrayerRepository {
    suspend fun getPrayers(collection: PrayerCollection, category: PrayerCategory? = null): List<Prayer>
    suspend fun getPrayer(id: String): Prayer?
}
