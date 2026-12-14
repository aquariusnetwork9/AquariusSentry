# AquariusSentry

AquariusSentry is a plugin for **ZenithProxy** and **AquariusProxy** (Minecraft 1.21.4, `java` release channel). It watches everything the bot can see and writes it down:

- blocks broken, placed and changed, and who probably did it
- chests, barrels, shulkers and ender chests being opened
- items dropped, thrown, picked up, and valuable items lying around
- hits, kills, totem pops, pearls, arrows, fireworks
- gear changes, elytra flights, sleeping in beds, riding
- end crystals, item frames, armor stands, boats, chested animals
- pets and their owners, signs, banners, player heads, spawners, portals, map art
- explosions and what caused them
- pressure plates, tripwires and doors triggered while **no player is in sight**
- whether a chunk was generated before or after 2b2t's world updates
- blocks that changed inside your base **while the bot was offline**

Everything goes into a log file. The important things (by default: anything that happens inside a zone you marked) are also sent to Discord.

## Start here

1. [Installation](Installation)
2. [Zones and away reports](Zones-and-Away-Reports): mark your base, this is where the plugin is most useful
3. [Alerts](Alerts): Discord channel or webhook
4. [Commands](Commands)

## Reference

- [How blame works](How-Blame-Works): what CONFIRMED, HIGH, MEDIUM, LOW and UNKNOWN mean
- [Event reference](Event-Reference): every category and event type
- [Log format](Log-Format): the JSON lines file
- [Configuration](Configuration): every setting in the config file
- [Limits](Limits): what the bot can and cannot see
- [Building from source](Building)

## Two jars, one plugin

| Your proxy | Download |
|---|---|
| AquariusProxy 5.x (`java.1.21.4`) | `AquariusSentry-<version>.jar` |
| ZenithProxy 3.x (`java.1.21.4`) | `AquariusSentry-Zenith-<version>.jar` |

Both are built from the same source and behave the same. Install only the one that matches your proxy.
