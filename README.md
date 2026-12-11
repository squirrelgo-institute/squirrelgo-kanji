# squirrelgo-kanji

SquirrelGo Kanji, part of SquirrelGo Institute.

Build: `cd native && ./gradlew :core:jvmTest :ui:kanji:jvmTest :android:kanji:assembleDebug :desktop:kanji:compileKotlin`

Shared SquirrelGo files come from the `squirrelgo-shared` submodule at `SquirrelGo-Apps/shared`.

## Releases

- `.github/workflows/release.yml` (run by hand) builds `SquirrelGoKanji.apk`, signed with the committed debug key, and attaches it to a draft GitHub release. It never publishes and never touches a tag.
- `.github/workflows/play.yml` (run by hand) sends the Play bundle to closed testing. It needs the repository or organization secrets `UPLOAD_KEYSTORE_BASE64`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD` and `PLAY_SERVICE_ACCOUNT_JSON`, which the owner sets; it stops at its first step without them.
