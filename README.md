# LaporKampus

Kotlin Multiplatform coursework for IF25-22017.

## P4 - State and MVVM

Report titles are limited to 40 characters in the ViewModel. Short or blank titles cannot be submitted.

## P5 - Navigation

Five typed destinations use Navigation 2.9.2, aligned with the lifecycle runtime. Bottom tabs preserve their state.

## P6 - REST API

Start the local development server with Python 3:

```powershell
python server/mock_api.py
python -m unittest discover -s server -v
.\gradlew.bat :desktopApp:run
```

The API implements GET /laporan, GET /laporan/{id}, and POST /laporan.
Desktop and iOS simulator default to http://127.0.0.1:18080; Android emulator uses
http://10.0.2.2:18080. Override LAPORKAMPUS_API_URL in the environment (Android also
reads local.properties). HTTP is permitted only in Android debug builds.
Use --delay-ms 1200 --fail-first 1 to exercise loading/error/retry.
Physical devices require a reachable server address; this server is a local exercise fixture.

## P7 - Offline storage and drafts

SQLDelight is the source of truth for the list, details, form, and durable outbox.
Refresh fetches remote data before replacing synchronized rows. Failed uploads remain
pending locally and are retried on refresh with a persistent idempotency key.
Drafts are saved after a 500 ms pause and restored when the form opens. Successful
submission or Hapus draf clears the draft. Desktop stores its database under
~/.laporkampus; mobile targets use application-private storage.
The report schema reserves optional attachment and classification fields for later modules.

## P8 - Photo attachments

Ambil foto bukti requests Android camera permission only when pressed. Denial or
cancellation preserves the form and permits submission without a photo. Desktop
selects JPEG/PNG files, and iOS uses its photo library. Photos are limited to 5 MB,
stored with drafts/reports, and included in the REST submission.
Native permission dialogs require manual device checks; iOS execution requires macOS/Xcode.

## P9 - Structured Gemini assistance

Set GEMINI_API_KEY locally to enable Gemini; otherwise the screen explicitly uses
demo suggestions. GEMINI_MODEL overrides the model. Keys never belong in Git.
The request uses a JSON schema for category, building, urgency, and reason.
Pakai di form only prefills editable fields; the user still submits the report.
Abaikan removes the suggestion and preserves the description.

Ten reference cases and a labelled demo result are in evaluasi/. Demo accuracy is
not Gemini accuracy. Run live evaluation only after configuring a local key:

```powershell
.\gradlew.bat :shared:jvmTest --tests "*EvaluationTest*" -PrunGeminiEvaluation=true
```

## Build

Use the checked-in Gradle Wrapper, configured JDK 21 toolchain, and Android SDK 37.
On macOS/Linux, use ./gradlew. In restricted Windows environments, append
'-Pkotlin.compiler.execution.strategy=in-process' in PowerShell.
