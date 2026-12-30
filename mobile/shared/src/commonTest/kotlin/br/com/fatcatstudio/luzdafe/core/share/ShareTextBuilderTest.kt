package br.com.fatcatstudio.luzdafe.core.share

import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.Passage
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.PassageReference
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShareTextBuilderTest {

    private val copy = ShareCopy(invite = "Compartilhe esta oração com alguém.", downloadLabel = "Baixe o aplicativo:")
    private val builder = ShareTextBuilder(applicationId = "com.example.app", maxBodyLength = 40)
    private val prayer = Prayer("p1", "Oração da manhã", "Senhor, obrigado.", PrayerCategory.MORNING)

    @Test
    fun prayerShareContainsTitleBodyInviteAndStoreLink() {
        val text = builder.forPrayer(prayer, copy)

        assertEquals(
            """
            Oração da manhã

            Senhor, obrigado.

            🙏 Compartilhe esta oração com alguém.

            Baixe o aplicativo:
            https://play.google.com/store/apps/details?id=com.example.app&referrer=utm_source%3Dshare%26utm_medium%3Dapp%26utm_campaign%3Dprayer
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun dailyWordShareIncludesReferenceWithTranslationCodeForAttribution() {
        val dailyWord = DailyWord(
            id = "dw",
            date = LocalDate(2026, 10, 21),
            title = "Não temas",
            passage = Passage(PassageReference("Isaías", 41, 10), "Não temas, porque eu estou contigo.", "BLIVRE"),
            reflection = "…",
            prayer = prayer,
        )

        val text = builder.forDailyWord(dailyWord, copy)

        assertTrue(text.startsWith("“Não temas, porque eu estou contigo.”\nIsaías 41:10 (BLIVRE)"))
        assertTrue(text.endsWith("utm_campaign%3Ddaily_word"))
    }

    @Test
    fun imageCaptionCarriesReferenceAndLinkButNotTheVerseAlreadyInTheImage() {
        val dailyWord = DailyWord(
            id = "dw",
            date = LocalDate(2026, 10, 21),
            title = "Não temas",
            passage = Passage(PassageReference("Isaías", 41, 10), "Não temas, porque eu estou contigo.", "BLIVRE"),
            reflection = "…",
            prayer = prayer,
        )

        val text = builder.forDailyWordImage(dailyWord, copy)

        assertEquals(
            """
            Isaías 41:10 (BLIVRE)

            🙏 Compartilhe esta oração com alguém.

            Baixe o aplicativo:
            https://play.google.com/store/apps/details?id=com.example.app&referrer=utm_source%3Dshare%26utm_medium%3Dapp%26utm_campaign%3Ddaily_word_image
            """.trimIndent(),
            text,
        )
    }

    @Test
    fun longBodyIsTruncatedWithEllipsisButKeepsLink() {
        val long = prayer.copy(body = "a".repeat(100))

        val text = builder.forPrayer(long, copy)

        assertTrue(text.contains("a".repeat(40) + "…"))
        assertFalse(text.contains("a".repeat(41)))
        assertTrue(text.contains("play.google.com"))
    }
}
