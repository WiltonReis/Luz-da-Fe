package com.palavradodia.prototype

import com.palavradodia.feature.dailyword.data.DailyWordRepository
import com.palavradodia.feature.dailyword.domain.DailyWord
import com.palavradodia.feature.prayer.data.PrayerRepository
import com.palavradodia.feature.prayer.domain.Prayer
import com.palavradodia.feature.prayer.domain.PrayerCategory
import com.palavradodia.feature.prayer.domain.PrayerCollection
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate

class SamplePrayerRepository(private val latencyMillis: Long = 0) : PrayerRepository {

    override suspend fun getPrayers(collection: PrayerCollection, category: PrayerCategory?): List<Prayer> {
        delay(latencyMillis)
        return SampleContent.prayers.filter {
            it.collection == collection && (category == null || it.category == category)
        }
    }

    override suspend fun getPrayer(id: String): Prayer? = SampleContent.prayers.firstOrNull { it.id == id }
}

/** Cada data mapeia sempre para a mesma entrada da semana de exemplo. */
class SampleDailyWordRepository(private val latencyMillis: Long = 0) : DailyWordRepository {

    override suspend fun getDailyWord(date: LocalDate): DailyWord {
        delay(latencyMillis)
        val seeds = SampleContent.dailyWordSeeds
        val seed = seeds[date.toEpochDays().mod(seeds.size.toLong()).toInt()]
        val prayer = SampleContent.prayers.first { it.id == seed.prayerId }
        return DailyWord(
            id = "dw-$date",
            date = date,
            title = seed.title,
            passage = seed.passage,
            reflection = seed.reflection,
            prayer = prayer,
        )
    }
}
