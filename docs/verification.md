# Verification

Recorded on 2026-12-04 on Windows using the repository Gradle Wrapper.

| Check | Result |
| --- | --- |
| JVM tests | 65 passed, 1 skipped, 0 failures |
| Android host tests | 18 passed, 0 failures |
| Python mock-server tests | 3 passed |
| Android debug Kotlin compilation | Passed |
| Desktop Kotlin compilation | Passed |
| Kover line coverage | 901/1334 lines, **67.54%**, minimum 60% passed |
| Demo assistant evaluation | 10/10 reference cases matched; not a Gemini score |

The JVM suite includes ten Compose UI tests, including a full five-screen navigation
flow, form validation/submission, offline list behavior, and assistant prefill/discard.
A separate integration test starts the bundled Python server, sends real Ktor GET/POST
requests, stops the server, and verifies that the cache and pending submission survive.
SQLite reopen tests verify persistent reports, photo bytes, and drafts.

Coverage measures shared production code including retained lesson examples and
platform implementations present in the host reports. Only generated SQLDelight code,
Compose singleton helpers, generated resources, and BuildConfig are excluded.
The full HTML/XML reports are generated under `shared/build/reports/kover/` and are not committed.

## Reproduce

```powershell
python -m unittest discover -s server -v
.\gradlew.bat :shared:jvmTest :shared:testAndroidHostTest :shared:koverVerify :shared:koverXmlReport :shared:koverHtmlReport :androidApp:compileDebugKotlin :desktopApp:compileKotlin '-Pkotlin.compiler.execution.strategy=in-process' --console=plain
```

Machine-readable totals are in [verification.json](verification.json).
Screenshots in [screenshots/](screenshots/) were captured from passing offscreen
Compose tests with fixed fixtures. They are not Android-device screenshots or live Gemini results.

## Remaining environment-dependent checks

- The optional live Gemini test is skipped because `GEMINI_API_KEY` is not configured.
  Its adapter is verified with HTTP contract/error tests. Run the explicit evaluation
  command in the README after configuring a local key to obtain real model accuracy.
- iOS execution/linking is not verified on this Windows host; use macOS and Xcode.
- Camera permission grant/denial and native photo dialogs need manual device checks.
  No Android emulator was connected during this run.

## Debugging

For a failed request, first check `GET /health` and the API URL for the target platform.
An Android emulator uses `10.0.2.2` to reach the development host; physical devices need
a reachable address. Inspect Android Studio Logcat for stack traces without logging API keys
or photo contents. UI error messages intentionally omit raw server response bodies.
For test failures, read the first failing test in `shared/build/reports/tests/jvmTest/index.html`;
use the fake source or MockEngine to reproduce failures without a network connection.
