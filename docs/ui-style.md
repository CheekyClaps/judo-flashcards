# UI Style — copied from Dirty Sets

The visual language comes wholesale from the Dirty Sets app
(`~/Projects/dirty training app`). Copy the theme, shapes and components as-is;
only the content and screen flow change.

## Palette — dark blue/purple base, golden accent, time of day

The app is opened in the morning and at night, so the palette follows the clock
instead of the screen. Dark is the daypart-morphed ladder below; light is a
fixed paper-blue ladder with a deep-gold primary (see `lightScheme()` in
`Color.kt`). Light is the default mode; dark and system remain in the theme
dialog. Never pure black.

Four day slots, re-checked every 5 minutes, colours morph over 1.6 s:

| Slot | Hours | Background | Surface | SurfaceHigh | Container | ContainerHigh | Dim |
|---|---|---|---|---|---|---|---|
| dawn | 5–10 | `#15102F` | `#1D1740` | `#272050` | `#231C47` | `#2C2456` | `#120D28` |
| day | 11–16 | `#0B1E36` | `#122A47` | `#1A3557` | `#16304F` | `#1E3A5C` | `#081827` |
| dusk | 17–21 | `#140E2E` | `#1F1742` | `#2A2054` | `#251C4C` | `#2F2660` | `#100B24` |
| night | 22–4 | `#05070F` | `#0C1122` | `#141A31` | `#101527` | `#171D33` | `#03050A` |

Brand constants (exported so screens can hard-match accents):

```
Gold        #F6C24B   primary
GoldDeep    #5C4715   primaryContainer
OnGold      #241A00   onPrimary
Lavender    #AFC2FF   secondary
LavenderDeep #3A4A78  secondaryContainer
PurpleTint  #D0A9FF   tertiary
PurpleDeep  #4A2A6E   tertiaryContainer
TextHi      #EDEAF6   onBackground / onSurface
TextLo      #C3BFCC   onSurfaceVariant
Outline     #6F6B7A
OutlineSoft #453F52   outlineVariant
Warn        #FFB4A8   error
WarnDeep    #6E2F28   onError
```

Scheme assembly: `darkColorScheme(primary = Gold, secondary = Lavender,
tertiary = PurpleTint, …)` with the slot's surface ladder; `surfaceTint = Gold`.

## Shapes — absolute dp, always

| Shape | Value | Use |
|---|---|---|
| Card | `RoundedCornerShape(22.dp)` | every card |
| Notch | `topStart 36 / topEnd 10 / bottomEnd 36 / bottomStart 10.dp` | hero card, diagonal pinch |
| Chip | `RoundedCornerShape(10.dp)` | chips, progress bars |
| Pill | `RoundedCornerShape(percent = 50)` | the one percent shape |

Shape ladder: 8 / 12 / 16 / 22 / 28 / 34 / 40 / 48 dp
(extraSmall … extraExtraLarge, incl. the expressive `largeIncreased` slots).

**Hard rule:** every radius is `.dp`, never the bare-int overload —
`RoundedCornerShape(28)` is *percent* and scales with the card's own height,
which guillotines labels at the corners.

## Theme

- `MaterialExpressiveTheme` + `MotionScheme.expressive()`, no experimental
  opt-ins.
- **material3 pinned to 1.5.0-rc01, above the Compose BOM, on purpose** — the
  BOM's 1.4.0 keeps the expressive layer (`MaterialExpressiveTheme`,
  `MotionScheme`, `Shapes.largeIncreased`…) `internal` and the theme stops
  compiling. Un-pin only with a compile test.
- Typography: default `Typography()`.

## Components (port from `ui/components/Components.kt`)

| Component | What it is |
|---|---|
| `CardShell` | Card + owned content padding (18dp horizontal / 14dp vertical). material3 1.5.0-rc01 `Card` has **no** `contentPadding` — the shell owns the inset. |
| `CircleButton` / `BigStepper` | +/- drawn as **text glyphs** (not icons), 2dp gold ring, squish on press. Core icon set only ships ~49 glyphs; glyphs keep it that way. |
| `LogButton` | the one button that matters: 58dp tall, `extraLargeIncreased` shape, lavender confirmation flash (90ms in / 460ms out), haptic `LongPress`, label budget ~13 characters. Confirmation is the button's own `remember` state, never a token from the caller. |
| `GhostButton` | outline twin, 50dp, transparent container, 1.5dp outline border. |
| `SectionLabel` | 12sp bold, 2sp letter-spacing, `onSurfaceVariant`. |
| `squishScale` | press feedback: scale 0.90, 170ms `EaseOutBack` — controls give way before they commit. |
| `rememberPressed` | shared interaction source for the squish. |

## Hard rules carried over (from Dirty Sets AGENTS.md)

- Screens render state with `store.state.collectAsState()`, never `.value`
  (`.value` doesn't subscribe; stale UI).
- No navigation-compose — tabs wired by hand in `App.kt`.
- No Room/KSP/DataStore — one JSON file via kotlinx.serialization.
- Icons are **drawn, two-tone, never emoji** (Canvas paths in primary /
  onSurfaceVariant).
- A trailing lambda binds only to the last parameter — keep `onClick` last.
- `tween(...)` has no `label` parameter; labels live on
  `animate*AsState(label=)`.

## Adaptation for Judo Flashcards

- Rename `GreaseTheme` → `KodokanTheme` (or keep the name; it's internal).
- Keep palette, shapes, components exactly as above — that *is* the copy.
- New screens:
  - **OVERVIEW** — category grid (nage-waza, ne-waza, kata, old-school, ukemi,
    grade path) as `CardShell`s with the Notch shape for the "continue" card.
  - **TECHNIQUE** — the move card: picture (CC, attributed), kanji + romaji
    large, meaning, video link button (Kodokan/JBN), cool fact section,
    belt chip.
  - **GRADE PATH** — belts as sections, techniques as rows; reuse the
    SETUP-row pattern (whole row clickable, subtitle carries the detail).
- The Dirty Sets "log" verb becomes the learning verb — e.g. `got it` /
  `still learning` — but keep the button's visual language (gold, squish,
  lavender confirmation flash, haptic).
- Time-of-day theme stays: flashcards get opened at 6am and at midnight.
- Verification habit from Dirty Sets: UI changes are verified on the device
  (screenshot + pixel checks), not by eye alone.