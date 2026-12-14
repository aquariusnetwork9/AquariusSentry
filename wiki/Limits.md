# Limits

AquariusSentry only knows what the server sends to the bot. These limits come from Minecraft and the server, not from the plugin.

## Distances

- **Block changes** arrive for every loaded chunk (the bot's view distance). This is why sensors and away reports work far beyond where players can be seen.
- **Players and other entities** are only sent within the server's entity tracking range, which is much shorter than the view distance. A player breaking blocks out of that range shows up as "someone".
- **Crack animations** are sent within 32 blocks, **break particles** and most **sounds** within about 16 to 64 blocks, depending on the event.
- **Server-wide events** (wither spawn, dragon death, end portal) reach everyone, unless the server limits them.

## Things the bot never sees

- What is inside chests, barrels, hoppers and other containers it does not open itself.
- Who is reading a sign or looking at a map.
- Anything in chunks the bot has not loaded, and anything at all while the bot is offline. Away reports cover blocks in zones; nothing else is recorded while away.
- Players the server hides (vanish).
- Clicks that change nothing (right-clicking a block with an empty hand).

## Things the server may hide

Servers can strip details from what they send. The plugin logs what arrives:

- Item details on other players and on the ground (enchantments, durability, names, shulker contents) can be removed by the server.
- Server-wide events can be limited to nearby players.

## Things that are guesses

Everything below CONFIRMED in [How blame works](How-Blame-Works). In particular:

- Instant block breaks, placements, container opens and interactions are matched by swing, look and distance.
- `unseen_activity` means "something set off this block". It can be a player out of view, a mob, an item, an arrow, or redstone.
- `new_chunk_hint` and `chunk_era` are based on what is in the chunk. A player placing copper ore in an old chunk makes it look new.

## Load

All the work happens on one background thread. The network thread only copies what it needs from each packet. Scanning a chunk for its era, portals and signs touches every block in it once, when it loads.
