# Event reference

Every event has a **category** (what you switch on and off) and a **type** (what exactly happened). Types marked *log only* are never alerted.

## BLOCKS

| Type | When |
|---|---|
| `block_break` | A block became air (or water, for waterlogged spots). `data.break_particles` is set when break particles were seen |
| `block_place` | A block appeared where there was air or water |
| `block_replace` | One block turned into another |
| `planted` | A crop, sapling, sugar cane, cactus, kelp, mushroom, fungus or similar was placed |
| `tilled` | Dirt or grass turned into farmland |
| `path` | Turned into a dirt path |
| `stripped` | A log or stem was stripped |
| `waxed` | Copper was waxed |
| `bucket_pour` | A water or lava source appeared next to a player who swung and looked (needs HIGH or MEDIUM) |
| `bucket_fill` | A source block was scooped up |
| `fire_lit` | Fire was started by a player |

Data: `old`, `new` (block names).

## CONTAINERS

| Type | When |
|---|---|
| `container_open` | A chest, trapped chest, ender chest, shulker box or barrel was opened. `data.viewers` = how many are looking in |
| `container_close` | The last viewer closed it (*log only*) |

## INTERACTIONS

| Type | When |
|---|---|
| `interaction` | A door, trapdoor, fence gate, lever, button, repeater, comparator, note block (tuned), cake, candle, campfire, respawn anchor, lectern, jukebox, bed, end portal frame, composter, beehive, chiseled bookshelf or bell was used by a player in reach. Also bone meal, anvils, grindstones, smithing tables, waxing and scraping copper, putting out fire and brushing, from level events |
| `sign_edit` | Text on a sign changed |

## SENSORS

Blocks that change because something touched them: pressure plates, tripwires and hooks, sculk sensors and shriekers, doors, trapdoors, fence gates, levers, buttons, barrels, lecterns.

| Type | When |
|---|---|
| `unseen_activity` | One of them was set off and **no player was within 16 blocks of it in the bot's view**. A player out of view range, a mob, or an item is there |
| `sensor_seen` | Same, but a player was in view; `data.nearest_player` (*log only*) |

The same spot is reported at most every 10 seconds. Turning off (a plate going back to unpowered) is not reported, except doors, which report both open and close.

Build tripwires or pressure plates around your stash and the bot will tell you when something walks into them, even out of its view range: block changes are sent for the whole loaded area, while players are only visible within a much smaller distance.

## REDSTONE

`piston`, `note_block` (*log only*): fired at a spot. Each spot at most once every 30 seconds.

## ITEMS

| Type | When |
|---|---|
| `pickup` | A player picked up an item, arrow or trident (CONFIRMED). `data.item` |
| `drop` | An item appeared at a player's eye height inside their body: they dropped or threw it. HIGH if it flew where they were looking |
| `death_drops` | Items that spilled from a player who just died, as one event with the list |
| `item_on_ground` | A notable item came into view lying on the ground: shulker boxes with contents, named items, elytras, totems, enchanted golden apples, netherite, beacons, dragon eggs and heads, nether stars, maces, maps, written books, player heads, end crystals (*log only*, once per item) |

Item descriptions include the count, custom name, enchantments and the contents of shulker boxes (`1x shulker_box {12x diamond_block, 1x totem_of_undying}`), when the server sends them.

## COMBAT

| Type | When |
|---|---|
| `attack` | First hit of a fight: attacker, victim, weapon (CONFIRMED). Fights between players, and players hitting pets or named mobs. A player hitting ordinary mobs gives one *log only* line per mob type per minute and no fight tracking. The bot's own fights are not tracked unless `sentry self on` |
| `fight_summary` | A fight went quiet for 30 s: number of hits and how long (*log only*) |
| `kill` | A player or named/tamed mob died within 15 s of a hit by a player. Weapon = what the killer held or the projectile |
| `death` | Same, with no recent attacker |
| `totem_pop` | A player popped a totem, with a count for the session |

## PROJECTILES

`projectile`: a player threw or shot something. `data.projectile`, `data.motion`. Fireworks are reported at most every 10 s per player (elytra boosting), arrows, snowballs and eggs every 3 s.
`pearl_gone`: a tracked player's ender pearl landed or left view, with its last position (*log only*).

## CONSUMABLES (*log only*)

`eat`, `drink`, `shield`, `use`: a player held the use button with an item. Eating and drinking need at least 1.2 s of use.

## GEAR (*log only*)

`gear_change`: armor or off-hand changed after the player was first seen. Changes in wear (durability) are ignored; totem refills are reported at most every 30 s.
`item_broke`: a player's armor or tool broke.

The full gear when a player comes into view is in `player_seen` (PLAYERS).

## MOVEMENT

| Type | When |
|---|---|
| `elytra_start`, `elytra_stop` | Started gliding; stopped after more than 5 s (*log only*) |
| `sleep` | Went to bed. The position is **the bed** |
| `invisible`, `visible` | Became invisible or visible again |
| `mount`, `dismount` | Got on or off a boat, horse, minecart... (*log only*) |

## ENTITIES

Types listed in `notableEntities` in the config (by default end crystals, item frames, armor stands, paintings, minecarts, boats and rafts, donkeys, mules, llamas, TNT, withers, ender dragons, lightning).

| Type | When |
|---|---|
| `entity_placed` | Appeared next to a player who swung and looked at it |
| `entity_seen` | Came into view (once per entity per session; *log only* except withers and ender dragons) |
| `entity_broken` | Removed next to a player who swung and looked at it |
| `frame_put`, `frame_take`, `frame_swap` | An item frame's contents changed |
| `armor_stand` | Gear put on or taken off an armor stand |
| `chest_on_animal` | A chest was put on a donkey, mule or llama |
| `named_mob` | A mob with a name tag came into view (once; *log only*) |

## PETS (*log only*)

`pet`: a tamed animal whose owner the server sends (wolves, cats and parrots; other tamable animals when the server includes their owner). `data.owner` (name if they are online, else the UUID). `fox_trusts` for foxes. `tamed`: something was tamed just now.

## DISCOVERIES (*log only*, once ever per server)

| Type | When |
|---|---|
| `sign` | Sign text (front and back) found in a loaded chunk, or written just now (then with blame) |
| `player_head` | A player head, with whose head it is |
| `banner` | A banner with a custom name or patterns |
| `spawner` | A mob spawner and its mob |
| `portal` | A nether portal, end portal, end gateway or end portal frame block in a chunk |
| `pearl_no_owner` | An ender pearl whose owner is not in view; "not moving" usually means a stasis chamber |

## MAPS (*log only*)

`map_seen`: a map's picture arrived (maps in item frames send their picture to everyone nearby). Saved to `plugins/AquariusSentry/maps/map_<id>.png`, updated as more of it arrives.

## SOUNDS (*log only*)

`sound`, `entity_sound`: one of the sounds in the `sounds` config list played (enchanting, beacon activation, respawn anchor, conduit, elytra equipped, level up, thunder, wither spawn...). Same sound at the same spot at most every 3 s.

## WORLD_EVENTS

`world_event`: wither spawned, ender dragon died, end portal opened, end gateway appeared. When `data.broadcast` is true the server sent it to everyone online, with the exact position. Servers can turn this off; if they do, you only get these near the bot.

## EXPLOSIONS

`explosion`: where, what was at the centre (`end_crystal`, `tnt`, `tnt_minecart`, `creeper`, `fireball`, `wither_skull`, `wither`, wind charges, a bed, a respawn anchor, or `unknown`), how many blocks it destroyed, who placed the crystal (if the bot saw it placed) and who probably set it off (crystals, beds, anchors).

## CHUNKS (*log only*, not shown in `sentry recent`)

| Type | When |
|---|---|
| `chunk_era` | Once per chunk ever. **Overworld:** `new` if a block that only generates since Minecraft 1.13+ (copper ore, amethyst, calcite, dripstone, moss, glow lichen, kelp, seagrass, bamboo, coral, mud, mangrove, cherry, sculk...) exists at y 0 or above; otherwise `old`. **Nether:** `new` if a 1.16+ block exists (blackstone, basalt, nylium, soul soil, nether gold ore, ancient debris...). `data.marker` names the block that decided it |
| `new_chunk_hint` | Liquid started flowing in a chunk that had no flowing liquid when it loaded. In a chunk that was loaded before, liquids have already settled, so this usually means the chunk was generated just now |

Only y 0 and above is checked in the overworld. On 2b2t, "old" means the chunk was generated while the server still ran 1.12.

## AWAY

`changed_while_away`: see [Zones and away reports](Zones-and-Away-Reports). `baseline`: the first snapshot of a zone chunk (*log only*).

## PLAYERS

| Type | When |
|---|---|
| `player_seen` | A player came into view: ping, gamemode (if not survival), position and full gear (*log only*) |
| `player_left` | They left view, with how long they were seen (*log only*) |
| `gamemode` | A player's gamemode changed |
| `join`, `leave` | Tab-list joins and leaves, only with `sentry joinLeave on` (*log only*) |
| `death_message` | A death message from chat, parsed by the proxy (victim, killer, weapon). By default only when the victim or killer is in view |
