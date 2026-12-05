# Claritas

**Focus. Organise. Achieve.**

Professional minimalist productivity app built with **Kotlin + Jetpack Compose**.

## Features

- **Home** – Time, daily progress, today’s tasks, next event
- **Focus** – Clean Pomodoro-style timer with circular progress
- **Tasks** – Professional checklist with Today / Upcoming / All filters
- **Calendar** – Month view + day agenda
- **Notes** – Editorial list with colour accents
- **Settings** – Appearance, notifications, about

Design system follows the provided Claritas redesign brief (Swiss-inspired, restrained palette, no futuristic decoration).

## Tech stack

- Kotlin 2.0
- Jetpack Compose + Material 3
- Room (local persistence)
- Navigation Compose
- Coroutines + Flow
- Single-activity architecture

## Build APK via GitHub Actions

1. Push to `main` (or run the workflow manually).
2. Go to the **Actions** tab of this repository.
3. Open the latest **Build APK** run.
4. Download the artifact `claritas-debug-apk`.

The workflow produces a debug APK that can be installed on any Android 8.0+ device (minSdk 26).

## Local build

```bash
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

## Design tokens

| Token            | Value     |
|------------------|-----------|
| Background       | `#101216` |
| Surface          | `#191D24` |
| Elevated         | `#202630` |
| Primary text     | `#F1F2F4` |
| Secondary text   | `#9A9FA9` |
| Accent           | `#6688D8` |
| Borders          | `#2A303A` |

## License

Private / personal use.
