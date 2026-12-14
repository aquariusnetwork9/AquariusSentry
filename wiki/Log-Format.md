# Log format

Events are written to `plugins/AquariusSentry/logs/YYYY-MM-DD.jsonl`, one JSON object per line, one file per UTC day. Lines are flushed to disk every second.

## Fields

| Field | Always | Meaning |
|---|---|---|
| `time` | yes | ISO-8601 UTC time the packet arrived |
| `category` | yes | See [Event reference](Event-Reference) |
| `type` | yes | See [Event reference](Event-Reference) |
| `dimension` | when known | `overworld`, `the_nether`, `the_end` |
| `x`, `y`, `z` | when it has a place | Block coordinates, or entity position with decimals |
| `player` | when someone is blamed | Name (from the tab list; the UUID if the name is unknown) |
| `uuid` | when known | Player UUID |
| `confidence` | when someone is blamed | `CONFIRMED`, `HIGH`, `MEDIUM`, `LOW`, `UNKNOWN` ([How blame works](How-Blame-Works)) |
| `reason` | with `confidence` | Why, in words |
| `self` | only if true | The bot did it |
| `msg` | yes | The sentence shown in alerts and `sentry recent` |
| `data` | often | Extra details, depending on the type. `data.zone` is the zone name when it happened in one. `data.distance` is the blamed player's distance in blocks |

## Example

```json
{"time":"2026-12-14T19:02:11.481Z","category":"BLOCKS","type":"block_break","dimension":"overworld","x":103,"y":64,"z":-220,"player":"Steve","uuid":"8667ba71-b85a-4004-af54-457a9734eed7","confidence":"HIGH","reason":"swung and was looking at it, only player in reach","msg":"Steve broke ender_chest","data":{"distance":3.2,"old":"ender_chest","new":"air","break_particles":true,"zone":"base"}}
```

## Reading the logs

The files are plain text, so any tool works. Some examples:

```bash
# everything Steve did today
grep '"player":"Steve"' plugins/AquariusSentry/logs/2026-12-14.jsonl

# all away reports, pretty-printed (needs jq)
cat plugins/AquariusSentry/logs/*.jsonl | jq -c 'select(.type=="changed_while_away")'

# every chunk the bot found to be old (pre-1.13) in the overworld, as "x z"
cat plugins/AquariusSentry/logs/*.jsonl | jq -r 'select(.type=="chunk_era" and .data.era=="old" and .dimension=="overworld") | "\(.data.chunk_x) \(.data.chunk_z)"'
```

Windows PowerShell:

```powershell
Get-Content plugins\AquariusSentry\logs\*.jsonl | ConvertFrom-Json | Where-Object player -eq 'Steve'
```
