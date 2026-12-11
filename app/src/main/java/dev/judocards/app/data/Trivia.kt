package dev.judocards.app.data

/** Curated "did you know" content for the home screen. */
object Trivia {

    data class Throw(val romaji: String, val kanji: String, val why: String)

    /** High-percentage throws, ranked; romanisation matches the deck. */
    val topThrows = listOf(
        Throw("uchi-mata", "内股", "Excellent scoring potential"),
        Throw("seoi-nage", "背負投", "Fast, powerful and versatile"),
        Throw("o-uchi-gari", "大内刈", "Great against forward pressure"),
        Throw("o-soto-gari", "大外刈", "Powerful and widely applicable"),
        Throw("ko-uchi-gari", "小内刈", "Excellent for disrupting balance"),
        Throw("tai-otoshi", "体落", "Strong attacking option"),
        Throw("harai-goshi", "払腰", "Effective against forward movement"),
        Throw("de-ashi-barai", "出足払", "Great timing-based throw"),
        Throw("sasae-tsurikomi-ashi", "支釣込足", "Useful against advancing opponents"),
        Throw("ko-soto-gari", "小外刈", "Useful as a counter and combination"),
        Throw("sumi-gaeshi", "隅返", "Effective sacrifice throw"),
        Throw("soto-makikomi", "外巻込", "Strong rotational attack"),
        Throw("tani-otoshi", "谷落", "Effective counter in suitable situations"),
        Throw("tomoe-nage", "巴投", "Useful against strong forward pressure"),
        Throw("uki-waza", "浮技", "Effective sacrifice technique"),
    )
}