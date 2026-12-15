# Alerts

Alerts are short Discord messages about events that matter. They are batched: everything from the last 15 seconds goes into one embed, and identical lines are merged with a count (`Steve broke netherrack ×37`). Some events are sent after 3 seconds instead of 15: away reports, server-wide events and sensor triggers with nobody in sight.

## Where alerts go

- **The proxy's Discord bot**, if it is set up and running (`discord` command in the proxy). By default alerts go to the proxy's main channel. To give them **their own channel**:
  ```
  sentry alerts channel <channel id>
  sentry alerts channel off
  ```
  Get the id in Discord with Settings > Advanced > Developer Mode on, then right-click the channel > Copy Channel ID. The proxy's bot must be in that server and allowed to see and post in the channel. If it cannot find the channel, alerts go to the main channel instead and the proxy log says why. `sentry status` shows which channel is in use. Turn off posting through the proxy's bot entirely with `"proxyDiscord": false` in the config.
- **A Discord webhook**, if you set one. This works without the proxy's Discord bot, even in another server:
  ```
  sentry alerts webhook https://discord.com/api/webhooks/...
  sentry alerts webhook off
  ```
  The webhook URL is only stored in the config file and is not echoed back.

Check it works with `sentry alerts test`.

## What is alerted

An event is alerted only if all of these are true:

1. Alerts are on (`sentry alerts on`).
2. Its category has alerts on. Defaults: **BLOCKS, CONTAINERS, SENSORS, ENTITIES, WORLD_EVENTS, EXPLOSIONS, AWAY** on, the rest off. Change with `sentry alerts category <category> on/off`; see them all with `sentry categories`.
3. It happened inside a zone with alerts on, unless you turned that off with `sentry alerts zonesOnly off`. World events (wither spawn, dragon death, end portal) are always alerted because they have no zone.
4. The player is not on the ignore list (`sentry ignore add <name>`).
5. It was not done by the bot itself.
6. If someone is blamed, the confidence is at least `minConfidence` (default LOW, so everything with a name). Set it with `sentry alerts minConfidence high` to only get alerts when the plugin is sure. See [How blame works](How-Blame-Works).
7. The event type is not one that is only logged. These are never alerted: container closes, pistons and note blocks, sensors set off while a player is in sight, players leaving view, gear changes, elytra take-off and landing, eating and drinking, pets, discoveries, chunk eras, projectiles, pearl landings, hits on ordinary mobs, fight summaries, items lying on the ground, sounds, baselines, and notable entities that merely came into view (withers and ender dragons excepted). Placed entities (a crystal, an item frame) are alerted.

## Examples

```
BLOCKS Steve broke ender_chest @ 103 64 -220 [base] (high)
CONTAINERS Steve opened chest @ 101 64 -218 [base] (high)
SENSORS stone_pressure_plate changed (powered: false→true) with no player in sight: a player, mob or item is there @ 96 64 -230 [base]
AWAY base: 23 blocks changed while the bot was away (chunk 6,-14); broken: 17 obsidian, 3 ender_chest @ 100 63 -221 [base]
EXPLOSIONS explosion (end crystal), crystal placed by Alex, probably set off by Alex, 14 blocks destroyed @ 98 65 -215 [base] (medium)
```
