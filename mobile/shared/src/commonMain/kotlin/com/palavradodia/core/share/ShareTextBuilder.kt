package com.palavradodia.core.share

import com.palavradodia.feature.dailyword.domain.DailyWord
import com.palavradodia.feature.dailyword.domain.Passage
import com.palavradodia.feature.prayer.domain.Prayer

/** Textos de convite (vêm dos recursos pt-BR da UI). */
data class ShareCopy(
    val invite: String,
    val downloadLabel: String,
)

/**
 * Monta o texto compartilhado (docs/sharing.md): conteúdo, referência com sigla da tradução (atribuição),
 * convite e link. Nenhum dado do usuário entra no texto ou no link.
 */
class ShareTextBuilder(
    private val applicationId: String,
    private val maxBodyLength: Int = 1_200,
) {

    fun forPrayer(prayer: Prayer, copy: ShareCopy): String = compose(
        body = "${prayer.title}\n\n${prayer.body.truncated()}",
        passage = null,
        copy = copy,
        campaign = "prayer",
    )

    fun forDailyWord(dailyWord: DailyWord, copy: ShareCopy): String = compose(
        body = "“${dailyWord.passage.text.truncated()}”",
        passage = dailyWord.passage,
        copy = copy,
        campaign = "daily_word",
    )

    fun storeLink(campaign: String): String =
        "https://play.google.com/store/apps/details?id=$applicationId" +
            "&referrer=utm_source%3Dshare%26utm_medium%3Dapp%26utm_campaign%3D$campaign"

    private fun compose(body: String, passage: Passage?, copy: ShareCopy, campaign: String): String = buildString {
        append(body)
        if (passage != null) {
            append("\n")
            append(passage.reference.label)
            append(" (")
            append(passage.translationCode)
            append(")")
        }
        append("\n\n🙏 ")
        append(copy.invite)
        append("\n\n")
        append(copy.downloadLabel)
        append("\n")
        append(storeLink(campaign))
    }

    private fun String.truncated(): String =
        if (length <= maxBodyLength) this else take(maxBodyLength).trimEnd() + "…"
}
