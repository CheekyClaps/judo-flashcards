# Beta checklist

The repo is public during alpha so the in-app update check can read the
GitHub releases. Beta flips that around.

## Before beta

1. **Signing**: generate a release keystore OUTSIDE the repo
   (`~/.judo-cards/release.keystore`), add a `signingConfigs.release`
   reading it from a git-ignored `keystore.properties`, and release the
   release build. Alpha installs are debug-signed: switching keys means
   uninstall first, which wipes progress (`filesDir` store) — warn users.
2. **Repo visibility**: `gh repo edit CheekyClaps/judo-flashcards --visibility
   private`. The update check then fails silently (by design); ship beta
   updates through the club channel or a public release page instead.
3. **Version**: bump `versionCode` + `versionName` in `app/build.gradle.kts`;
   the release tag must be exactly `v<versionName>`.
4. **Permissions**: INTERNET is declared for the update check only. On normal
   Android it is a normal permission, granted at install — nothing to do. On
   GrapheneOS the user enables it once: Settings → Apps → Judo Cards →
   Permissions → Internet. Until then the check silently skips (the deck and
   everything else keep working). Re-check the store listing text mentions it
   if the app ever goes to a store.
5. **Data**: one JSON store (`data/Store.kt`); confirm a beta install over an
   alpha keeps known cards, goals and test history (same package, same key).

## Alpha flow (current)

- `scripts/release.sh` — assembleDebug, copy the APK to
  `judo-cards-<version>-debug.apk`, `gh release create v<version> --prerelease`.
- The app checks once per launch; a newer tag opens the update dialog,
  downloads to `filesDir/updates/` and hands the APK to the system installer
  (the user confirms — Android has no silent install path).