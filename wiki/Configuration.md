# Configuration

Settings live in `plugins/config/aquarius-sentry.json`. Most can be changed with [commands](Commands); the rest by editing the file while the proxy is stopped (the proxy rewrites the file from memory when it saves, so edits made while it runs can be lost).

| Setting | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Master switch (`sentry on/off`) |
| `reach` | `6.0` | Max distance from a player's eyes to a block's centre to blame them (`sentry reach`) |
| `logSelf` | `false` | Log the bot's own actions (`sentry self`) |
| `logUnattributedOutsideZones` | `false` | Log block changes nobody can be blamed for outside zones (`sentry unattributed`) |
| `log` | all `true` | Per category: log it or not (`sentry log`) |
| `ignorePlayers` | `[]` | Lower-case names that never trigger alerts (`sentry ignore`) |
| `tablistJoinLeave` | `false` | Log every join and leave (`sentry joinLeave`) |
| `deathMessages` | `"nearby"` | `off`, `nearby` or `all` (`sentry deathMessages`) |
| `saveMaps` | `true` | Save map art as PNG (`sentry maps`) |
| `sounds` | see file | Sound names logged under SOUNDS. An entry matches a sound with that exact name or ending in it, e.g. `block.beacon.activate` |
| `notableEntities` | see file | Entity types logged under ENTITIES, lower case, e.g. `end_crystal`, `oak_chest_boat` |
| `alerts.enabled` | `true` | Alerts on or off (`sentry alerts on/off`) |
| `alerts.zonesOnly` | `true` | Only alert inside zones (`sentry alerts zonesOnly`) |
| `alerts.intervalSeconds` | `15` | Batch window for alerts (minimum 5) |
| `alerts.proxyDiscord` | `true` | Send alerts through the proxy's Discord bot |
| `alerts.channelId` | `""` | Channel id for alerts; empty = the proxy's main channel (`sentry alerts channel`) |
| `alerts.webhookUrl` | `""` | Discord webhook for alerts (`sentry alerts webhook`) |
| `alerts.minConfidence` | `"LOW"` | Lowest confidence that alerts (`sentry alerts minConfidence`) |
| `alerts.categories` | see [Alerts](Alerts) | Per category: alert or not (`sentry alerts category`) |
| `zones` | `[]` | Zones (`sentry zone add/del/list`) |

## Zone fields

```json
{
  "name": "base",
  "dimension": "overworld",
  "minX": -100, "minZ": 200, "maxX": 100, "maxZ": 400,
  "minY": -64, "maxY": 320,
  "alerts": true,
  "awayDiff": true
}
```

`dimension` is `overworld`, `the_nether` or `the_end`. `alerts: false` keeps the zone for logging and away reports but sends no alerts from it. `awayDiff: false` turns off snapshots and away reports for it.
