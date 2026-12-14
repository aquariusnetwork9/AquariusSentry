# Installation

## What you need

- ZenithProxy 3.x or AquariusProxy 5.x on the **`java`** release channel for Minecraft **1.21.4**. Plugins do not load on the `linux` (native) channel.
- The matching jar from the [Releases](https://github.com/aquariusnetwork9/AquariusSentry/releases) page:
  - AquariusProxy: `AquariusSentry-<version>.jar`
  - ZenithProxy: `AquariusSentry-Zenith-<version>.jar`

## Install

1. Stop the proxy.
2. Put the jar in the proxy's `plugins` folder (next to `launch_config.json`; create the folder if it is missing).
3. Start the proxy. The log shows:
   ```
   [Plugin] Loading Plugin: aquarius-sentry
   [Plugin.aquarius-sentry] AquariusSentry 1.0.0 loaded (ZenithProxy build)
   ```
4. Type `sentry status` in the terminal (or in Discord with your command prefix) to check it.

You can also install it with the proxy's own command: `plugins download <url of the jar>`, then restart.

## Where it saves things

All paths are inside the proxy's folder.

| Path | What |
|---|---|
| `plugins/config/aquarius-sentry.json` | Settings ([Configuration](Configuration)) |
| `plugins/AquariusSentry/logs/YYYY-MM-DD.jsonl` | The event log, one file per day (UTC) ([Log format](Log-Format)) |
| `plugins/AquariusSentry/maps/map_<id>.png` | Map art the bot has seen |
| `plugins/AquariusSentry/snapshots/<server>/<dimension>/` | Block snapshots of your zones, used for away reports |
| `plugins/AquariusSentry/catalog/<server>.txt` | Things already reported once (signs, portals, chunk eras), so they are not reported again |

The log files grow with activity (a bot that travels or sits in a busy area logs much more than one in a quiet base). Old day files can be deleted at any time.

## First steps after installing

1. Walk the bot to your base and run `sentry zone add base 64`. See [Zones and away reports](Zones-and-Away-Reports).
2. Run `sentry alerts test` to check alerts reach Discord. See [Alerts](Alerts).
3. Add your friends with `sentry ignore add <name>` so they do not trigger alerts.

## Removing it

Stop the proxy, delete the jar from `plugins`, and delete `plugins/AquariusSentry` and `plugins/config/aquarius-sentry.json` if you do not want the data.
