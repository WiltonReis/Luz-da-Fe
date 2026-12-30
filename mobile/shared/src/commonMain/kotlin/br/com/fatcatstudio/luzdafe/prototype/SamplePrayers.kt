package br.com.fatcatstudio.luzdafe.prototype

import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.AFTERNOON
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.FAMILY
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.GRATITUDE
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.HEALING
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.MEAL
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.MORNING
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.NIGHT
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.PEACE
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory.PROTECTION
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCollection

/*
 * Orações de EXEMPLO do protótipo.
 * - "Para cada momento": texto autoral escrito para o protótipo (D-006 define o conteúdo real).
 * - "Tradicionais": versões populares no Brasil de orações da tradição cristã, conferidas em 2026-10-22 com o
 *   Compêndio do Catecismo (vatican.va, "Orações comuns") e fontes brasileiras. Antes do lançamento, confirmar
 *   redação e que não reproduzem tradução litúrgica protegida (D-022, docs/bible-content-licensing.md).
 *   Trechos bíblicos (Magnificat, Bênção de Arão): Bíblia Livre (BLIVRE), CC BY 4.0, sem alteração do texto
 *   (só omitidas as notas de rodapé da edição e a introdução narrativa de Lc 1,46).
 */

private fun everyday(id: String, category: PrayerCategory, title: String, body: String) =
    Prayer(id = id, title = title, body = body, category = category, collection = PrayerCollection.EVERYDAY)

private fun traditional(id: String, title: String, source: String, body: String) =
    Prayer(id = id, title = title, body = body, category = null, collection = PrayerCollection.TRADITIONAL, source = source)

internal val samplePrayers: List<Prayer> = listOf(
    // ---------- Manhã ----------
    everyday(
        "p-morning-2", MORNING, "Bom dia, Senhor",
        "Bom dia, Senhor. Obrigado por me acordar com vida. Caminha comigo hoje. Amém.",
    ),
    everyday(
        "p-morning-1", MORNING, "Oração para começar o dia",
        "Senhor, obrigado por este novo dia. Antes de qualquer tarefa, entrego a Ti meus planos, " +
            "minhas palavras e minhas atitudes. Que eu seja paciente com quem eu encontrar, " +
            "atento a quem precisar de ajuda e grato por cada pequena bênção. Guia meus passos hoje. Amém.",
    ),
    everyday(
        "p-morning-3", MORNING, "Consagração do dia",
        "Senhor Deus, no silêncio desta manhã eu me coloco diante de Ti. Consagro a Ti este dia que começa: " +
            "meu trabalho, meus estudos, minhas conversas e meus silêncios. Dá-me sabedoria para tomar boas " +
            "decisões e humildade para reconhecer quando eu errar. Que minhas palavras edifiquem e não firam; " +
            "que minhas mãos sirvam e não se fechem. Abençoa as pessoas que vou encontrar, especialmente as que " +
            "estão sofrendo sem que eu saiba. Se o dia for pesado, lembra-me de que não estou só. E quando a noite " +
            "chegar, que eu possa olhar para trás e ver as marcas do Teu cuidado. Em nome de Jesus, amém.",
    ),

    // ---------- Tarde ----------
    everyday(
        "p-afternoon-3", AFTERNOON, "Força para a tarde",
        "Senhor, o cansaço chegou, mas a Tua graça me basta. Sustenta-me até o fim deste dia. Amém.",
    ),
    everyday(
        "p-afternoon-1", AFTERNOON, "Pausa no meio do dia",
        "Senhor, no meio da correria eu paro por um instante. Renova minhas forças para o restante do dia. " +
            "Acalma minha mente, organiza minhas prioridades e me ajuda a terminar bem o que comecei. Amém.",
    ),
    everyday(
        "p-afternoon-2", AFTERNOON, "Oração pelo trabalho",
        "Pai, abençoa o trabalho das minhas mãos. Que eu faça cada tarefa com honestidade e dedicação, como quem " +
            "serve a Ti. Dá-me paciência com os colegas, criatividade diante dos problemas e coragem para recomeçar " +
            "quando algo der errado. Lembra-me de que meu valor não está apenas no que produzo, mas em ser Teu filho. " +
            "Provê o sustento da minha casa e abençoa também quem está sem trabalho hoje. Amém.",
    ),

    // ---------- Dormir ----------
    everyday(
        "p-night-2", NIGHT, "Boa noite, Senhor",
        "Senhor, em Tuas mãos entrego o meu descanso. Guarda o meu sono e os que eu amo. Amém.",
    ),
    everyday(
        "p-night-1", NIGHT, "Oração antes de dormir",
        "Pai, ao fim deste dia descanso em Ti. Perdoa minhas falhas, cura o que me feriu " +
            "e guarda minha casa durante a noite. Entrego as preocupações que ficaram sem resposta " +
            "e confio que amanhã Tuas misericórdias se renovarão. Amém.",
    ),
    everyday(
        "p-night-3", NIGHT, "Revendo o dia com Deus",
        "Pai, antes de dormir quero rever este dia contigo. Obrigado pelos momentos bons, pelas pessoas que " +
            "cruzaram meu caminho e pelas pequenas alegrias que talvez eu nem tenha percebido. Peço perdão pelas " +
            "palavras impacientes, pelas oportunidades de fazer o bem que deixei passar e pelas vezes em que me " +
            "esqueci de Ti. Cura as feridas que este dia deixou em mim e ajuda-me a perdoar quem me magoou. Entrego " +
            "as preocupações que ficaram sem solução; Tu cuidas delas melhor do que eu. Dá-me um sono tranquilo e " +
            "restaurador, e desperta-me amanhã com o coração renovado. Amém.",
    ),

    // ---------- Refeição ----------
    everyday(
        "p-meal-1", MEAL, "Antes da refeição",
        "Abençoa, Senhor, este alimento e as mãos que o prepararam. Dá pão a quem tem fome " +
            "e fome de justiça a quem tem pão. Amém.",
    ),
    everyday(
        "p-meal-2", MEAL, "Depois da refeição",
        "Obrigado, Senhor, pelo alimento que recebemos. Que ele nos dê forças para Te servir e servir aos irmãos. Amém.",
    ),
    everyday(
        "p-meal-3", MEAL, "Refeição em família",
        "Senhor, reunidos à mesa, agradecemos pelo alimento e pela companhia uns dos outros. Abençoa esta família, " +
            "quem preparou esta refeição e os que hoje não têm o que comer. Que nossas conversas sejam leves, nossos " +
            "corações gratos e nossa mesa sempre aberta a quem precisar. Ensina-nos a partilhar o que temos, como " +
            "Jesus partilhou o pão com os que O seguiam. Amém.",
    ),

    // ---------- Agradecimento ----------
    everyday(
        "p-gratitude-2", GRATITUDE, "Obrigado, Senhor",
        "Senhor, hoje eu só quero dizer obrigado. Por tudo o que vejo e pelo que ainda não consigo ver. Amém.",
    ),
    everyday(
        "p-gratitude-1", GRATITUDE, "Oração de gratidão",
        "Deus, quero simplesmente agradecer. Pela vida, pelo alimento, pelas pessoas que amo " +
            "e até pelos desafios que me ensinam a depender de Ti. Que a gratidão encha meu coração " +
            "e transborde em gestos de bondade. Amém.",
    ),
    everyday(
        "p-gratitude-3", GRATITUDE, "Ação de graças pela vida",
        "Deus de bondade, eu Te agradeço pelo dom da vida. Obrigado pelo ar que respiro, pela saúde que tenho e pela " +
            "força que recebo mesmo nos dias difíceis. Agradeço pela minha família, pelos amigos que caminham comigo e " +
            "pelas pessoas que me ensinaram a Te conhecer. Obrigado pelas portas que abriste e também pelas que " +
            "fechaste para me proteger. Agradeço pelas lutas que me fizeram crescer e pelas vitórias que não mereci. " +
            "Que minha vida inteira seja uma resposta de gratidão ao Teu amor. Amém.",
    ),

    // ---------- Proteção ----------
    everyday(
        "p-protection-2", PROTECTION, "Proteção na viagem",
        "Senhor, acompanha-me nesta viagem. Guarda o caminho e todos que estão comigo, e traz-nos de volta em paz. Amém.",
    ),
    everyday(
        "p-protection-1", PROTECTION, "Oração de proteção",
        "Senhor, Tu és meu refúgio. Protege-me nos caminhos de hoje, nas idas e vindas, " +
            "no trabalho e em casa. Afasta todo mal e dá-me coragem para não viver com medo, " +
            "sabendo que estás comigo. Amém.",
    ),
    everyday(
        "p-strength-1", PROTECTION, "Oração por força e coragem",
        "Senhor, quando eu me sentir fraco, sê a minha força. Quando eu tiver medo, lembra-me de que não estou " +
            "sozinho. Dá-me coragem para fazer o que é certo, mesmo quando for difícil, e perseverança para não " +
            "desistir no meio do caminho. Guarda minha mente das ansiedades, meu coração do desânimo e meus passos " +
            "dos perigos que não consigo ver. Amém.",
    ),

    // ---------- Família ----------
    everyday(
        "p-family-2", FAMILY, "Pelos filhos",
        "Pai, cuido dos meus filhos, mas sei que Tu cuidas melhor. Protege-os, guia seus passos " +
            "e faz que conheçam o Teu amor. Amém.",
    ),
    everyday(
        "p-family-1", FAMILY, "Oração pela família",
        "Pai, coloco minha família em Tuas mãos. Dá-nos união, paciência para ouvir uns aos outros " +
            "e humildade para pedir perdão. Abençoa cada um com saúde e paz, e faz do nosso lar " +
            "um lugar de amor e acolhimento. Cura as mágoas antigas, aproxima quem está distante e ensina-nos " +
            "a celebrar juntos as alegrias e a carregar juntos as dores. Amém.",
    ),

    // ---------- Cura ----------
    everyday(
        "p-healing-2", HEALING, "Por quem está doente",
        "Senhor, coloco diante de Ti quem está doente. Alivia sua dor, fortalece sua fé e dá-lhe a Tua paz. Amém.",
    ),
    everyday(
        "p-healing-1", HEALING, "Oração por cura",
        "Senhor, Tu conheces cada dor do meu corpo e da minha alma. Peço Tua cura e Teu cuidado. " +
            "Dá sabedoria a quem cuida de mim, força para cada dia de tratamento e esperança " +
            "quando o cansaço chegar. Ensina-me a descansar em Ti nas noites longas e a perceber Tua presença " +
            "nas mãos de quem me ajuda. Amém.",
    ),

    // ---------- Paz ----------
    everyday(
        "p-peace-2", PEACE, "Paz para o coração aflito",
        "Senhor, acalma o meu coração. Que a Tua paz seja maior do que as minhas preocupações. Amém.",
    ),
    everyday(
        "p-rest-1", PEACE, "Oração para os dias cansativos",
        "Jesus, venho a Ti cansado. Recebe o peso que carrego e dá-me o Teu descanso. " +
            "Renova minhas forças e ensina-me a caminhar no Teu ritmo, com mansidão e humildade. Amém.",
    ),
    everyday(
        "p-peace-1", PEACE, "Oração pela paz no coração",
        "Deus de paz, acalma a ansiedade que me inquieta. Ensina-me a respirar, a confiar " +
            "e a entregar o que não posso controlar. Quando os pensamentos correrem soltos, traz-me de volta ao " +
            "momento presente, onde Tu estás. Que Tua paz, que vai além do entendimento, " +
            "guarde meu coração e minha mente, hoje e sempre. Amém.",
    ),

    // ---------- Tradicionais (ordem de exibição) ----------
    traditional(
        "t-sign-of-cross", "Sinal da Cruz", "Tradição cristã",
        "Pelo sinal da Santa Cruz, livrai-nos, Deus, Nosso Senhor, dos nossos inimigos. " +
            "Em nome do Pai, e do Filho, e do Espírito Santo. Amém.",
    ),
    traditional(
        "t-our-father", "Pai Nosso", "Mt 6,9-13 · tradição cristã",
        "Pai nosso que estais nos céus, santificado seja o vosso nome; venha a nós o vosso reino; seja feita a vossa " +
            "vontade, assim na terra como no céu. O pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas, " +
            "assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém.",
    ),
    traditional(
        "t-hail-mary", "Ave-Maria", "Lc 1,28.42 · tradição católica",
        "Ave Maria, cheia de graça, o Senhor é convosco; bendita sois vós entre as mulheres e bendito é o fruto do " +
            "vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora de nossa morte. Amém.",
    ),
    traditional(
        "t-glory-be", "Glória ao Pai", "Tradição cristã",
        "Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém.",
    ),
    traditional(
        "t-creed", "Credo", "Símbolo dos Apóstolos",
        "Creio em Deus Pai todo-poderoso, criador do céu e da terra; e em Jesus Cristo, seu único Filho, nosso Senhor; " +
            "que foi concebido pelo poder do Espírito Santo; nasceu da Virgem Maria; padeceu sob Pôncio Pilatos, foi " +
            "crucificado, morto e sepultado; desceu à mansão dos mortos; ressuscitou ao terceiro dia; subiu aos céus, " +
            "está sentado à direita de Deus Pai todo-poderoso, donde há de vir a julgar os vivos e os mortos. Creio no " +
            "Espírito Santo, na santa Igreja Católica, na comunhão dos santos, na remissão dos pecados, na ressurreição " +
            "da carne, na vida eterna. Amém.",
    ),
    traditional(
        "t-come-holy-spirit", "Vinde, Espírito Santo", "Tradição católica",
        "Vinde, Espírito Santo, enchei os corações dos vossos fiéis e acendei neles o fogo do vosso amor.\n" +
            "V. Enviai o vosso Espírito e tudo será criado.\n" +
            "R. E renovareis a face da terra.\n" +
            "Oremos: Ó Deus, que instruístes os corações dos vossos fiéis com a luz do Espírito Santo, " +
            "concedei-nos que, no mesmo Espírito, saibamos o que é reto e gozemos sempre de suas consolações. " +
            "Por Cristo, Senhor nosso. Amém.",
    ),
    traditional(
        "t-guardian-angel", "Santo Anjo", "Tradição católica",
        "Santo Anjo do Senhor, meu zeloso guardador, se a ti me confiou a piedade divina, sempre me rege, me guarda, " +
            "me governa e me ilumina. Amém.",
    ),
    traditional(
        "t-angelus", "O Anjo do Senhor (Angelus)", "Tradição católica · rezado às 6h, 12h e 18h",
        "V. O Anjo do Senhor anunciou a Maria.\n" +
            "R. E ela concebeu do Espírito Santo.\n" +
            "(Ave-Maria)\n" +
            "V. Eis aqui a serva do Senhor.\n" +
            "R. Faça-se em mim segundo a vossa palavra.\n" +
            "(Ave-Maria)\n" +
            "V. E o Verbo se fez carne.\n" +
            "R. E habitou entre nós.\n" +
            "(Ave-Maria)\n" +
            "V. Rogai por nós, santa Mãe de Deus.\n" +
            "R. Para que sejamos dignos das promessas de Cristo.\n" +
            "Oremos: Infundi, Senhor, a vossa graça em nossas almas, para que nós, que pela anunciação do Anjo " +
            "conhecemos a encarnação de Cristo, vosso Filho, por sua paixão e morte na cruz sejamos conduzidos " +
            "à glória da ressurreição. Por Cristo, Senhor nosso. Amém.",
    ),
    traditional(
        "t-queen-of-heaven", "Rainha do Céu", "Tradição católica · no tempo pascal, no lugar do Angelus",
        "Rainha do céu, alegrai-vos, aleluia!\n" +
            "Porque aquele que merecestes trazer em vosso seio, aleluia!\n" +
            "Ressuscitou como disse, aleluia!\n" +
            "Rogai a Deus por nós, aleluia!\n" +
            "V. Exultai e alegrai-vos, ó Virgem Maria, aleluia!\n" +
            "R. Porque o Senhor ressuscitou verdadeiramente, aleluia!\n" +
            "Oremos: Ó Deus, que vos dignastes alegrar o mundo com a ressurreição do vosso Filho, " +
            "Nosso Senhor Jesus Cristo, concedei-nos que, pela intercessão da Virgem Maria, sua Mãe, " +
            "alcancemos as alegrias da vida eterna. Por Cristo, Senhor nosso. Amém.",
    ),
    traditional(
        "t-hail-holy-queen", "Salve-Rainha", "Tradição católica",
        "Salve, Rainha, Mãe de misericórdia, vida, doçura e esperança nossa, salve! A vós bradamos, os degredados " +
            "filhos de Eva. A vós suspiramos, gemendo e chorando neste vale de lágrimas. Eia, pois, advogada nossa, " +
            "esses vossos olhos misericordiosos a nós volvei. E depois deste desterro, mostrai-nos Jesus, bendito fruto " +
            "do vosso ventre. Ó clemente, ó piedosa, ó doce sempre Virgem Maria. Rogai por nós, santa Mãe de Deus, para " +
            "que sejamos dignos das promessas de Cristo. Amém.",
    ),
    traditional(
        "t-sub-tuum", "À vossa proteção", "Tradição católica · uma das mais antigas orações marianas (séc. III–IV)",
        "À vossa proteção recorremos, santa Mãe de Deus. Não desprezeis as nossas súplicas em nossas necessidades, " +
            "mas livrai-nos sempre de todos os perigos, ó Virgem gloriosa e bendita. Amém.",
    ),
    traditional(
        "t-memorare", "Lembrai-vos", "Atribuída a São Bernardo · tradição católica",
        "Lembrai-vos, ó piíssima Virgem Maria, que nunca se ouviu dizer que algum daqueles que têm recorrido " +
            "à vossa proteção, implorado a vossa assistência e reclamado o vosso socorro fosse por vós desamparado. " +
            "Animado eu, pois, com igual confiança, a vós, ó Virgem entre todas singular, como a Mãe recorro, " +
            "de vós me valho e, gemendo sob o peso dos meus pecados, me prostro a vossos pés. " +
            "Não desprezeis as minhas súplicas, ó Mãe do Verbo de Deus humanado, mas dignai-vos de as ouvir " +
            "propícia e de me alcançar o que vos rogo. Amém.",
    ),
    traditional(
        "t-magnificat", "Magnificat", "Cântico de Maria · Lc 1,46-55 · Bíblia Livre (BLIVRE)",
        "A minha alma engrandece ao Senhor, e o meu espírito se alegra em Deus meu Salvador. " +
            "Porque ele observou a humilde condição da sua serva; pois eis que desde agora todas as gerações me chamarão bendita. " +
            "Pois o Poderoso me fez grandes coisas; e santo é o seu nome. " +
            "E a sua misericórdia é de geração em geração sobre os que o temem. " +
            "Com o seu braço manifestou poder; dispersou os soberbos no pensamento dos seus corações. " +
            "Derrubou os poderosos dos tronos, e elevou os humildes. " +
            "Encheu de bens aos famintos, e despediu vazios os ricos. " +
            "Auxiliou ao seu servo Israel, lembrando-se da sua misericórdia, " +
            "como falou aos nossos ancestrais, a Abraão, e à sua descendência para sempre.",
    ),
    traditional(
        "t-anima-christi", "Alma de Cristo", "Tradição católica · séc. XIV",
        "Alma de Cristo, santificai-me. Corpo de Cristo, salvai-me. Sangue de Cristo, inebriai-me. " +
            "Água do lado de Cristo, lavai-me. Paixão de Cristo, confortai-me. Ó bom Jesus, ouvi-me. " +
            "Dentro de vossas chagas, escondei-me. Não permitais que eu me separe de vós. " +
            "Do espírito maligno, defendei-me. Na hora da minha morte, chamai-me e mandai-me ir para vós, " +
            "para que com os vossos santos vos louve por todos os séculos dos séculos. Amém.",
    ),
    traditional(
        "t-act-of-contrition", "Ato de contrição", "Tradição católica",
        "Meu Deus, eu me arrependo de todo o coração de vos ter ofendido, porque sois tão bom e amável. " +
            "Prometo, com a vossa graça, esforçar-me para ser bom. Meu Jesus, misericórdia!",
    ),
    traditional(
        "t-saint-francis", "Oração de São Francisco", "Atribuída a São Francisco de Assis",
        "Senhor, fazei de mim um instrumento de vossa paz. Onde houver ódio, que eu leve o amor; onde houver ofensa, " +
            "que eu leve o perdão; onde houver discórdia, que eu leve a união; onde houver dúvida, que eu leve a fé; " +
            "onde houver erro, que eu leve a verdade; onde houver desespero, que eu leve a esperança; onde houver " +
            "tristeza, que eu leve a alegria; onde houver trevas, que eu leve a luz. Ó Mestre, fazei que eu procure mais " +
            "consolar que ser consolado; compreender que ser compreendido; amar que ser amado. Pois é dando que se " +
            "recebe, é perdoando que se é perdoado, e é morrendo que se vive para a vida eterna.",
    ),
    traditional(
        "t-saint-michael", "Oração a São Miguel Arcanjo", "Papa Leão XIII · tradição católica",
        "São Miguel Arcanjo, defendei-nos no combate; sede o nosso refúgio contra a maldade e as ciladas do demônio. " +
            "Ordene-lhe Deus, instantemente o pedimos; e vós, príncipe da milícia celeste, pela virtude divina, " +
            "precipitai no inferno a Satanás e aos outros espíritos malignos que andam pelo mundo para perder as almas. Amém.",
    ),
    traditional(
        "t-aaronic-blessing", "Bênção de Arão", "Nm 6,24-26 · Bíblia Livre (BLIVRE)",
        "O SENHOR te abençoe, e te guarde: " +
            "Faça resplandecer o SENHOR seu rosto sobre ti, e tenha de ti misericórdia: " +
            "O SENHOR levante a ti seu rosto, e ponha em ti paz.",
    ),
    traditional(
        "t-eternal-rest", "Pelos que já partiram", "Tradição católica · “Descanso eterno”",
        "Dai-lhes, Senhor, o descanso eterno, e brilhe para eles a vossa luz. Descansem em paz. Amém.",
    ),
)
