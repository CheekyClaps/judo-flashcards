package dev.judocards.app.data

/** Curated "did you know" content for the home screen. */
object Trivia {

    data class Throw(val romaji: String, val kanji: String, val why: String, val whyNl: String)

    data class Legend(
        val title: String,
        val note: String,
        val videoId: String,
        val titleNl: String,
        val noteNl: String,
    )

    /** Short, excellent examples by the legends — like Koga's seoi-nage. */
    val legends = listOf(
        Legend(
            "Toshihiko Koga — divine (ippon) seoi-nage",
            "The gold standard of the throw that bears his name.",
            "vgMxjmtPxRk",
            "Toshihiko Koga — goddelijke (ippon) seoi-nage",
            "De gouden standaard van de worp naar zijn naam.",
        ),
        Legend(
            "Koga's seoi-nage in 60 seconds",
            "Judomechanics breaks down why it works.",
            "6PBJSU8GyRc",
            "Koga's seoi-nage in 60 seconden",
            "Judomechanics legt uit waarom het werkt.",
        ),
        Legend(
            "Ryoko Tani at Sydney 2000",
            "23 seconds of the greatest female judoka ever.",
            "9vBdosBP4fk",
            "Ryoko Tani op Sydney 2000",
            "23 seconden van de grootste vrouwelijke judoka ooit.",
        ),
        Legend(
            "A great throw from the greatest female judoka",
            "49 seconds, via Grappler Kingdom.",
            "7QezPEFpN9c",
            "Een prachtige worp van de grootste vrouwelijke judoka",
            "49 seconden, via Grappler Kingdom.",
        ),
        Legend(
            "Teddy Riner's top 25 ipp ons",
            "The most dominant judoka in history.",
            "M0Dpv7XFijE",
            "Teddy Riner — top 25 ipp ons",
            "De dominantste judoka uit de geschiedenis.",
        ),
        Legend(
            "Nage-no-kata, Dutch style — Cees Veen",
            "How the kata lives in Dutch judo.",
            "-5p5fueK500",
            "Nage-no-kata, Nederlandse stijl — Cees Veen",
            "Hoe de kata leeft in het Nederlandse judo.",
        ),
    )

    /** High-percentage throws, ranked; romanisation matches the deck. */
    val topThrows = listOf(
        Throw("uchi-mata", "内股", "Excellent scoring potential", "Uitstekend scorepotentieel"),
        Throw("seoi-nage", "背負投", "Fast, powerful and versatile", "Snel, krachtig en veelzijdig"),
        Throw("o-uchi-gari", "大内刈", "Great against forward pressure", "Sterk tegen voorwaartse druk"),
        Throw("o-soto-gari", "大外刈", "Powerful and widely applicable", "Krachtig en breed toepasbaar"),
        Throw("ko-uchi-gari", "小内刈", "Excellent for disrupting balance", "Uitstekend om het balans te verstoren"),
        Throw("tai-otoshi", "体落", "Strong attacking option", "Sterke aanvalsmogelijkheid"),
        Throw("harai-goshi", "払腰", "Effective against forward movement", "Effectief tegen voorwaartse beweging"),
        Throw("de-ashi-barai", "出足払", "Great timing-based throw", "Prachtige timing-worp"),
        Throw("sasae-tsurikomi-ashi", "支釣込足", "Useful against advancing opponents", "Handig tegen aanlopende tegenstanders"),
        Throw("ko-soto-gari", "小外刈", "Useful as a counter and combination", "Handig als counter en als combinatie"),
        Throw("sumi-gaeshi", "隅返", "Effective sacrifice throw", "Effectieve offerworp"),
        Throw("soto-makikomi", "外巻込", "Strong rotational attack", "Sterke draaiende aanval"),
        Throw("tani-otoshi", "谷落", "Effective counter in suitable situations", "Effectieve counter in geschikte situaties"),
        Throw("tomoe-nage", "巴投", "Useful against strong forward pressure", "Handig tegen sterke voorwaartse druk"),
        Throw("uki-waza", "浮技", "Effective sacrifice technique", "Effectieve offer techniek"),
    )
}