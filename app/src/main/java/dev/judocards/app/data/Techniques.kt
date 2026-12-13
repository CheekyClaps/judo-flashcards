package dev.judocards.app.data

/**
 * The deck. Built from docs/techniques.md (Kodokan 100 waza + ukemi + kata) and
 * docs/grading.md (JBN belt mapping). Belt = the first JBN grade that requires
 * the technique; waza the kyu exams never ask for default to 1e dan (black).
 *
 * Facts are limited to what the docs could verify (name meanings, rule history).
 * No invented history.
 */
object Techniques {

    private fun t(
        id: String,
        romaji: String,
        kanji: String,
        meaning: String,
        category: Category,
        group: String,
        belt: Belt = Belt.BLACK,
        flags: Set<TechFlag> = emptySet(),
        fact: String? = null,
    ) = Technique(id, romaji, kanji, meaning, category, group, belt, flags, fact)

    val all: List<Technique> = buildList {

        // ================= NAGE-WAZA · Dai Ikkyo (1st group) =================
        add(t("de-ashi-barai", "De-ashi-barai", "出足払", "advancing foot sweep", Category.NAGE, "Dai Ikkyo", Belt.YELLOW))
        add(t("hiza-guruma", "Hiza-guruma", "膝車", "knee wheel", Category.NAGE, "Dai Ikkyo", Belt.ORANGE))
        add(t("sasae-tsurikomi-ashi", "Sasae-tsurikomi-ashi", "支釣込足", "propping drawn-ankle throw", Category.NAGE, "Dai Ikkyo"))
        add(t("uki-goshi", "Uki-goshi", "浮腰", "floating hip throw", Category.NAGE, "Dai Ikkyo",
            fact = "Uki (浮) means 'floating' — the body is led light and floats over the break rather than being muscled."))
        add(t("o-soto-gari", "O-soto-gari", "大外刈", "big outer reap", Category.NAGE, "Dai Ikkyo", Belt.YELLOW))
        add(t("o-goshi", "O-goshi", "大腰", "big hip throw", Category.NAGE, "Dai Ikkyo", Belt.YELLOW))
        add(t("o-uchi-gari", "O-uchi-gari", "大内刈", "big inner reap", Category.NAGE, "Dai Ikkyo", Belt.GREEN))
        add(t("seoi-nage", "Seoi-nage", "背負投", "shoulder throw", Category.NAGE, "Dai Ikkyo"))

        // ================= NAGE-WAZA · Dai Nikyo (2nd group) =================
        add(t("ko-soto-gari", "Ko-soto-gari", "小外刈", "small outer reap", Category.NAGE, "Dai Nikyo"))
        add(t("ko-uchi-gari", "Ko-uchi-gari", "小内刈", "small inner reap", Category.NAGE, "Dai Nikyo", Belt.GREEN))
        add(t("koshi-guruma", "Koshi-guruma", "腰車", "hip wheel", Category.NAGE, "Dai Nikyo", Belt.YELLOW))
        add(t("tsurikomi-goshi", "Tsurikomi-goshi", "釣込腰", "lifting-pulling hip throw", Category.NAGE, "Dai Nikyo", Belt.BLUE))
        add(t("okuri-ashi-barai", "Okuri-ashi-barai", "送足払", "sliding foot sweep", Category.NAGE, "Dai Nikyo", Belt.GREEN))
        add(t("tai-otoshi", "Tai-otoshi", "体落", "body drop", Category.NAGE, "Dai Nikyo", Belt.GREEN))
        add(t("harai-goshi", "Harai-goshi", "払腰", "sweeping hip throw", Category.NAGE, "Dai Nikyo", Belt.GREEN))
        add(t("uchi-mata", "Uchi-mata", "内股", "inner-thigh throw", Category.NAGE, "Dai Nikyo", Belt.BROWN))

        // ================= NAGE-WAZA · Dai Sankyo (3rd group) =================
        add(t("ko-soto-gake", "Ko-soto-gake", "小外掛", "small outer hook", Category.NAGE, "Dai Sankyo"))
        add(t("tsuri-goshi", "Tsuri-goshi", "釣腰", "lifting hip throw", Category.NAGE, "Dai Sankyo"))
        add(t("yoko-otoshi", "Yoko-otoshi", "横落", "side drop", Category.NAGE, "Dai Sankyo"))
        add(t("ashi-guruma", "Ashi-guruma", "足車", "leg wheel", Category.NAGE, "Dai Sankyo"))
        add(t("hane-goshi", "Hane-goshi", "跳腰", "spring hip throw", Category.NAGE, "Dai Sankyo"))
        add(t("harai-tsurikomi-ashi", "Harai-tsurikomi-ashi", "払釣込足", "sweeping drawn-ankle throw", Category.NAGE, "Dai Sankyo"))
        add(t("tomoe-nage", "Tomoe-nage", "巴投", "circle throw", Category.NAGE, "Dai Sankyo", Belt.ORANGE,
            fact = "Named after the tomoe (巴), the comma-shaped swirl symbol. Tori falls onto his back and pushes uke over with his feet."))
        add(t("kata-guruma", "Kata-guruma", "肩車", "shoulder wheel", Category.NAGE, "Dai Sankyo"))

        // ================= NAGE-WAZA · Dai Yonkyo (4th group) =================
        add(t("sumi-gaeshi", "Sumi-gaeshi", "隅返", "corner reversal", Category.NAGE, "Dai Yonkyo", Belt.BROWN))
        add(t("tani-otoshi", "Tani-otoshi", "谷落", "valley drop", Category.NAGE, "Dai Yonkyo", Belt.GREEN))
        add(t("hane-makikomi", "Hane-makikomi", "跳巻込", "spring wraparound", Category.NAGE, "Dai Yonkyo"))
        add(t("sukui-nage", "Sukui-nage", "掬投", "scoop throw", Category.NAGE, "Dai Yonkyo", flags = setOf(TechFlag.LEG_GRAB),
            fact = "Sukui (掬) means 'scoop'. The forms that scoop the legs with the hands are penalised in IJF competition; forms without a leg grab can score."))
        add(t("utsuri-goshi", "Utsuri-goshi", "移腰", "shifting hip throw", Category.NAGE, "Dai Yonkyo"))
        add(t("o-guruma", "O-guruma", "大車", "big wheel", Category.NAGE, "Dai Yonkyo"))
        add(t("soto-makikomi", "Soto-makikomi", "大外巻込", "big outer wraparound", Category.NAGE, "Dai Yonkyo"))
        add(t("uki-otoshi", "Uki-otoshi", "浮落", "floating drop", Category.NAGE, "Dai Yonkyo",
            fact = "Uki (浮) means 'floating' — uke is led light and drops sideways rather than being muscled down."))

        // ================= NAGE-WAZA · Dai Gokyo (5th group) =================
        add(t("o-soto-guruma", "O-soto-guruma", "大外車", "big outer wheel", Category.NAGE, "Dai Gokyo"))
        add(t("uki-waza", "Uki-waza", "浮技", "floating technique", Category.NAGE, "Dai Gokyo",
            fact = "Uki (浮) means 'floating' — tori falls backward and draws uke over with a two-handed grip, floating him onto the mat."))
        add(t("yoko-wakare", "Yoko-wakare", "横分", "side separation", Category.NAGE, "Dai Gokyo"))
        add(t("yoko-guruma", "Yoko-guruma", "横車", "side wheel", Category.NAGE, "Dai Gokyo"))
        add(t("ushiro-goshi", "Ushiro-goshi", "後腰", "rear hip throw", Category.NAGE, "Dai Gokyo"))
        add(t("ura-nage", "Ura-nage", "裏投", "rear throw", Category.NAGE, "Dai Gokyo"))
        add(t("sumi-otoshi", "Sumi-otoshi", "隅落", "corner drop", Category.NAGE, "Dai Gokyo"))
        add(t("yoko-gake", "Yoko-gake", "横掛", "side hook", Category.NAGE, "Dai Gokyo"))

        // ================= NAGE-WAZA · Habukareta waza (retired, 1895 Gokyo) =================
        add(t("obi-otoshi", "Obi-otoshi", "帯落", "belt drop", Category.NAGE, "Habukareta",
            flags = setOf(TechFlag.RETIRED),
            fact = "Obi (帯) means 'belt' — the Kodokan form takes the belt, not the leg. A retired technique from the original 1895 Gokyo."))
        add(t("seoi-otoshi", "Seoi-otoshi", "背負落", "shoulder drop", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED)))
        add(t("yama-arashi", "Yama-arashi", "山嵐", "mountain storm", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED),
            fact = "Yama-arashi (山嵐) means 'mountain storm' — a retired throw from the original 1895 Gokyo."))
        add(t("o-soto-otoshi", "O-soto-otoshi", "大外落", "big outer drop", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED)))
        add(t("daki-wakare", "Daki-wakare", "抱分", "high separation", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED)))
        add(t("hikikomi-gaeshi", "Hikikomi-gaeshi", "引込返", "pulling-in reversal", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED)))
        add(t("tawara-gaeshi", "Tawara-gaeshi", "俵返", "rice-bag reversal", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED),
            fact = "Tawara (俵) is a rice bag — uke is flipped over like a thrown rice bag. A retired technique from the 1895 Gokyo."))
        add(t("uchi-makikomi", "Uchi-makikomi", "内巻込", "inner wraparound", Category.NAGE, "Habukareta", flags = setOf(TechFlag.RETIRED)))

        // ================= NAGE-WAZA · Shinmeisho no waza (newly named) =================
        add(t("morote-gari", "Morote-gari", "双手刈", "two-hand reap", Category.NAGE, "Shinmeisho", flags = setOf(TechFlag.LEG_GRAB),
            fact = "Morote (双手) means 'two hands' — both arms take the legs. Penalised in IJF competition since the 2010 leg-grab ban."))
        add(t("kuchiki-taoshi", "Kuchiki-taoshi", "朽木倒", "rotten-tree takedown", Category.NAGE, "Shinmeisho", flags = setOf(TechFlag.LEG_GRAB),
            fact = "Kuchiki (朽木) means 'rotten tree' — uke folds like a rotten tree when pushed. Banned in IJF competition since 2010, but still taught at the Kodokan and legal in kata."))
        add(t("kibisu-gaeshi", "Kibisu-gaeshi", "踵返", "heel reversal", Category.NAGE, "Shinmeisho", flags = setOf(TechFlag.LEG_GRAB),
            fact = "Kibisu (踵) means 'heel' — the heel is taken to reverse the attack. One of the leg grabs penalised since 2010."))
        add(t("uchi-mata-sukashi", "Uchi-mata-sukashi", "内股透", "inner-thigh void", Category.NAGE, "Shinmeisho"))
        add(t("tsubame-gaeshi", "Tsubame-gaeshi", "燕返", "swallow reversal", Category.NAGE, "Shinmeisho"))
        add(t("ko-uchi-gaeshi", "Ko-uchi-gaeshi", "小内返", "small inner reversal", Category.NAGE, "Shinmeisho"))
        add(t("o-uchi-gaeshi", "O-uchi-gaeshi", "大内返", "big inner reversal", Category.NAGE, "Shinmeisho"))
        add(t("o-soto-gaeshi", "O-soto-gaeshi", "大外返", "big outer reversal", Category.NAGE, "Shinmeisho"))
        add(t("harai-goshi-gaeshi", "Harai-goshi-gaeshi", "払腰返", "sweeping-hip reversal", Category.NAGE, "Shinmeisho"))
        add(t("uchi-mata-gaeshi", "Uchi-mata-gaeshi", "内股返", "inner-thigh reversal", Category.NAGE, "Shinmeisho"))
        add(t("hane-goshi-gaeshi", "Hane-goshi-gaeshi", "跳腰返", "spring-hip reversal", Category.NAGE, "Shinmeisho"))
        add(t("kani-basami", "Kani-basami", "蟹挟", "crab scissors", Category.NAGE, "Shinmeisho", flags = setOf(TechFlag.FORBIDDEN),
            fact = "Banned because scissoring the legs shears the knee. Both this and kawazu-gake still appear in old randori footage."))
        add(t("o-soto-makikomi", "O-soto-makikomi", "大外巻込", "big outer wraparound", Category.NAGE, "Shinmeisho"))
        add(t("kawazu-gake", "Kawazu-gake", "河津掛", "river-duck hook", Category.NAGE, "Shinmeisho", flags = setOf(TechFlag.FORBIDDEN),
            fact = "Banned because hooking the ankle against the knee destroys the knee joint."))
        add(t("harai-makikomi", "Harai-makikomi", "払巻込", "sweeping wraparound", Category.NAGE, "Shinmeisho"))
        add(t("uchi-mata-makikomi", "Uchi-mata-makikomi", "内股巻込", "inner-thigh wraparound", Category.NAGE, "Shinmeisho"))
        add(t("sode-tsurikomi-goshi", "Sode-tsurikomi-goshi", "袖釣込腰", "sleeve lifting-pulling hip", Category.NAGE, "Shinmeisho"))
        add(t("ippon-seoi-nage", "Ippon-seoi-nage", "一本背負投", "one-hand shoulder throw", Category.NAGE, "Shinmeisho", Belt.YELLOW,
            fact = "The ippon (一本, 'one') here means the single gripping hand on the sleeve, not the score."))
        add(t("obi-tori-gaeshi", "Obi-tori-gaeshi", "帯取返", "belt-grab reversal", Category.NAGE, "Shinmeisho"))
        add(t("ko-uchi-makikomi", "Ko-uchi-makikomi", "小内巻込", "small inner wraparound", Category.NAGE, "Shinmeisho"))

        // ================= KATAME-WAZA · Osaekomi-waza (pins) =================
        add(t("kesa-gatame", "Kesa-gatame", "袈裟固", "scarf hold", Category.KATAME, "Osaekomi", Belt.YELLOW))
        add(t("kata-gatame", "Kata-gatame", "肩固", "shoulder hold", Category.KATAME, "Osaekomi"))
        add(t("kami-shiho-gatame", "Kami-shiho-gatame", "上四方固", "north-south hold", Category.KATAME, "Osaekomi", Belt.YELLOW))
        add(t("kuzure-kami-shiho-gatame", "Kuzure-kami-shiho-gatame", "崩上四方固", "broken north-south hold", Category.KATAME, "Osaekomi"))
        add(t("yoko-shiho-gatame", "Yoko-shiho-gatame", "横四方固", "side four-quarters hold", Category.KATAME, "Osaekomi", Belt.YELLOW))
        add(t("tate-shiho-gatame", "Tate-shiho-gatame", "縦四方固", "vertical four-quarters hold", Category.KATAME, "Osaekomi", Belt.GREEN))
        add(t("kuzure-kesa-gatame", "Kuzure-kesa-gatame", "崩袈裟固", "broken scarf hold", Category.KATAME, "Osaekomi"))
        add(t("uki-gatame", "Uki-gatame", "浮固", "floating hold", Category.KATAME, "Osaekomi", flags = setOf(TechFlag.NEW_2017)))
        add(t("ura-gatame", "Ura-gatame", "裏固", "back hold", Category.KATAME, "Osaekomi", flags = setOf(TechFlag.NEW_2017)))
        add(t("ushiro-kesa-gatame", "Ushiro-kesa-gatame", "後袈裟固", "rear scarf hold", Category.KATAME, "Osaekomi", flags = setOf(TechFlag.NEW_2017)))

        // ================= KATAME-WAZA · Shime-waza (chokes) =================
        add(t("nami-juji-jime", "Nami-juji-jime", "並十字絞", "normal cross choke", Category.KATAME, "Shime", Belt.YELLOW))
        add(t("gyaku-juji-jime", "Gyaku-juji-jime", "逆十字絞", "reverse cross choke", Category.KATAME, "Shime", Belt.GREEN))
        add(t("kata-juji-jime", "Kata-juji-jime", "片十字絞", "half cross choke", Category.KATAME, "Shime", Belt.YELLOW))
        add(t("hadaka-jime", "Hadaka-jime", "裸絞", "naked choke", Category.KATAME, "Shime", Belt.ORANGE,
            fact = "Hadaka (裸) means 'naked' — the choke works without grabbing the gi: one arm around the neck, no cloth needed."))
        add(t("okuri-eri-jime", "Okuri-eri-jime", "送襟絞", "sliding-lapel choke", Category.KATAME, "Shime", Belt.ORANGE))
        add(t("kata-ha-jime", "Kata-ha-jime", "片羽絞", "single-wing choke", Category.KATAME, "Shime", Belt.BROWN))
        add(t("do-jime", "Do-jime", "胴絞", "trunk choke", Category.KATAME, "Shime", flags = setOf(TechFlag.FORBIDDEN)))
        add(t("sode-guruma-jime", "Sode-guruma-jime", "袖車絞", "sleeve-wheel choke", Category.KATAME, "Shime"))
        add(t("kata-te-jime", "Kata-te-jime", "片手絞", "one-hand choke", Category.KATAME, "Shime"))
        add(t("ryo-te-jime", "Ryo-te-jime", "両手絞", "two-hand choke", Category.KATAME, "Shime", Belt.GREEN))
        add(t("tsukkomi-jime", "Tsukkomi-jime", "突込絞", "thrust choke", Category.KATAME, "Shime"))
        add(t("sankaku-jime", "Sankaku-jime", "三角絞", "triangle choke", Category.KATAME, "Shime", Belt.BLUE,
            fact = "The triangle choke — the legs form a triangle around the neck and one arm. Judo and Brazilian jiu-jitsu share it."))

        // ================= KATAME-WAZA · Kansetsu-waza (joint locks) =================
        add(t("ude-garami", "Ude-garami", "腕緘", "arm entanglement", Category.KATAME, "Kansetsu", Belt.YELLOW,
            fact = "Known worldwide as the Kimura: Masahiko Kimura used it to break Helio Gracie's arm in 1951, and jiu-jitsu kept his name for it."))
        add(t("ude-hishigi-juji-gatame", "Ude-hishigi-juji-gatame", "腕挫十字固", "cross armlock", Category.KATAME, "Kansetsu", Belt.YELLOW))
        add(t("ude-hishigi-ude-gatame", "Ude-hishigi-ude-gatame", "腕挫腕固", "armlock", Category.KATAME, "Kansetsu", Belt.ORANGE))
        add(t("ude-hishigi-hiza-gatame", "Ude-hishigi-hiza-gatame", "腕挫膝固", "knee armlock", Category.KATAME, "Kansetsu", Belt.GREEN))
        add(t("ude-hishigi-waki-gatame", "Ude-hishigi-waki-gatame", "腕挫腋固", "armpit armlock", Category.KATAME, "Kansetsu", Belt.BLUE))
        add(t("ude-hishigi-hara-gatame", "Ude-hishigi-hara-gatame", "腕挫腹固", "belly-down armlock", Category.KATAME, "Kansetsu"))
        add(t("ashi-garami", "Ashi-garami", "足緘", "leg entanglement", Category.KATAME, "Kansetsu", flags = setOf(TechFlag.FORBIDDEN)))
        add(t("ude-hishigi-ashi-gatame", "Ude-hishigi-ashi-gatame", "腕挫脚固", "leg armlock", Category.KATAME, "Kansetsu"))
        add(t("ude-hishigi-te-gatame", "Ude-hishigi-te-gatame", "腕挫手固", "hand lock", Category.KATAME, "Kansetsu"))
        add(t("ude-hishigi-sankaku-gatame", "Ude-hishigi-sankaku-gatame", "腕挫三角固", "triangle armlock", Category.KATAME, "Kansetsu"))

        // ================= UKEMI (breakfalls) =================
        add(t("mae-ukemi", "Mae ukemi", "前受け身", "forward breakfall", Category.UKEMI, "Ukemi", Belt.YELLOW))
        add(t("ushiro-ukemi", "Ushiro ukemi", "後ろ受け身", "backward breakfall", Category.UKEMI, "Ukemi", Belt.YELLOW))
        add(t("yoko-ukemi", "Yoko ukemi", "横受け身", "sideways breakfall", Category.UKEMI, "Ukemi", Belt.YELLOW))
        add(t("mae-mawari-ukemi", "Mae-mawari ukemi", "前回り受身", "forward roll", Category.UKEMI, "Ukemi", Belt.YELLOW))
        add(t("ushiro-mawari-ukemi", "Ushiro-mawari ukemi", "後ろ回り受身", "backward roll", Category.UKEMI, "Ukemi", Belt.YELLOW))

        // ================= KATA (forms) =================
        add(t("nage-no-kata", "Nage-no-kata", "投の形", "forms of throwing", Category.KATA, "Kata", Belt.BROWN,
            fact = "Five groups of three throws each — hand, hip, foot, rear-sacrifice and side-sacrifice — performed on both sides. One series is required for the JBN brown belt."))
        add(t("katame-no-kata", "Katame-no-kata", "固の形", "forms of grappling", Category.KATA, "Kata",
            fact = "Three sets of five: pins, chokes and joint locks — the grappling principles in their purest form."))
        add(t("kime-no-kata", "Kime-no-kata", "極めの形", "forms of decisiveness", Category.KATA, "Kata",
            fact = "Ten techniques — five throws and five ground techniques — showing judo at its most decisive."))
        add(t("ju-no-kata", "Ju-no-kata", "柔の形", "forms of gentleness", Category.KATA, "Kata",
            fact = "Fifteen techniques demonstrating 'the gentle way' — using an opponent's force rather than meeting it."))
        add(t("itsutsu-no-kata", "Itsutsu-no-kata", "五つ之形", "forms of the five", Category.KATA, "Kata",
            fact = "Five techniques performed in random order, testing whether the principles are truly internalised."))
        add(t("koshiki-no-kata", "Koshiki-no-kata", "古式之形", "forms of the old way", Category.KATA, "Kata",
            fact = "The oldest Kodokan forms, preserving the way techniques were performed in judo's early years."))
        add(t("goshin-jutsu", "Kodokan Goshin-jutsu", "講道館護身術", "self-defence forms", Category.KATA, "Kata",
            fact = "Self-defence forms, including defences against weapons and multiple attackers. Kuchiki-taoshi stays legal here."))
    }

    fun byId(id: String): Technique? = all.find { it.id == id }
}