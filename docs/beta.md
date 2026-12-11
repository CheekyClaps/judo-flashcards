# Beta checklist

The repo stays public through the beta so the in-app update check keeps
reading the GitHub releases and the APK stays referenceable. (The original
plan flipped it private at beta; that is deferred — see item 2.)

## Before beta

1. **Signing**: done — the release variant is signed with a dedicated beta
   keystore OUTSIDE the repo (`~/.judo-cards/release.keystore`, alias
   `judocards`), wired in via `~/.judo-cards/keystore.properties` (mode 600,
   read by `app/build.gradle.kts`). Back up `~/.judo-cards/` — losing it
   means no more updates. The beta key differs from the alpha debug key, so
   beta does NOT install over alphas: uninstall first, which wipes progress
   (`filesDir` store) — warn users.
2. **Repo visibility**: the beta keeps the repo PUBLIC (decided 2026-12-11),
   so the update check keeps working and the APK stays referenceable on
   GitHub. Going private later would pause the update check silently — ship
   those updates through the club channel instead.
3. **Version**: bump `versionCode` + `versionName` in `app/build.gradle.kts`;
   the release tag must be exactly `v<versionName>`.
4. **Permissions**: INTERNET is declared for the update check only. On normal
   Android it is a normal permission, granted at install — nothing to do. On
   GrapheneOS the user enables it once: Settings → Apps → Judo Cards →
   Permissions → Internet. Until then the check silently skips (the deck and
   everything else keep working). Re-check the store listing text mentions it
   if the app ever goes to a store.
5. **Data**: one JSON store (`data/Store.kt`). Same-key installs (beta over
   beta) keep known cards, goals and test history. The alpha→beta step is the
   exception — different key, so uninstall first (item 1), which wipes it.

## Release flow (current)

- `scripts/release.sh` — assembleRelease (signed with the beta keystore in
  `~/.judo-cards/`), copy the APK to `judo-cards-<version>-release.apk`,
  `gh release create v<version> --prerelease`.
- The app checks once per launch; a newer tag opens the update dialog,
  downloads to `filesDir/updates/` and hands the APK to the system installer
  (the user confirms — Android has no silent install path).