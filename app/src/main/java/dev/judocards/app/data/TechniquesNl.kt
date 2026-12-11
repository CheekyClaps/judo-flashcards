package dev.judocards.app.data

/**
 * Dutch meanings and facts for the deck, keyed by technique id.
 *
 * The JBN uses Japanese nomenclature throughout (docs/grading.md), so there is
 * no official Dutch name list to lift: these are natural Dutch descriptions,
 * using the JBN pedagogical verbs (vegen, maaien, haken, blokkeren, opofferen,
 * tillen) where they fit. Ids missing here fall back to English.
 */
object TechniquesNl {

    val meanings: Map<String, String> = mapOf(
        "de-ashi-barai" to "aanlopende voetveeg",
        "hiza-guruma" to "knie als wiel",
        "sasae-tsurikomi-ashi" to "enkelworp met steun en trek",
        "uki-goshi" to "zwevende heupworp",
        "o-soto-gari" to "grote buitenmaai",
        "o-goshi" to "grote heupworp",
        "o-uchi-gari" to "grote binnenmaai",
        "seoi-nage" to "schouderworp",
        "ko-soto-gari" to "kleine buitenmaai",
        "ko-uchi-gari" to "kleine binnenmaai",
        "koshi-guruma" to "heup als wiel",
        "tsurikomi-goshi" to "heupworp met trek en duw",
        "okuri-ashi-barai" to "uitschuivende voetveeg",
        "tai-otoshi" to "lichaamsworp",
        "harai-goshi" to "vegende heupworp",
        "uchi-mata" to "binnenbeenworp",
        "ko-soto-gake" to "kleine buitenhaak",
        "tsuri-goshi" to "tillende heupworp",
        "yoko-otoshi" to "zijval",
        "ashi-guruma" to "been als wiel",
        "hane-goshi" to "springende heupworp",
        "harai-tsurikomi-ashi" to "enkelworp met veeg en trek",
        "tomoe-nage" to "cirkelworp",
        "kata-guruma" to "schouder als wiel",
        "sumi-gaeshi" to "tegenworp langs de hoek",
        "tani-otoshi" to "dalende worp",
        "hane-makikomi" to "springende wikkelworp",
        "sukui-nage" to "scheppende worp",
        "utsuri-goshi" to "kerende heupworp",
        "o-guruma" to "grote wielworp",
        "soto-makikomi" to "grote buitenwikkeling",
        "uki-otoshi" to "zwevende val",
        "o-soto-guruma" to "grote buitenworp als wiel",
        "uki-waza" to "zwevende techniek",
        "yoko-wakare" to "zijdelingse scheiding",
        "yoko-guruma" to "zijdelingse wielworp",
        "ushiro-goshi" to "heupworp van achteren",
        "ura-nage" to "achterworp",
        "sumi-otoshi" to "hoekval",
        "yoko-gake" to "zijhaak",
        "obi-otoshi" to "gordelval",
        "seoi-otoshi" to "schouderval",
        "yama-arashi" to "bergstorm",
        "o-soto-otoshi" to "grote buitenval",
        "daki-wakare" to "hoge scheiding",
        "hikikomi-gaeshi" to "trek-tegenworp",
        "tawara-gaeshi" to "tegenworp als een rijstzak",
        "uchi-makikomi" to "binnenwikkeling",
        "morote-gari" to "maai met twee handen",
        "kuchiki-taoshi" to "val als een rottende boom",
        "kibisu-gaeshi" to "tegenworp op de hak",
        "uchi-mata-sukashi" to "ontwijken van de binnenbeenworp",
        "tsubame-gaeshi" to "zwaluwtegenworp",
        "ko-uchi-gaeshi" to "kleine binnen-tegenworp",
        "o-uchi-gaeshi" to "grote binnen-tegenworp",
        "o-soto-gaeshi" to "grote buiten-tegenworp",
        "harai-goshi-gaeshi" to "tegenworp op de vegenheupworp",
        "uchi-mata-gaeshi" to "binnenbeen-tegenworp",
        "hane-goshi-gaeshi" to "tegenworp op de springende heupworp",
        "kani-basami" to "krabschaar",
        "o-soto-makikomi" to "grote buitenwikkeling",
        "kawazu-gake" to "eendenhaak",
        "harai-makikomi" to "wikkeling met veeg",
        "uchi-mata-makikomi" to "wikkeling om het binnenbeen",
        "sode-tsurikomi-goshi" to "heupworp met mouwgrip en trek",
        "ippon-seoi-nage" to "eenhandige schouderworp",
        "obi-tori-gaeshi" to "tegenworp met gordelgreep",
        "ko-uchi-makikomi" to "kleine binnenwikkeling",
        "kesa-gatame" to "sjaalkontrole",
        "kata-gatame" to "schouderkontrole",
        "kami-shiho-gatame" to "noord-zuidkontrole",
        "kuzure-kami-shiho-gatame" to "vloeiende noord-zuidkontrole",
        "yoko-shiho-gatame" to "zijdelingse kontrole",
        "tate-shiho-gatame" to "staande kontrole",
        "kuzure-kesa-gatame" to "vloeiende sjaalkontrole",
        "uki-gatame" to "zwevende kontrole",
        "ura-gatame" to "rugkontrole",
        "ushiro-kesa-gatame" to "sjaalkontrole van achteren",
        "nami-juji-jime" to "gewone kruiswurg",
        "gyaku-juji-jime" to "omgekeerde kruiswurg",
        "kata-juji-jime" to "halve kruiswurg",
        "hadaka-jime" to "naakte wurg",
        "okuri-eri-jime" to "glijdende kraagwurg",
        "kata-ha-jime" to "eenvleugelwurg",
        "do-jime" to "rompwurg",
        "sode-guruma-jime" to "mouwwielwurg",
        "kata-te-jime" to "eenhandswurg",
        "ryo-te-jime" to "tweehandswurg",
        "tsukkomi-jime" to "stootwurg",
        "sankaku-jime" to "driehoekswurg",
        "ude-garami" to "armwikkeling",
        "ude-hishigi-juji-gatame" to "kruisarmklem",
        "ude-hishigi-ude-gatame" to "armklem",
        "ude-hishigi-hiza-gatame" to "knie-armklem",
        "ude-hishigi-waki-gatame" to "okselarmklem",
        "ude-hishigi-hara-gatame" to "armklem met druk op de buik",
        "ashi-garami" to "beenwikkeling",
        "ude-hishigi-ashi-gatame" to "beenklem",
        "ude-hishigi-te-gatame" to "handklem",
        "ude-hishigi-sankaku-gatame" to "driehoeksarmklem",
        "mae-ukemi" to "val naar voren",
        "ushiro-ukemi" to "val naar achteren",
        "yoko-ukemi" to "zijval",
        "mae-mawari-ukemi" to "vooroverrol",
        "ushiro-mawari-ukemi" to "achteroverrol",
        "nage-no-kata" to "vormen van werpen",
        "katame-no-kata" to "vormen van grappelen",
        "kime-no-kata" to "vormen van beslistheid",
        "ju-no-kata" to "vormen van zachtheid",
        "itsutsu-no-kata" to "vormen van de vijf",
        "koshiki-no-kata" to "vormen van de oude wijze",
        "goshin-jutsu" to "zelfverdedigingsvormen",
    )

    val facts: Map<String, String> = mapOf(
        "uki-goshi" to
            "Uki (浮) betekent 'zwevend' — het lichaam wordt licht geleid en zweeft " +
            "over de worp heen in plaats van met spierkracht.",
        "tomoe-nage" to
            "Genoemd naar de tomoe (巴), het komma-vormige wervelteken. Tori valt op " +
            "zijn rug en duwt uke met zijn voeten over.",
        "sukui-nage" to
            "Sukui (掬) betekent 'scheppen'. Vormen die met de handen in de benen " +
            "scheppen worden in de IJF-competitie bestraft; vormen zonder been greep " +
            "kunnen scoren.",
        "uki-otoshi" to
            "Uki (浮) betekent 'zwevend' — uke wordt licht geleid en valt opzij in " +
            "plaats van met kracht naar beneden.",
        "uki-waza" to
            "Uki (浮) betekent 'zwevend' — tori valt naar achteren en trekt uke met " +
            "een tweehandige greep over zich heen, en zweeft hem op de mat.",
        "obi-otoshi" to
            "Obi (帯) betekent 'gordel' — de Kodokan-vorm pakt de gordel, niet het " +
            "been. Een verlopen techniek uit de originele Gokyo van 1895.",
        "yama-arashi" to
            "Yama-arashi (山嵐) betekent 'bergstorm' — een verlopen worp uit de " +
            "originele Gokyo van 1895.",
        "tawara-gaeshi" to
            "Tawara (俵) is een rijstzak — uke wordt omgegooid als een weggegooide " +
            "rijstzak. Een verlopen techniek uit de Gokyo van 1895.",
        "morote-gari" to
            "Morote (双手) betekent 'twee handen' — beide armen nemen de benen. " +
            "Sinds de been-greepban van de IJF in 2010 verboden in competitie.",
        "kuchiki-taoshi" to
            "Kuchiki (朽木) betekent 'rottende boom' — uke klapt als een rottende " +
            "boom dicht wanneer hij wordt geduwd. Sinds 2010 verboden in de " +
            "IJF-competitie, maar bij de Kodokan nog altijd getraind en in kata " +
            "toegestaan.",
        "kibisu-gaeshi" to
            "Kibisu (踵) betekent 'hak' — de hak wordt genomen om de aanval om te " +
            "keren. Een van de been grepen die sinds 2010 bestraft worden.",
        "kani-basami" to
            "Verboden omdat het scharen van de benen de knie beschadigt. Zowel deze " +
            "als kawazu-gake verschijnen nog in oude randori-beelden.",
        "kawazu-gake" to
            "Verboden omdat het haak van de enkel tegen de knie het kniegewricht " +
            "verwoest.",
        "hadaka-jime" to
            "Hadaka (裸) betekent 'naakt' — de wurg werkt zonder de gi te grijpen: " +
            "één arm om de nek, geen stof nodig.",
        "sankaku-jime" to
            "De driehoekswurg — de benen vormen een driehoek rond nek en één arm. " +
            "Judo en Braziliaans jiu-jitsu delen hem.",
        "ude-garami" to
            "Wereldwijd bekend als de Kimura: Masahiko Kimura brak ermee de arm van " +
            "Helio Gracie in 1951, en jiu-jitsu hield zijn naam ervoor.",
        "nage-no-kata" to
            "Vijf groepen van drie worpen — hand, heup, voet, achterste offer en " +
            "zijdelingse offer — uitgevoerd op beide kanten. Eén reeks is verplicht " +
            "voor de JBN bruine band.",
        "katame-no-kata" to
            "Drie sets van vijf: kontroles, wurgs en gewrichtsklemmen — de " +
            "grappleprincipes in hun zuiverste vorm.",
        "kime-no-kata" to
            "Tien technieken — vijf worpen en vijf bodentechnieken — die judo in " +
            "zijn beslistste vorm tonen.",
        "ju-no-kata" to
            "Vijftien technieken die 'de zachte weg' tonen — de kracht van een " +
            "tegenstander gebruiken in plaats van hem te bestrijden.",
        "itsutsu-no-kata" to
            "Vijf technieken in willekeurige volgorde, test of de principes echt " +
            "eigen zijn geworden.",
        "koshiki-no-kata" to
            "De oudste Kodokan-vormen, die de wijze bewaren waarop technieken in de " +
            "vroege judojaren werden uitgevoerd.",
        "goshin-jutsu" to
            "Zelfverdedigingsvormen, inclusief verdediging tegen wapens en meerdere " +
            "aanvallers. Kuchiki-taoshi blijft hier toegestaan.",
    )
}