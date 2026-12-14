# How blame works

Minecraft never tells a client "Steve broke this block". The server sends "this block is now air" and, separately, things like "Steve swung his arm". For some actions the packet does name the player. For the rest, AquariusSentry matches what changed with who was there, and says how sure it is.

## Confidence levels

| Level | Meaning |
|---|---|
| **CONFIRMED** | The server named the player in the packet. Nothing is guessed. |
| **HIGH** | Exactly one player was in reach, swung their arm at that moment, and was looking at the spot. (Or several were, but one clearly fits better.) |
| **MEDIUM** | Two or more players fit equally well; the best fit is named. Or only one sign (the swing *or* the look) was seen. |
| **LOW** | The only player in reach, but no swing or look was seen. |
| **UNKNOWN** | No player the bot can see was in reach. Logged as "someone". |

## What is CONFIRMED

These come straight from packets that name the player:

- **Picking up items**: the pickup packet names the collector.
- **Hits**: the damage packet names the attacker (and the arrow or trident, for ranged hits).
- **Kills**: a death right after a hit from a named attacker.
- **Thrown things**: pearls, arrows, tridents, fireworks, potions, snowballs, eggs, experience bottles, eyes of ender, wind charges and fishing rods carry their owner in the spawn packet.
- **Totem pops**, **broken armor or tools**, **gear changes**, **elytra flight**, **sleeping**, **riding**: all sent about a specific player.
- **Slow block breaking**: when a block takes time to break, the crack animation packet names the breaker. Blocks broken instantly (most blocks with an Efficiency V pickaxe and Haste II, and things like grass, torches and crops) have no crack animation, so they are matched instead.

## How matching works

When a block changes, the plugin records which players were within 24 blocks at that moment, with their eye position and where they were looking. It waits 150 ms for late packets, then scores each player:

- **In reach**: eye within `reach` blocks of the centre of the block (default 6; survival reach is 4.5 plus some margin for movement and lag). Players further away are not considered.
- **Swing**: an arm swing between 1.5 s before and 0.3 s after the change. Breaking, placing, opening a chest, using a lever or button all swing the arm.
- **Look**: the angle between where they look and the block is small for the distance (about one block of slack, because placing aims at the face of the neighbouring block).

The same matching is used for containers opening, doors and levers, item frames, armor stands, end crystals, bone meal, anvils and other interactions, with the target being the block or entity.

## Things that improve accuracy

- **Break particles.** When a player breaks a block, the server sends break particles to everyone else nearby. Leaves decaying or fire burning a block do not send them. Their presence is recorded as `break_particles: true` and lets the plugin keep a break even when no swing was seen.
- **The bot's own actions** are recognised from what the bot sends (digging, using a block, swinging), so they are never blamed on a nearby player. They are not logged unless you turn on `sentry self on`.
- **Explosions** claim the blocks they destroy, so a creeper or crystal does not get blamed on whoever stands nearby.

## Things that are dropped

Without any evidence (no swing, look, crack animation or particles), these block changes are treated as the world changing by itself and are not logged:

- water, lava, fire, leaves, crops, vines, kelp, snow, redstone wire, pistons moving, and similar
- falling sand and gravel
- stone, cobblestone, obsidian, dirt, grass, concrete, copper, melons, pumpkins appearing (they can form by themselves); their removal is kept inside zones
- any change of state only (a door opening) unless it is a sensor (see [Event reference](Event-Reference#sensors))

## When it gets it wrong

- Two players building side by side: MEDIUM, and the named one may be wrong.
- A player standing still next to a block that a hidden player (out of view range, or behind the bot's view distance) breaks: LOW at best.
- Lag: on a laggy server a swing and its block change can arrive further apart than the window. The look check still works, so the result drops to MEDIUM instead of disappearing.

Use `sentry alerts minConfidence high` if you only want alerts the plugin is sure about.
