# VIA — Project Context for Claude

> This file is read automatically by Claude Code at the start of every session, on any machine.
> Keep it in sync with the code. If code and this file disagree, the code wins — then fix this file.

---

## 1. Project Identity & Target User
- **App:** VIA (`com.example.via`) — an accessible Android audio player in Kotlin for an elderly, almost fully blind, Hebrew-speaking user (a friend's grandfather; he can only distinguish colors and light).
- **Core UX principle:** Zero visual dependency. Every interaction gives immediate haptic feedback (`vibrate()`) and clear Hebrew spoken/audio feedback. Never add dialogs, toast-only feedback, or visual-only error states to the **main-screen** flows. (Toasts/dialogs are fine inside the admin screens — those are for the developer.)
- **Orientation:** Portrait-locked (`SCREEN_ORIENTATION_PORTRAIT`).
- **Admin mode:** Hidden `DevFragment` overlay, opened by 7 rapid taps (<750ms apart) on the Red button. A spoken warning plays, then 5 beeps (1s each); the developer must tap a randomly-placed "stay" button (`button6`) before the beeps end, otherwise the overlay closes back to the main screen.
- **Help contact named in TTS:** ירדן.

---

## 2. Collaboration Rules
- **Developer:** Software Engineering student with a systems mindset — wants to understand *why* things happen under the hood (Android lifecycle, Doze, thread/connection pools, Media3 bindings).
- **Respect mode switches:**
  - "Figure it out myself / what to Google / guide me" → conceptual steps, architecture guidance, search keywords ONLY. **No copy-paste code.**
  - "Copy-paste code / surgical fix" → complete, clean, drop-in code. **Do not refactor, rename, or touch unrelated code, comments or formatting.**
- **Communication:** Direct, concrete, pragmatic. No filler, no cheerleading, no long theory unless asked.
- **Comment voice:** Keep the developer's existing casual comments as they are (e.g. "media player shit", "kinda shitty solution… idc"). Don't sanitize them.

### Git (the developer does ALL git operations)
- **Claude never runs `git commit`, `git push`, `git pull`, or creates branches.** Claude only edits files. The developer commits, pushes and pulls themselves.
- **`master` only.** No feature branches.
- **Never stage:** `.idea/deploymentTargetSelector.xml` (per-machine emulator choice), `local.properties`, or anything containing secrets.
- When asked for a commit message, output one copy-pasteable block in the repo's existing style (see §3).

---

## 3. Commit Message Style (match `git log`)
```
fix: Resolve background idle freeze, token expiry, and service leaks

- MainActivity: Added a 3-hour TTL and HTTP 401 invalidation to DropboxAuth to prevent silent failures from expired Dropbox tokens after long idle periods.
- PlaybackService: Fixed local player shadowing in onCreate() so ExoPlayer and MediaSession release cleanly in onDestroy().
- FileLoggingTree: Added try/catch protection and a 2MB file size cap for app_logs.txt.
- Bumped app version in version.properties.
```
- **Title:** `<type>: <Summary In Title-ish Case>` — types used: `feat:`, `fix:`, `Refactor:`, `perf:`, `UX:`. Prefer lowercase `feat:` / `fix:` for new commits.
- **Body:** blank line, then one bullet per change. Either `- FileName: what changed and why` or `• **Label**: what changed and why`. Use backticks for identifiers.
- Mention `version.properties` bumps when they're included.

---

## 4. Machines & Environment
- **Two Windows machines, both Android Studio:** main PC and a laptop. Same repo on both, synced only through GitHub (`BaldGaming/VIA`, public).
- **Toolchain:** AGP 9.0.0, Gradle 9.3.1, JBR/JDK 21 (bytecode target 21, source/target compat 11), compileSdk/targetSdk 36, minSdk 26. Emulator: Samsung A56 AVD.
- **Claude cannot build or run the app** in a cloud session (no Android SDK). The developer builds and tests in Android Studio. Prefer local Claude Code sessions opened on the project folder.
- **Workflow:** `git pull` when sitting down at a machine → work → build/test → commit → `git push` before leaving.
- **`app/version.properties` is tracked and auto-bumps** PATCH (and rolls into MINOR after 9) on every `assemble`/`bundle` build that isn't the Run button. Always pull before building an APK and commit the bump, or the machines collide. `majorVersion` (currently 3) in `app/build.gradle.kts` is manual. APK name: `via_v<major>.<minor>.<patch>-<type>.apk`.
- **Signing:** the target phone has an APK installed. Both machines must sign with the **same** `debug.keystore` (`%USERPROFILE%\.android\debug.keystore`), otherwise a new APK won't install over the old one and uninstalling wipes all local progress (`via_prefs`) and the TTS cache.
- **`local.properties`** (gitignored, per machine): `sdk.dir` + `DROPBOX_CLIENT_ID`, `DROPBOX_CLIENT_SECRET`, `DROPBOX_REFRESH_TOKEN`, `AZURE_TTS_KEY`, `AZURE_TTS_REGION`. Injected into `BuildConfig` by `app/build.gradle.kts`. Backed up in the developer's password manager.

---

## 5. Coding Style & Conventions
- **Stack:** Kotlin, View/XML layouts with `findViewById`, Media3 (`ExoPlayer` + `MediaSessionService` + `MediaController`), Retrofit 3 + OkHttp + Gson, Coroutines (`lifecycleScope`), Timber, ShawnLin `NumberPicker`.
- **Formatting:** 4-space indent, Kotlin official style (`.idea/codeStyles`), standard brace placement. Preserve section banners (`// --- ... ---`), KDoc block labels (`/** Play logic */`), and inline comments that explain *why*.
- **Comments:** short line above the code, starting with a verb ("Pauses the player…", "Checks if…").
- **Logging (mandatory):**
  - Always `Timber.d/i/w/e`, **never** `android.util.Log` for logging.
  - Prefix every message so logs stay greppable: `VIA_System:`, `VIA_Button:`, `VIA_Audio:`, `VIA_TTS:`, `VIA_Dropbox:`, `VIA_Index:`, `VIA_Sync:`, `VIA_Auth:`, `VIA_Instructions:`, `VIA_Screen:`, `VIA_Service:`, `VIA_Admin:`.
- **Hebrew TTS strings:** Keep niqqud, odd spellings (e.g. `חזרתא` — deliberate pronunciation tweaks) and the SSML pause variables (`$dot` = 1200ms, `$comma` = 600ms) exactly as they are. Any change to a string changes `text.hashCode()`, which invalidates the cached Azure `.wav` and burns quota. A prefetched string must be **character-identical** to the spoken one.
- **Secrets:** Only via `BuildConfig`. Never hardcode, log or print them.

---

## 6. Architecture Map
- **`ViaApplication.kt`** (registered in the manifest): plants `Timber.DebugTree()` + `FileLoggingTree`; installs a global uncaught-exception handler that logs the fatal crash via `Timber.e` and then delegates to Android's default handler.
- **`FileLoggingTree.kt`:** appends `[dd/MM/yyyy HH:mm:ss] [LEVEL] message` (prefixed with `tag:` only when set via `Timber.tag()`) to `filesDir/app_logs.txt`; wrapped in try/catch; deletes the file when it exceeds 2 MB.
- **`ApiService.kt`:** Retrofit interface + Dropbox/Azure data classes (`listFolder`, `getTemporaryLink`, `refreshAccessToken`, `getAzureTTS`, `uploadFile`, `deleteFile`, `downloadIndex`).
- **`MainActivity.kt`:** 6 buttons, `audioQueue`, `channelsMap`, `MediaController` lifecycle, TTS, Dropbox sync, and the `DropboxAuth` object (bottom of file).
  - **Networking:** one shared `OkHttpClient` (15s timeouts, `retryOnConnectionFailure(true)`) behind 3 Retrofit services built once in `onCreate()`: `apiService` (`api.dropboxapi.com`), `contentApiService` (`content.dropboxapi.com`), `azureApiService` (`<region>.tts.speech.microsoft.com/cognitiveservices/`).
  - **Dropbox library (`/via_audio`):** `.mp3/.wav/.aac/.m4a`, sorted by the first number in the filename. Channel = first number `/ 100`, valid range `10..99` (e.g. `1019` → channel 10). Channel names parsed from `/via_audio/index.txt` (lines with a 4-digit number). Heard status mirrored to Dropbox as empty sibling `.h` files (upload/delete; Hebrew in the `Dropbox-API-Arg` header is `\uXXXX`-escaped). `.h` files are kept out of `audioQueue`, but `refreshLibrary()` reads them back: a marker sets `heard_<path>` = true locally (add-only, never un-marks).
  - **TTS:** Azure Neural `he-IL-AvriNeural`, `<prosody rate="+10%">`, output `riff-24khz-16bit-mono-pcm`, cached forever in `cacheDir/tts_cache/<text.hashCode()>.wav` (no eviction, to protect the 500k chars/month quota; usage counted in `tts_char_count`, only after a successful Azure response). Fallback: offline Android `TextToSpeech` (`he`).
  - **Prefetch (`updateSlidingWindow`)**: ±15 tracks around `currentAudioIndex` (3 title variants each) + channel announcements + static UI strings.
  - **Playback:** every `MediaItem` carries its Dropbox path as `mediaId`. `savePlaybackPosition()` saves `last_pos_<mediaId>` (3s rewound) for the track actually **loaded in the player**, never for the one the UI points at, and does nothing if nothing is loaded. It runs from `pauseAudio()` (which also saves `last_active_index`), from `onIsPlayingChanged(false)` (any pause source: Green, headphones, notification, Assistant, buffering, errors), and every 15s from `progressJob`. A finished track's position is reset to 0 on `STATE_ENDED`. `playAudio()` restores via `setMediaItem(item, startPositionMs)` (one command, not a separate `seekTo()`). `exitAppWorkflow()` does a `commit = true` write before `exitProcess(0)`, because `prefs.edit {}` writes to disk asynchronously and would be cut off. Transient audio-focus loss still rewinds 3s and saves on its own. `progressJob` auto-marks heard: ≤30m → 92%, 30–60m → 95%, >60m → 98%. `STATE_ENDED` marks heard and auto-advances to the next unheard track (announces it, then auto-plays). Stream errors (bad HTTP / network / timeout / unspecified) → save position and re-fetch a fresh Dropbox link.
  - **SoundPool:** `R.raw.end_jingle_0` after title reads, `R.raw.admin_beep_sfx` for admin beeps, `R.raw.heard_jingle` before an already-heard title (`speak(..., withHeardJingle = true)` plays it, waits its length — measured once in `onCreate()` via `MediaMetadataRetriever` — then speaks, as a cancellable `ttsJob`). (`end_jingle_1..6` exist but are unused.)
  - **Daily tip** (`checkAndPlayDailyInstructions`, on `onResume`): one random button tip per logical day; day rolls over at 04:00.
  - **Wake:** `PARTIAL_WAKE_LOCK` (4h cap) while playing; `FLAG_KEEP_SCREEN_ON` only while TTS speaks.
  - **System back:** double-tap within 2s exits (`finish()`). The first press vibrates and speaks "לחיצה נוספת על חזור תסגור את האפליקציה" (no Toast).
- **`PlaybackService.kt`** (`foregroundServiceType="mediaPlayback"`): `MediaSessionService` with `ExoPlayer` (`USAGE_MEDIA`, `AUDIO_CONTENT_TYPE_MUSIC`, handles audio focus, `WAKE_MODE_NETWORK`, `setSkipSilenceEnabled(true)`, constant-bitrate seeking enabled via `DefaultExtractorsFactory` so MP3s without a Xing/VBRI header stay seekable) + `MediaSession`.
- **`DevFragment.kt`:** admin hub — toolbar, 6-button grid with info (ⓘ) dialogs, pagination row (not wired), and a child `FragmentContainerView` for sub-screens. Handles layered back navigation and a TTS gag if the dev exits mid-warning. Vibrates when the admin timer runs out. Every sub-screen's toolbar arrow pops it via `parentFragmentManager.popBackStack()`, and every sub-screen root is `clickable` so taps can't fall through to the grid.
- **`AudioFragment.kt`:** ShawnLin `NumberPicker` with values `(1..400) / 20f` → `"0.05"`…`"20.0"` (default index 19 = 1.0x). Save button persists to `AudioPrefs` and applies `PlaybackParameters` immediately. The picker only supports global `textColor` and center `selectedTextColor`. `tts_number_picker` exists in the layout but isn't wired.
- **`LogsFragment.kt`:** shows the last 1000 entries of `app_logs.txt` (read on `Dispatchers.IO`), separated by blank lines; continuation lines such as stack traces stay with their entry. "Clear Logs" button: tap shows a hint Toast, long press deletes the file.
- **`AdminFragment.kt`:** base class of `DevFragment` and every admin sub-screen. `onGetLayoutInflater()` inflates with a context whose `fontScale` is locked to 1.0, so the admin screens ignore the phone's font-size setting (the target phone runs at max font size); the main screen still follows it. Use `fixedFontContext()` for dialogs too. New admin screens must extend `AdminFragment`, not `Fragment`. Samsung "Screen zoom" (density) is not overridden.
- **`StatisticsFragment`** (file is `statisticsFragment.kt`): shows this month's Azure TTS usage from `tts_month` / `tts_char_count`.
- **Empty stubs (toolbar only):** `FileManagementFragment`, `FileMarkingFragment`, `OfflineFragment`.

---

## 7. Main Screen Button Map (Do Not Break)
| Button ID | Color | Tap | Long Press | Dual-Hold |
|---|---|---|---|---|
| `button1` | Green | Play / Pause | Toggle heard (local + `.h` sync) | — |
| `button` | Red | Read current title (+ jingle) / 7 fast taps → Admin | Read full button guide | — |
| `button3` | Blue | Next channel (first unheard in it) | no-op alone | **Blue + Yellow:** manual library refresh |
| `button2` | Yellow | Previous channel (first unheard in it) | Reset current track to 0:00 | **Yellow + Blue:** manual library refresh |
| `button5` | Pink | Next file | Next unheard file (wraps around) | **Pink + White:** save & kill app (`exitProcess(0)`) |
| `button4` | White | Previous file | Jump to index 0 | **White + Pink:** save & kill app |

---

## 8. SharedPreferences Keys
- **`via_prefs`:** `last_active_index`, `last_pos_<path>`, `heard_<path>`, `last_known_count`, `tts_month`, `tts_char_count`, `last_instruction_date`
- **`AudioPrefs`:** `saved_exo_index` (Int, default 19), `saved_exo_speed` (Float, default 1.0f)
- **`LogPrefs`:** no longer used (old `saved_logs` / `last_log_date` values may still sit on the device).

---

## 9. Critical Invariants (Do Not Regress)
Most of these came from fixing a ~2-hour idle/Doze freeze:
1. **`DropboxAuth` TTL:** access tokens expire proactively after 3h (`TOKEN_LIFETIME_MS`); call `invalidateToken()` on HTTP 401. Never cache indefinitely. Always pass `apiService` (`api.dropboxapi.com`), never `contentApiService`, into `getValidToken()`.
2. **`MediaController` lifetime:** bind in `onStart()` only if not already connected, **keep it connected through `onStop()`**, and release + null it in `onDestroy()`. The controller's listener owns track-end handling, stream-error recovery, auto-heard and position saving, so dropping it in `onStop()` (the old behaviour) silently disabled all of that whenever the screen turned off. Still handle `onDisconnected`, and auto-reconnect via `pendingPlaybackAfterReconnect` if Play is tapped while disconnected.
3. **No `isVoiceBusy` / `isRefreshing` deadlock:** reset `isVoiceBusy = false` when cancelling TTS, in `fallbackTts` `onError`, and in `voicePlayer` `setOnErrorListener`. Keep timeout caps on the `while (isVoiceBusy)` loops in `refreshLibrary()`. `isRefreshing` is released in `finally`.
4. **Process-death guards:** clamp `currentAudioIndex` after sorting `audioQueue`; check `currentAudioIndex in audioQueue.indices` before indexing in playback callbacks, `playAudio()`, `pauseAudio()`.
5. **Single `OkHttpClient`:** never build Retrofit inside loops, `onResume()` or per-request functions.
6. **`PlaybackService` cleanup:** never shadow the `player` property with a local in `onCreate()`; release and null both `player` and `mediaSession` in `onDestroy()`.
7. **Crash handler:** the global uncaught-exception handler must log **and** delegate to the default handler. An empty handler swallows crashes and leaves the app frozen with nothing in the logs.

---

## 10. Known Issues (not fixed yet)
- `listFolder` ignores Dropbox's `has_more` / cursor, so a very large `/via_audio` (roughly 2000+ entries, `.h` markers included) would be silently truncated.
- Un-marking a file deletes its `.h` asynchronously; if that delete fails (offline) or a refresh lands first, the next `refreshLibrary()` re-marks it as heard.

---

## 11. Active TODOs
- Wire `tts_number_picker` in `AudioFragment` and apply the saved speed to both Azure SSML `<prosody rate="...">` and offline `fallbackTts` (see `// TODO: Add an update for the tts speed` in `MainActivity.connectMediaController()`). Note: changing the prosody rate changes the SSML, not the cache key — cached `.wav` files would keep the old speed unless the key includes the rate.
- Implement File Management, File Marking, Offline Mode and Statistics admin screens.
- Monitor `app_logs.txt` from field testing on the target device to confirm the 2-hour idle freeze is resolved.
- Verify on the A56 with the screen off: a track ending announces "הקובץ הסתיים" and auto-plays the next one (playback starts from the background, which recent Android versions restrict), and a stream error recovers on its own.
- Set the target phone's battery mode for VIA to "Unrestricted".
