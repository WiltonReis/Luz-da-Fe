package br.com.fatcatstudio.luzdafe.prototype

import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.Passage
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.PassageReference
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer

/**
 * Conteúdo de EXEMPLO do protótipo. Será substituído pela API do backend.
 *
 * Trechos bíblicos: Bíblia Livre (BLIVRE), © 2018 Diego Santos, Mario Sérgio e Marco Teles,
 * licença CC BY 4.0 Brasil — texto sem alterações, obtido de https://ebible.org/porbr2018/ em 2026-10-21.
 * Reflexões: texto autoral escrito para o protótipo (D-006 ainda define o conteúdo real). Orações: ver SamplePrayers.kt.
 */
internal object SampleContent {

    const val TRANSLATION_CODE = "BLIVRE"

    val prayers: List<Prayer> = samplePrayers

    /** Uma semana de Palavras do Dia; a data define qual entrada aparece (ver SampleDailyWordRepository). */
    val dailyWordSeeds: List<DailyWordSeed> = listOf(
        DailyWordSeed(
            title = "O Senhor é o meu pastor",
            passage = blivre(
                PassageReference("Salmos", 23, 1, 4),
                "O SENHOR é meu pastor, nada me faltará. Ele me faz deitar em pastos verdes, e me leva a " +
                    "águas quietas. Ele restaura minha alma, e me guia pelos caminhos da justiça por seu nome. " +
                    "Ainda que eu venha a andar pelo vale da sombra da morte, não temerei mal algum, porque tu " +
                    "estás comigo; tua vara e teu cajado me consolam.",
            ),
            reflection = "O salmista não promete uma vida sem vales escuros, mas uma companhia constante dentro " +
                "deles. Hoje, em vez de pedir que todo problema desapareça, experimente reconhecer quem caminha " +
                "ao seu lado. O cuidado de Deus aparece nos detalhes: no descanso, no alimento, no rumo certo.",
            prayerId = "p-protection-1",
        ),
        DailyWordSeed(
            title = "Não andem ansiosos",
            passage = blivre(
                PassageReference("Filipenses", 4, 6, 7),
                "Não estejais ansiosos por coisa alguma; mas em tudo, por meio de orações e súplicas com " +
                    "ações de gratidão, sejam os vossos pedidos conhecidos por Deus; e a paz de Deus, que excede " +
                    "todo entendimento, guardará os vossos corações e as vossas mentes em Cristo Jesus.",
            ),
            reflection = "Paulo não ignora as preocupações: ele mostra para onde levá-las. Oração com gratidão " +
                "muda o foco do problema para Aquele que cuida. Separe um minuto hoje para nomear suas " +
                "preocupações diante de Deus e agradecer por algo concreto.",
            prayerId = "p-peace-1",
        ),
        DailyWordSeed(
            title = "Descanso para a alma",
            passage = blivre(
                PassageReference("Mateus", 11, 28, 30),
                "Vinde a mim todos vós que estais cansados e sobrecarregados, e eu vos farei descansar. " +
                    "Tomai sobre vós o meu jugo e aprendei de mim, porque sou manso e humilde de coração; e " +
                    "encontrareis descanso para as vossas almas. Pois o meu jugo é suave, e minha carga é leve.",
            ),
            reflection = "O convite de Jesus é para quem está cansado — não para quem já tem tudo resolvido. " +
                "Descanso, aqui, é mais do que dormir: é aprender um jeito manso de viver. Que peso você " +
                "pode entregar hoje?",
            prayerId = "p-rest-1",
        ),
        DailyWordSeed(
            title = "Não temas",
            passage = blivre(
                PassageReference("Isaías", 41, 10),
                "Não temas, porque eu estou contigo; não te assombres, porque eu sou teu Deus. Eu te fortaleço, " +
                    "te ajudo, e te sustento com a minha mão direita de justiça.",
            ),
            reflection = "Três verbos sustentam esta promessa: fortalecer, ajudar, sustentar. O medo diminui " +
                "quando lembramos quem está conosco. Leve este versículo com você para o momento mais " +
                "difícil do seu dia.",
            prayerId = "p-strength-1",
        ),
        DailyWordSeed(
            title = "Esforça-te e tem bom ânimo",
            passage = blivre(
                PassageReference("Josué", 1, 9),
                "Olha que te mando que te esforces e sejas valente: não temas nem desmaies, porque o SENHOR " +
                    "teu Deus será contigo onde quer que fores.",
            ),
            reflection = "Josué recebeu uma missão maior do que suas forças. A coragem pedida não nasce da " +
                "autoconfiança, mas da presença de Deus \"onde quer que fores\". Onde você precisa de " +
                "coragem hoje?",
            prayerId = "p-morning-1",
        ),
        DailyWordSeed(
            title = "Misericórdias que se renovam",
            passage = blivre(
                PassageReference("Lamentações", 3, 22, 23),
                "É pelas bondades do SENHOR que não somos consumidos, porque suas misericórdias não têm fim. " +
                    "Elas são novas a cada manhã; grande é a tua fidelidade.",
            ),
            reflection = "Este texto foi escrito em meio a uma grande tragédia. Mesmo assim, o autor encontra " +
                "motivo de esperança: cada manhã traz misericórdia nova. Ontem não define o seu hoje.",
            prayerId = "p-gratitude-1",
        ),
        DailyWordSeed(
            title = "Tudo coopera para o bem",
            passage = blivre(
                PassageReference("Romanos", 8, 28),
                "E sabemos que todas as coisas juntamente contribuem para o bem daqueles que amam a Deus, dos " +
                    "que são chamados segundo o seu propósito.",
            ),
            reflection = "Nem tudo o que acontece é bom, mas Deus é capaz de tecer o bem a partir de todas as " +
                "coisas. Confiar nisso não elimina a dor, mas dá sentido à espera.",
            prayerId = "p-family-1",
        ),
    )

    private fun blivre(reference: PassageReference, text: String) = Passage(reference, text, TRANSLATION_CODE)
}

internal data class DailyWordSeed(
    val title: String,
    val passage: Passage,
    val reflection: String,
    val prayerId: String,
)
