# BigMUSOLS

A personal strength-training app for Android that builds a fresh workout every time, from the equipment you actually own.

- **Offline.** BigMUSOLS has no internet permission at all. Everything stays on your phone.
- **No ads, no accounts, no analytics, no cloud.** Android's automatic cloud backup is turned off for this app.
- **Free and open source** under the [GNU General Public License, version 3](LICENSE) or later.

## Features

Done:

- Exercise library (about 250 exercises: strength, cardio, warm-up moves, stretches and yoga), with search and filters by type and muscle
- Your equipment: what you own, down to the bar weight, plates and kettlebells. It opens on first launch, starting from the author's home gym, so change it to match yours. Later it lives in Settings
- Workouts built on demand: pick a focus (Chest, Back, Shoulders, Arms, Legs, Core, Upper, Lower or Full Body), a length (30 minutes by default) and a format (supersets, circuit or straight sets). Swap any exercise, or build another
- A warm-up before, and three stretches or yoga poses after
- A black theme with your choice of highlight: orange, purple, green or lime

Planned:

- Weight and reps for every set; when an exercise comes up again, you see what you lifted last time
- A plate helper that tells you which plates to load
- HIIT mode (40 seconds on, 20 off)
- Workout history
- Backup and restore to a file

## Building

### What you need

- [Android Studio](https://developer.android.com/studio), current stable version. It includes the Android SDK and a Java runtime.
- An Android phone running Android 8.0 or newer, or the emulator that comes with Android Studio.

### In Android Studio

1. **File → Open** and choose the `bigmusols` folder.
2. Wait for the "Gradle sync" bar at the bottom to finish. The first sync downloads Gradle and the libraries, which takes a few minutes.
3. Choose a device in the toolbar dropdown and press the green **Run ▶** button.

### From the command line

Android Studio creates `local.properties` with your SDK path. If you build without ever opening Android Studio, create it yourself:

```
sdk.dir=/home/<you>/Android/Sdk
```

Then run:

```bash
./gradlew assembleDebug        # build the app → app/build/outputs/apk/debug/app-debug.apk
./gradlew test                 # run the unit tests
./gradlew installDebug         # install on a connected phone
```

Gradle runs on JDK 25 (set in `gradle/gradle-daemon-jvm.properties`; Gradle downloads one if none is installed).

Debug builds install as a separate app, **BigMUSOLS (debug)**, so testing never touches the real one.

## Exercise library

The library is `app/src/main/assets/exercises.json`. Most exercises come from [free-exercise-db](https://github.com/yuhonas/free-exercise-db) by yuhonas, which is released into the public domain (the Unlicense). The rest (suspension-strap, glute-band and yoga exercises, and a few others) were written for this app.

## License

Copyright (C) 2026 Julie Gaunt

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See [LICENSE](LICENSE).
