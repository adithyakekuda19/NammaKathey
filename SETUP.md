# READ THIS FIRST — Before opening in Android Studio

This project is delivered without the `gradle-wrapper.jar` file
(it's a binary that can't be committed as text). You need to
generate it once before opening the project. **It takes 30 seconds.**

## Easiest way (recommended)

1. **Open Android Studio.**
2. `File` → `New` → `Import Project` (or `Open`) → select this `NammaKathey` folder.
3. Android Studio will detect the missing wrapper and offer to fix it. Accept.

If Studio doesn't auto-fix:

## Manual way (one command in terminal)

You need Gradle installed system-wide for this single one-time step.

```bash
cd NammaKathey
gradle wrapper --gradle-version 8.2
```

This creates `gradle/wrapper/gradle-wrapper.jar`. After that, you never
need system-Gradle again — `./gradlew` will use the wrapper.

If you don't have Gradle installed:

- **Mac:** `brew install gradle`
- **Linux:** `sudo apt-get install gradle`
- **Windows:** Download from https://gradle.org/install/

OR just install Android Studio — it bundles a copy of Gradle internally
that it can use to bootstrap the wrapper for you.

## After that

Open in Android Studio, click ▶ Run, and you're done.
See `README.md` for full feature documentation.
