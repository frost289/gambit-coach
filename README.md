# Gambit Coach

Offline chess game review app built with Kotlin and Compose.

## Features

- PGN import on Linux, Windows, and Android
- Stockfish SF19 UCI analysis integration
- Evaluation graph and move navigation
- Move classifications and Levy-inspired coach commentary modes
- Local recurring-mistake memory and JSON backup export
- Android APK and desktop JAR build support

## Requirements

- JDK 17+
- Android SDK API 35
- Stockfish SF19 (downloaded by `scripts/setup-stockfish.sh`)

## Run

```bash
./scripts/setup-stockfish.sh
./gradlew :desktopApp:run
./gradlew :androidApp:assembleDebug
```

Desktop output: `desktopApp/build/compose/jars/`

Android output: `androidApp/build/outputs/apk/debug/androidApp-debug.apk`

## Tests

```bash
./gradlew test
```

## License

Source GPLv3. Stockfish binaries are distributed under the GNU GPLv3.
