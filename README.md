# AquariusSentry

A [ZenithProxy](https://github.com/rfresh2/ZenithProxy) and AquariusProxy plugin (Minecraft 1.21.4) that logs what players do around your bot and alerts you on Discord.

- Blocks broken, placed and changed, with who probably did it and how sure that is
- Containers opened, items dropped and picked up, hits, kills, totem pops, thrown pearls and other projectiles
- Gear, elytra flights, beds slept in, pets and their owners
- End crystals, item frames, armor stands, boats, chested animals; explosions and their cause
- Signs, banners, player heads, spawners, portals and map art (saved as PNG)
- Pressure plates, tripwires and doors set off with **no player in sight**
- Old and new chunks (generation era) and a liquid-flow new-chunk hint
- **Away reports**: what changed in your base while the bot was offline

Every event is written as one JSON line; important ones (by default, anything inside a zone you mark) go to Discord.

## Quick start

1. Download the jar for your proxy from [Releases](https://github.com/aquariusnetwork9/AquariusSentry/releases):
   - AquariusProxy: `AquariusSentry-<version>.jar`
   - ZenithProxy: `AquariusSentry-Zenith-<version>.jar`
2. Put it in the proxy's `plugins` folder and restart the proxy (`java` release channel, 1.21.4).
3. Stand the bot in your base: `sentry zone add base 64`
4. Check alerts: `sentry alerts test`

## Documentation

See the **[wiki](https://github.com/aquariusnetwork9/AquariusSentry/wiki)** (also in [`wiki/`](wiki/Home.md)):
[Installation](wiki/Installation.md) ·
[Zones and away reports](wiki/Zones-and-Away-Reports.md) ·
[Alerts](wiki/Alerts.md) ·
[Commands](wiki/Commands.md) ·
[How blame works](wiki/How-Blame-Works.md) ·
[Event reference](wiki/Event-Reference.md) ·
[Log format](wiki/Log-Format.md) ·
[Configuration](wiki/Configuration.md) ·
[Limits](wiki/Limits.md) ·
[Building](wiki/Building.md)

## How sure is it?

The server names the player for pickups, hits, kills, thrown things, totem pops, gear and slow block breaking: those are **CONFIRMED**. Everything else (instant breaks, placing, opening chests) is matched by who was in reach, swung their arm and was looking at the spot, and labelled **HIGH**, **MEDIUM**, **LOW** or **UNKNOWN**. See [How blame works](wiki/How-Blame-Works.md).

## Building

```bash
./gradlew build            # needs libs/AquariusProxy.jar and libs/ZenithProxy.jar
./gradlew :aquarius:selfTest
```

One source tree builds both jars; see [Building](wiki/Building.md).
