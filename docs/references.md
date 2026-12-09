# Reference Libraries & Sources

Everything the app draws material from, what each source provides, and the
licensing rails.

## 1. Kodokan — the source of truth

- **Official site:** https://www.kodokan.org (JP) / https://www.kodokan.org/en/ (EN)
  - Techniques: https://www.kodokan.org/en/techniques/
  - Kata textbook (official PDFs): https://www.kodokan.org/en/techniques/kata/textbook/
    - Nage-no-Kata, Katame-no-Kata, Kime-no-Kata, Ju-no-Kata,
      Kodokan Goshin-Jutsu, Itsutsu-no-Kata, Koshiki-no-Kata
- **Official YouTube channel** (launched May 2020, Kodokan × IJF Academy):
  https://www.youtube.com/channel/UCtF6tu7GuZYkZzht5MIv8UQ
  - **"100 Techniques" playlist** — short videos of all 100 official techniques,
    published twice a week through 2020–2021, plus kata (incl. Kodomo-no-kata):
    https://www.youtube.com/playlist?list=PLtz539PTepc16H2iu5F3Q3D7_He1EYlIQ
  - A Reddit user indexed all 100 video links with dates:
    https://www.reddit.com/r/judo/comments/ofeodr/100_judo_techniques_from_kodokan_20202021
  - This is the **video reference for every technique card**.
- Kodokan "Definitions of Judo Techniques" PDF (01.10.2022) — official
  definitions; linked from Kodokan Global (kdkjd.org).
- Kodokan Global: https://kdkjd.org — technique list page (currently redirects
  to kodokan.org; re-check when building the data files).
- kodokanjudoinstitute.org — "Names of Judo Techniques" PDF (the list Wikipedia
  cites). **Currently unreachable** — use Wikipedia + British Judo PDF instead.

## 2. Wikipedia / Wikimedia Commons — pictures

- List of Kodokan judo techniques:
  https://en.wikipedia.org/wiki/List_of_Kodokan_judo_techniques
  (cites the Kodokan; the base of our `techniques.md` catalog)
- List of judo techniques (full classification with kanji):
  https://en.wikipedia.org/wiki/List_of_judo_techniques
- Individual technique articles — most carry a photo:
  `/wiki/O_goshi`, `/wiki/Uchi_mata`, `/wiki/Hadaka-jime`, …
- **Gokyo-no-waza sheet** (the 40 Gokyo techniques, illustration + name per
  cell): https://commons.wikimedia.org/wiki/File:Gokyo-no-waza.jpg
  — Mhultstrom, **CC BY-SA 3.0**. Saved as `docs/images/Gokyo-no-waza.jpg`.
  `scripts/slice_gokyo.py` cuts it into 40 illustration-only cards in
  `app/src/main/assets/techniques/<id>.jpg`: the printed name and the sheet's
  embedded license caption are cropped out, so the crops are safe on the
  flashcard front. Attribution is carried in-app (home screen) and here.
- **Individual illustrations** — the same artist's per-technique drawings from
  the Wikipedia technique articles (`File:Uchimata-illustration_(cropped).jpg`
  & co., Michael Hultström, CC BY-SA 3.0).
  `scripts/fetch_wiki_illustrations.py` resolves every technique id to its
  article, checks the artist + license on Commons and downloads the Hultström
  ones over the sheet crops for the same techniques. Name-free pictures are
  what let the illustration sit on the **front** of the flashcard; the answer
  (kanji, romaji, meaning, the fact) stays on the back.
- Wikimedia Commons categories (image pools):
  - https://commons.wikimedia.org/wiki/Category:Judo_techniques
  - https://commons.wikimedia.org/wiki/Category:Judo_Nage-waza
- Images are **CC BY / CC BY-SA**: usable with attribution. The app must credit
  authors; bundle only CC-licensed images or self-drawn illustrations.

## 3. Judo Bond Nederland (JBN) — Dutch grading

- Techniques per belt (videos + images, "Kyuposter: De weg naar de zwarte band"):
  https://jbn.nl/kenniscentrum/technieken/judotechnieken
  - per belt: https://jbn.nl/witte-band · /gele-band · /oranje-band ·
    /groene-band · /blauwe-band · /bruine-band · /zwarte-band
- **Kyu exam guidelines (official PDF):**
  https://jbn.nl/media/6245-Kyu-Examenrichtlijnen-judo
  (Nationale Graden Commissie Judo, 16 november 2000 — the current official doc)
- Graduation system: https://jbn.nl/judo-graduaties
- Dan exams: https://jbn.nl/danexamens-judo
- Kata: https://jbn.nl/kata-judo
- Jeugdreglement 2026 (youth rules, technique bans per age):
  https://jbn-judolink.nl/source/PDF%20Jeugdjudo%20nieuwe%20regels%202026.pdf

## 4. Judo Encyclopedie (NL) — richest Dutch source

- https://www.judo-encyclopedie.nl — "de meest uitgebreide bron over judo in Nederland"
- Per-technique pages in Dutch with photos/videos: nage-waza (koshi/te/ashi/
  sutemi), katame-waza (osaekomi/shime/kansetsu), beginsituaties (uke kame,
  uke harabai, tori aomuke…), Kodokan kata, dan examens 1e–6e dan on video.
- **License: © JINDO Doetinchem — all photos and texts are copyrighted.**
  Use as reference/verification only. Do not scrape images or texts into the app.

## 5. Other useful sources

- judovideo.net — video index of Kodokan techniques (linked from Wikipedia).
- judoroo.com/techniques — technique browser with official Kodokan videos.
- judo-encyclopedia.com — English technical descriptions (e.g. the
  kuchiki-taoshi page: biomechanics, rule status, kata legality).
- myjudoapp.com/reference/kodokan-judo-techniques — 100-technique list with
  mechanics classification (te/koshi/ashi/ma-sutemi/yoko-sutemi) per technique.
- British Judo — IJF/Kodokan classification PDF:
  https://www.britishjudo.org.uk/wp-content/uploads/2025/06/IJF-Kodokan-Classification-of-Judo.pdf
- judogroessen.nl/over-judo/banden — club page linking the JBN guidelines +
  per-belt video pages.
- antongeesink.nl — "Judo-vaardigheidseisen 2023" PDF (club-level requirements
  doc, useful for the Dutch pedagogical throw classification).

## 6. Source → app need mapping

| App need | Source |
|---|---|
| Japanese name + kanji | Kodokan list / Wikipedia |
| English meaning | Kodokan / Wikipedia |
| Dutch term | JBN PDF + JBN belt pages (worpen, houdgrepen, verwurgingen, armklemmen) |
| Picture | Wikipedia / Wikimedia Commons (CC, with attribution) |
| Video | Kodokan YouTube "100 Techniques" playlist; JBN belt videos |
| Cool fact | judo-encyclopedie, name meanings, rule history (see techniques.md) |
| Belt association | JBN Kyu-Examenrichtlijnen (docs/grading.md) |
| Kata contents | Kodokan kata textbook PDFs (verified for Nage- & Katame-no-kata) |

## 7. Licensing rails for the app

- **Wikipedia/Commons images:** CC BY / CC BY-SA — attribution required;
  share-alike applies to derivatives. Store author + license per image.
- **Kodokan videos:** © Kodokan / IJF Academy — link or embed only, never
  download/rehost.
- **JBN videos:** © JBN — link only.
- **Judo Encyclopedie:** © JINDO — reference only, no scraping.
- Rule of thumb: the app bundles only CC-licensed or self-drawn images; every
  other asset is a link out.