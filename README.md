# Gambit Coach

Offline chess game review app built with Kotlin and Compose.

## Features

- PGN import on Linux, Windows, and Android
- Stockfish SF19 UCI analysis integration
- Legal move replay with FEN/UCI positions
- Tactical puzzles generated from mistakes and blunders
- Evaluation graph and move navigation
- Move classifications and Levy-inspired coach commentary modes
- Desktop and Android text-to-speech coach readout
- Native Android arm64 Stockfish asset launcher
- Local recurring-mistake memory and JSON backup export
- Android APK, Linux JAR/app, and Windows MSI/EXE packaging support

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

## Windows installers

Run `scripts/package-windows.ps1` from Windows PowerShell with JDK 17 and WiX Toolset installed:

```powershell
.\scripts\package-windows.ps1
```

Output: `desktopApp/build/compose/binaries/main/`

## Tests

```bash
./gradlew test
```

## License

Source GPLv3. Stockfish binaries are distributed under the GNU GPLv3.
