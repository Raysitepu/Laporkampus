# LaporKampus

Kotlin Multiplatform coursework for IF25-22017, covering modules P1-P10.
Reports share one SQLDelight database across the list, detail, form, and offline outbox.

## Module progress

| Module | Implementation |
| --- | --- |
| P1 | Android, JVM, and iOS entry points; platform-specific greetings |
| P2 | Report models, sealed status, null safety, coroutines, Flow, and retained live-coding exercises |
| P3 | Reusable Compose components, collection operations, and lazy lists |
| P4 | StateFlow ViewModels, computed validation, a 40-character title limit, and guarded submission |
| P5 | Five typed destinations, detail IDs, and bottom-tab state restoration |
| P6 | Configurable Ktor client, DTOs, GET/POST, loading/error/retry, and a reproducible local REST server |
| P7 | SQLDelight storage, reactive cached reports, durable upload queue, and automatic draft recovery |
| P8 | Android camera permission/capture, JVM file selection, and an iOS photo-library adapter |
| P9 | Structured Gemini suggestions, explicit demo mode, editable prefill, and ten evaluation cases |
| P10 | Unit, HTTP/database integration, Compose UI, Koin module tests, and Kover verification |

## Run locally

Use the checked-in Gradle Wrapper, the configured JDK 21 toolchain, Android SDK 37,
and Python 3. Python is also used by the real HTTP integration test.

Start the REST server in one terminal:

```powershell
python server/mock_api.py
```

In a second terminal, run Desktop:

```powershell
.\gradlew.bat :desktopApp:run
```

Build Android and install the debug APK on an emulator:

```powershell
.\gradlew.bat :androidApp:assembleDebug
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

On macOS/Linux use `./gradlew`. On macOS, open `iosApp` in Xcode to run iOS.

### REST configuration

| Target | Default API URL | Override |
| --- | --- | --- |
| Desktop | `http://127.0.0.1:18080` | `LAPORKAMPUS_API_URL` environment variable |
| Android emulator | `http://10.0.2.2:18080` | `LAPORKAMPUS_API_URL` in local.properties or build environment |
| iOS simulator | `http://127.0.0.1:18080` | Xcode scheme environment variable `LAPORKAMPUS_API_URL` |

A physical device needs a reachable host address. HTTP is enabled only for Android
**debug** builds; configure an HTTPS endpoint for release builds.
The mock server binds to loopback by default and is a development fixture, not a deployed backend.

Endpoints: `GET /health`, `GET /laporan`, `GET /laporan/{id}`, and `POST /laporan`.
The server validates titles and persists its state in ignored `server/laporkampus-server.json`.
POST requests carry a persistent client ID so retrying an interrupted upload does not create a duplicate.

To exercise loading and retry:

```powershell
python server/mock_api.py --delay-ms 1200 --fail-first 1
```

Stop the server after loading reports to exercise offline mode. Existing reports remain
visible. Submissions are stored locally with a pending label; **Coba lagi** synchronizes
pending uploads before refreshing the cache. An empty offline list still permits creating a report.
The local status buttons in the detail screen are teaching simulations; server refresh can replace those statuses.

### Persistence and drafts

Desktop stores its database at `~/.laporkampus/laporkampus.db`; Android and iOS use
application-private storage. Database files and server state are excluded from Git.
Refresh fetches the server response before replacing synchronized rows. Pending rows are preserved.

Form changes are saved after a 500 ms pause. Reopening the form restores the draft,
including its photo and selections. Successful submission clears the draft; **Hapus draf**
explicitly discards it. New edits take priority over a draft still being loaded.

### Photos and permissions

- Android requests camera permission only after **Ambil foto bukti** is pressed.
  Denying permission or cancelling capture preserves the form and allows sending without a photo.
- Desktop opens a JPEG/PNG file picker. Photos are limited to 5 MB.
- iOS uses the photo library with a purpose description in `Info.plist`.
- Photo bytes stay with the report and are never included in Gemini prompts.

Device checks: grant and deny camera permission, cancel selection, reopen a saved draft,
and submit without a photo. Android camera dialogs and the iOS adapter require native runtime testing.

## Gemini and demo mode

With no key, the UI explicitly labels suggestions as **demo** results produced by a
small deterministic implementation. This permits testing the complete interaction without an account.

For real Gemini requests, set `GEMINI_API_KEY` locally. Android also reads this setting
from ignored `local.properties`; Desktop reads the process environment, and iOS reads the
Xcode scheme environment. Never add real keys to source control.

`GEMINI_MODEL` can override the default `gemini-3.8-flash`.
The adapter sends the key in `x-goog-api-key`, requests `application/json` with
`responseJsonSchema`, validates category/building/urgency, and handles empty or invalid results.
See the [model documentation](https://aistudio.google.com/docs/models/gemini-3.8-flash) and
[structured response contract](https://googleapis.github.io/js-genai/release_docs/interfaces/types.GenerationConfig.html).

The prompt declares a role, shared allowed values, an output format, and examples;
user descriptions are delimited and capped at 2,000 characters. No profile data is added.
**Pakai di form** only fills editable category, location, and urgency fields. It never submits a report.
**Abaikan** removes the suggestion and preserves the description. Users must review every suggestion.

### Evaluation

The ten curated cases in [evaluasi/kasus-gemini.json](evaluasi/kasus-gemini.json) include
normal reports, a typo, missing location, an unrelated question, and an instruction override attempt.
The metric requires category, building, and urgency to match the human reference simultaneously.

- [Demo evaluation](evaluasi/hasil-demo.json): deterministic fixture results, **not Gemini accuracy**.
- Live evaluation requires local credentials and explicit opt-in:

```powershell
.\gradlew.bat :shared:jvmTest --tests "*EvaluationTest*" -PrunGeminiEvaluation=true
```

The live result is written to `shared/build/reports/evaluasi/hasil-live.json` with
model, timestamp, per-case output, and accuracy. A missing or failed response counts as incorrect.
No live score is claimed without this run. Review reasons manually: matching enum values does not
establish factual correctness or resistance to every prompt injection.

## Verification

```powershell
python -m unittest discover -s server -v
.\gradlew.bat :shared:jvmTest :shared:testAndroidHostTest :shared:koverVerify :shared:koverXmlReport :shared:koverHtmlReport :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain
```

If a restricted Windows environment prevents starting the Kotlin compiler daemon, append
`'-Pkotlin.compiler.execution.strategy=in-process'` in PowerShell.

Tests cover form boundaries, draft debounce/recovery, failed and duplicate submission,
SQLite reopen, offline cache/outbox, actual HTTP requests, Gemini response parsing/errors,
Koin resolution, navigation, and interactions with the form, list, and assistant.
Coroutine tests use virtual time and fake sources; UI tests use shared test tags.
The optional live Gemini test is skipped in ordinary runs.

Kover verifies at least 60% line coverage of shared production code, excluding generated
SQLDelight code, Compose singleton helpers, resources, and BuildConfig. It does not
exclude application code merely because it is difficult to test.

Results and platform limitations are recorded in [docs/verification.md](docs/verification.md).
UI-test screenshots below use fixed test data and the demo assistant:

| Valid form | Offline list | Assistant demo |
| --- | --- | --- |
| ![Form](docs/screenshots/form-valid.png) | ![Offline list](docs/screenshots/offline-list.png) | ![Assistant](docs/screenshots/assistant-demo.png) |

Koin dependencies are assembled in `dataModule` and `uiModule` and resolved using
`koinViewModel`. Tests replace the source, draft store, and assistant with isolated fakes.
See the [Koin Compose documentation](https://insert-koin.io/docs/reference/koin-compose/compose/).
