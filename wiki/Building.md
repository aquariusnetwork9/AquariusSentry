# Building from source

## Requirements

- JDK 25 (Gradle downloads it if missing). The jars target Java 21.
- The proxy jars to compile against, in `libs/` (not in the repository):
  - `libs/AquariusProxy.jar`: an AquariusProxy 5.x `java.1.21.4` jar
  - `libs/ZenithProxy.jar`: a ZenithProxy 3.x `java.1.21.4` jar ([releases](https://github.com/rfresh2/ZenithProxy/releases))

  Or point at them: `-Paquarius_jar=/path/AquariusProxy.jar -Pzenith_jar=/path/ZenithProxy.jar`.

## Build

```bash
./gradlew build
```

| Output | For |
|---|---|
| `aquarius/build/libs/AquariusSentry-<version>.jar` | AquariusProxy |
| `zenith/build/libs/AquariusSentry-Zenith-<version>.jar` | ZenithProxy |

## How one source builds for both proxies

The source in `src/main/java` is written against AquariusProxy (`com.aquarius.*`). The `zenith` project copies it and rewrites two things before compiling against ZenithProxy:

| AquariusProxy | ZenithProxy |
|---|---|
| `com.aquarius.` | `com.zenith.` |
| `AquariusProxyPlugin` | `ZenithProxyPlugin` |

Everything the plugin uses exists in both proxies. If a change uses something only one proxy has, the other build fails to compile: that is the check.

## Self test

```bash
./gradlew :aquarius:selfTest
```

Runs offline checks of the logic that needs no server: blame scoring, block rules, state changes, sign text, event filters and alert batching, chunk era, liquid hints, portal finding and away reports. It prints `PASS`/`FAIL` per check.

## Layout

```
src/main/java/com/aquariusnetwork/sentry/
  SentryPlugin.java      entry point
  SentryModule.java      packet hooks (high priority, read-only), events, timers
  SentryConfig.java      settings
  Category.java          categories and their defaults
  command/               the sentry command
  core/                  event log, alerts, hub (worker thread), names
  track/                 swing/crack/self evidence and blame scoring
  watch/                 blocks, entities, world, chunks, explosions
src/selftest/java/       offline checks
wiki/                    these pages
```
