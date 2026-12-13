# Judo Flashcards

A flashcard app to learn the Japanese names of judo techniques — and to discover
the techniques you don't know yet.

## Goal

- Learn every technique by its Japanese name (romaji + kanji).
- "Checkout" flow: browse categories and find moves you haven't learned yet.
- Clear pictures, in the style shown on Wikipedia (Wikimedia Commons, CC-licensed).
- Video references from the official Kodokan YouTube channel (all 100 techniques).
- Dutch grading context: what the Judo Bond Nederland (JBN) expects per belt.
- Categories: nage-waza, ne-waza/katame-waza, kata, old-school judo (leg grabs), ukemi.
- **A category is only published when it is complete** — every reference material
  present for every technique in it (see `docs/categories.md`).
- Opening a move in the overview shows cool knowledge about the move.

## Docs

| file | what's in it |
|---|---|
| `docs/techniques.md` | The moves: full Kodokan catalog (68 nage-waza, 32 katame-waza, forbidden, leg grabs, kata, ukemi) with kanji and meanings |
| `docs/references.md` | The libraries: every source (Kodokan site + YouTube, Wikipedia/Commons, JBN, Judo Encyclopedie) and what it provides |
| `docs/categories.md` | App categories, the completeness rule, and the technique data model |
| `docs/grading.md` | JBN belt system and the official technique requirements per kyu grade |
| `docs/ui-style.md` | The UI style copied from the Dirty Sets app (palette, shapes, components, hard rules) |

## Status

Beta **v0.4.0**, built and running on device (Pixel 8a, Android 17). Kotlin +
Jetpack Compose + Material 3 Expressive, the Dirty Sets theme and component set
(`docs/ui-style.md`). No backend: the deck ships in the APK, progress and test
history live in one JSON file in app-private storage.

What's in the beta:

- **Home** — progress (known / 112), a did-you-know section (top-15 throws by
  weight class, legends, grip fighting), sensei goals (up to 5 checklists), and
  theme / language / credits.
- **Flashcards** — deck per belt (cumulative, JBN mapping) plus a distinct 1e-dan
  deck for the waza beyond the kyu exams, a category filter, skip-known and
  shuffle; tap to flip (picture → kanji/romaji + a fact).
- **Reference** — all 112 cards with search, multi-select categories, belt and
  1e-dan filters and old-school (leg grabs / banned / retired); a card shows the
  knowledge panel, legend examples and Wikipedia / YouTube links.
- **Test** — multiple choice, 15 / 50 / 100 questions, belt-scoped, with
  per-belt grading and a review list of the ones you missed.
- **Goals** — a named checklist per colour band (a preselection you can toggle),
  a searchable move list, and extend / delete.

Data: 112 cards = 68 nage-waza (5 Gokyo groups + 8 habukareta + 20 shinmeisho),
32 katame-waza, 5 ukemi, 7 kata. Belt mapping from `docs/grading.md` (JBN kyu
exam guidelines); waza the kyu exams never ask for are graded 1e dan (the
beyond-kyu study set). Guarded by unit tests in `app/src/test/`.

Next steps:

1. SRS-style reordering of the flashcard deck (currently plain order).
2. More did-you-know topics as the section grows.

## Download

The latest beta APK lives on the releases page:
**https://github.com/CheekyClaps/judo-flashcards/releases**

Sideload it (the system installer asks once for "install unknown apps" if it
has not been granted). The beta is signed with a dedicated key, so it does
NOT install over the earlier alpha builds — uninstall the alpha first (that
wipes progress). On normal Android the INTERNET permission for the update
check is granted at install; on GrapheneOS enable it once in the app's
settings.

## Build & run

```sh
scripts/build.sh    # assemble the debug APK (cached Gradle, no wrapper needed)
scripts/test.sh     # JVM unit tests
scripts/install.sh  # build + install + launch on the connected phone
```

Requires an Android SDK (`~/Android/Sdk`) and, for install, a phone with USB
debugging on. Stack: AGP 9.5 / Kotlin 2.4 / Compose BOM 2026.09 / minSdk 26.

**GrapheneOS notes:** the hardened Vanadium WebView cannot render YouTube's
player at all (black embed, degraded watch page, dead touches), so there is
no in-app player; the `youtube` chip opens the video in the browser instead.
The app's only network traffic is the update check against the GitHub
releases; every content link opens via an intent. On normal Android that
permission is granted at install; on GrapheneOS enable Internet for the app
once in its settings.

The UI is English + Dutch (per-app language switch on the home screen), and
builds check GitHub releases for a newer version and offer to download and
install it.

## Research notes

- Official technique list: Kodokan "Names of Judo Techniques" (100 waza:
  68 nage + 32 katame, 2017 revision). Cross-checked against Wikipedia's
  "List of Kodokan judo techniques" and the British Judo IJF/Kodokan
  classification PDF.
- Kodokan YouTube channel: https://www.youtube.com/channel/UCtF6tu7GuZYkZzht5MIv8UQ
  — "KODOKAN × IJF ACADEMY 100 Techniques" playlist covers every official technique.
- JBN kyu exam guidelines (official PDF, Nationale Graden Commissie, 16 Nov 2000):
  https://jbn.nl/media/6245-Kyu-Examenrichtlijnen-judo
- Nage-no-kata and Katame-no-kata contents verified against the Kodokan kata
  textbook PDFs (kodokan.org).

## License

The code, docs and scripts are **all rights reserved** — see `LICENSE`. The
source is public for transparency and for building the app for your own use;
reusing or redistributing it needs permission. The bundled pictures are
third-party CC-licensed media and keep their own licenses and attributions
(see `LICENSE` and `scripts/credits.json`).

## Thanks

- **Kodokan** — for the mastery and the examples. The Kodokan is the best in
  the world, and the time and effort they take to show it to the world is
  extraordinary: their demonstrations are the clearly best examples of the
  techniques on the internet.
- **The artists** — Michael Hultström (CC BY-SA 3.0) for the illustrations,
  and the Wikipedia / Wikimedia Commons contributors (CC BY / CC BY-SA / CC0 /
  public domain) for the example photos. Every picture's author and licence is
  shown on its card and tracked in `scripts/credits.json`.
- **judo club Norg and Bas, our sensei** — special thanks.
- **JBN (Judo Bond Nederland)** — the kyu exam guidelines behind the belt
  mapping and the grading context.