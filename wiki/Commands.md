# Commands

All commands start with `sentry` (alias `aquariussentry`). They work wherever proxy commands work: the terminal, the proxy's Discord channel, and in game. Settings changed by commands are saved right away.

## General

| Command | What it does |
|---|---|
| `sentry on` / `sentry off` | Turn the whole plugin on or off |
| `sentry status` | Version, counters (events logged, alerts sent, players in view, maps, catalog size, errors) |
| `sentry recent [count]` | The latest events (default 15, at most 50). Chunk-era events are left out |
| `sentry player <name> [count]` | The latest events blamed on one player |
| `sentry categories` | Every category with its log and alert switches |
| `sentry log <category> on/off` | Stop or start logging a category |

## Zones

| Command | What it does |
|---|---|
| `sentry zone add <name> <radius>` | Square zone centred on the bot (bot must be in game) |
| `sentry zone add <name> <x1> <z1> <x2> <z2>` | Zone between two corners, in the bot's current dimension |
| `sentry zone del <name>` | Remove a zone |
| `sentry zone list` | List zones |

Adding a zone with a name that exists replaces it. See [Zones and away reports](Zones-and-Away-Reports).

## Alerts

| Command | What it does |
|---|---|
| `sentry alerts on/off` | All alerts |
| `sentry alerts zonesOnly on/off` | Only alert inside zones (default on) |
| `sentry alerts category <category> on/off` | Alerts for one category |
| `sentry alerts minConfidence <level>` | `confirmed`, `high`, `medium`, `low` or `unknown` |
| `sentry alerts channel <channel id>` / `off` | Send alerts to their own Discord channel through the proxy's bot (`off` = main channel) |
| `sentry alerts webhook <url>` / `off` | Also send alerts to a Discord webhook |
| `sentry alerts test` | Send a test alert |
| `sentry ignore add/del <player>` | Players who never trigger alerts (still logged) |
| `sentry ignore list` | Show them |

## Tuning

| Command | What it does |
|---|---|
| `sentry reach <blocks>` | How far from a block a player can be and still be blamed (3 to 12, default 6) |
| `sentry self on/off` | Also log what the bot itself does (default off) |
| `sentry unattributed on/off` | Log block changes nobody can be blamed for outside zones too (default off: noisy) |
| `sentry joinLeave on/off` | Log every tab-list join and leave (default off: on 2b2t this is thousands per hour) |
| `sentry deathMessages off/nearby/all` | Log death messages from chat: none, only when the victim or killer is in view (default), or all |
| `sentry maps on/off` | Save map art as PNG files (default on) |

Category names for the commands are case-insensitive: `blocks`, `containers`, `interactions`, `sensors`, `redstone`, `items`, `combat`, `projectiles`, `consumables`, `gear`, `movement`, `entities`, `pets`, `discoveries`, `maps`, `sounds`, `world_events`, `explosions`, `chunks`, `away`, `players`.
