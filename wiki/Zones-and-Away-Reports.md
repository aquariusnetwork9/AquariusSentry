# Zones and away reports

A **zone** is a box you care about, usually a base or a stash. Zones do three things:

1. **Alerts.** By default only events inside a zone are sent to Discord. Everything else is still logged.
2. **Unexplained changes are kept.** Outside zones, a block that disappears with no player near it is dropped as noise. Inside a zone it is logged as "someone broke ...".
3. **Away reports.** The plugin saves a snapshot of every zone chunk. When the bot loads that chunk again (after a reconnect, a restart, or coming back from somewhere), it compares and reports every block that changed while it was not watching.

## Adding a zone

Stand the bot in the middle of the base and run:

```
sentry zone add base 64
```

That makes a square from 64 blocks west/north to 64 blocks east/south of the bot, full height, in the bot's current dimension.

Or give two corners (in the bot's current dimension):

```
sentry zone add stash -1200 3400 -1100 3500
```

Other commands:

```
sentry zone list
sentry zone del stash
```

To limit the height, or turn off alerts or away reports for one zone, edit `minY`, `maxY`, `alerts` and `awayDiff` in the config file ([Configuration](Configuration)).

## Away reports

The first time each zone chunk loads after you add the zone, the plugin saves a baseline (logged as `baseline`, never alerted). From then on:

- When a zone chunk **unloads** (the bot walks away), its current blocks are saved.
- Every **2 minutes**, the loaded zone chunks are saved.
- On **disconnect**, **dimension change** and **plugin shutdown**, the loaded zone chunks are saved.
- When a zone chunk **loads**, it is compared with the last save. Every block inside the zone that is now a different block is counted.

The report looks like this:

```
AWAY base: 23 blocks changed while the bot was away (chunk 12,-4); broken: 17 obsidian, 3 ender_chest; placed: 3 tnt
```

The log entry has the full list (up to 200 spots with coordinates, old block and new block) and the time of the last save.

What is left out, so growing crops and flowing water do not flood the report:

- Blocks that change by themselves: water, lava, fire, leaves, crops, vines, kelp, snow and similar.
- Changes of state only (a door opened, a furnace lit): only a change to a **different block** counts.
- For blocks the world can create by itself (stone, cobblestone, obsidian from lava and water; dirt and grass spreading; concrete hardening; copper ageing; melons and pumpkins growing), only **removals** are reported.
- Sand and gravel that fell.

### Things to know

- Changes made in the last minutes before a disconnect, which the bot already saw live, can show up again in the next away report (the bot only saves every 2 minutes).
- Snapshots are per server address, so a bot that connects to two servers keeps them apart.
- A snapshot is the whole chunk column, gzip-compressed, one file per chunk. Large zones use more disk space; nothing is kept in memory between saves.
