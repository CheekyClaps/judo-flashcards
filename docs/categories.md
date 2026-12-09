# App Categories & Completeness Rules

## Categories

| Category | Contents | Count (official) |
|---|---|---|
| **Nage-waza** (throws) | the 68 throws; browse by Gokyo group or by mechanics (te/koshi/ashi/sutemi) | 68 |
| **Ne-waza / Katame-waza** (groundwork) | osaekomi 10, shime 12, kansetsu 10 | 32 |
| **Kata** (forms) | Nage-no-kata, Katame-no-kata first; then Kime, Ju, Itsutsu, Koshiki, Goshin-jutsu | 2 verified, 5+ to extract |
| **Old-school judo** | leg grabs (5), forbidden techniques (4), habukareta waza (8), rule history | 17 |
| **Ukemi** (breakfalls) | the foundation — first thing in every JBN grade | 5 |
| **JBN grade path** | a view over the other categories filtered by belt (white → brown) | derived |

Kaeshi-waza (counters, the *-gaeshi* family) is a **filter** inside nage-waza,
not its own category — the gaeshi techniques are already counted in the 68.

## The completeness rule

**A category is published only when it is complete**: every technique in it has
all reference material present. No partial categories in the app.

Checklist per technique:

- [ ] Japanese romaji + kanji
- [ ] English meaning
- [ ] Dutch meaning (JBN term: worp / houdgreep / verwurging / armklem)
- [ ] Picture — CC-licensed (Wikipedia/Commons), author + license stored
- [ ] Video reference — Kodokan YouTube "100 Techniques" or JBN belt video
- [ ] Cool fact — verifiable against a listed reference
- [ ] JBN belt association — which grade requires it (or "none")
- [ ] Category count matches the official list (68 / 32 / …)

A category with even one unchecked box stays in research. The app can show
"coming" categories greyed out, but never a half-filled deck.

## Technique data model

```
id            stable slug, e.g. "o-goshi"
romaji        "O-goshi"
kanji         "大腰"
english       "big hip throw"
dutch         JBN term where one exists
category      nage | katame | kata | oldschool | ukemi
group         gokyo group (dai-ikkyo…) or mechanics (te/koshi/ashi/sutemi)
flags         [leg, forbidden, added-2017, sutemi, gaeshi, makikomi]
image         { url, author, license }   — CC only
video         { url, source }            — kodokan-youtube | jbn
fact          one cool fact + its source
jbn           { belt, series } | null
status        complete | incomplete
```

## Current status (research snapshot, Dec 2026)

| Category | Names | Video | Picture | Dutch | Fact | Verdict |
|---|---|---|---|---|---|---|
| Nage-waza (68) | ✅ all | ✅ Kodokan playlist | 41/68 — name-free: sheet crops + wiki illustrations (CC BY-SA 3.0) | ⚠️ partial | ⚠️ mostly missing | research |
| Katame-waza (32) | ✅ all | ✅ Kodokan playlist | 2/32 — Hultström (CC BY-SA 3.0) | ✅ JBN terms known | ⚠️ partial | research |
| Kata | ✅ Nage- & Katame-no-kata verified | ⚠️ Kodokan channel has kata videos | ⚠️ | ⚠️ | ⚠️ | research |
| Old-school | ✅ documented | ✅ (leg grabs in playlist) | ⚠️ | n/a | ✅ rule history solid | research |
| Ukemi | ✅ JBN requirements | ⚠️ | ⚠️ | ✅ valbreken | — | research |

Next concrete steps:
1. Pull the Kodokan "100 Techniques" playlist video URLs into the data files
   (the Reddit index is a head start).
2. For each technique, find the Wikipedia article + a CC image; record author.
3. Write the Dutch terms from the JBN belt pages.
4. Fill facts from judo-encyclopedie + name meanings; verify each against a
   reference.
5. Map every technique to its first JBN belt (docs/grading.md has the lists).