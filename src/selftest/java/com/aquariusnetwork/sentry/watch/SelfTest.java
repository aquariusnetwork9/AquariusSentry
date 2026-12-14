package com.aquariusnetwork.sentry.watch;

import com.aquarius.mc.block.Block;
import com.aquarius.mc.block.BlockRegistry;
import com.aquarius.mc.block.properties.api.BlockStateProperties;
import com.aquarius.feature.player.World;
import com.aquariusnetwork.sentry.SentryConfig;
import com.aquariusnetwork.sentry.SentryPlugin;
import com.aquariusnetwork.sentry.core.Attribution;
import com.aquariusnetwork.sentry.core.Confidence;
import com.aquariusnetwork.sentry.core.Hub;
import com.aquariusnetwork.sentry.core.Names;
import com.aquariusnetwork.sentry.core.SentryEvent;
import com.aquariusnetwork.sentry.track.Attributor;
import com.aquariusnetwork.sentry.track.Cand;
import com.aquariusnetwork.sentry.track.Tracker;
import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.ListTag;
import com.viaversion.nbt.tag.StringTag;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.ChunkSection;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.DataPalette;
import org.geysermc.mcprotocollib.protocol.data.game.chunk.PalettedWorldState;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.aquarius.Globals.BLOCK_DATA;

/**
 * Offline checks of the logic that does not need a server: blame, block rules, state phrases, sign text,
 * event filters and alert batching, chunk era, liquid hint and away snapshots. Run: ./gradlew :aquarius:selfTest
 */
public final class SelfTest {
    private static int pass, fail;

    private static void check(String name, boolean ok, Object detail) {
        if (ok) pass++;
        else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + (ok ? "" : "  -> " + detail));
    }

    public static void main(String[] args) throws Exception {
        SentryConfig cfg = new SentryConfig();
        cfg.normalize();
        cfg.alerts.proxyDiscord = false;
        SentryConfig.Zone zone = new SentryConfig.Zone();
        zone.name = "base";
        zone.dimension = "overworld";
        zone.minX = 0;
        zone.minZ = 0;
        zone.maxX = 31;
        zone.maxZ = 31;
        cfg.zones.add(zone);
        SentryPlugin.CONFIG = cfg;

        rules();
        attributor();
        states();
        nbt();
        Hub hub = new Hub();
        hubAndAlerts(hub);
        blocks(hub);
        chunks(hub);
        hub.shutdown();
        System.out.println();
        System.out.println(pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }

    static int state(String block) {
        Block b = BlockRegistry.REGISTRY.get(block);
        if (b == null) throw new IllegalStateException("no block " + block);
        return b.minStateId();
    }

    static void rules() {
        check("noise: oak_leaves", BlockRules.noise("oak_leaves"), null);
        check("noise: water", BlockRules.noise("water"), null);
        check("not noise: obsidian", !BlockRules.noise("obsidian"), null);
        check("maybeNatural: obsidian", BlockRules.maybeNatural("obsidian"), null);
        check("not maybeNatural: ender_chest", !BlockRules.maybeNatural("ender_chest"), null);
        check("falling: gravel", BlockRules.falling("gravel"), null);
        check("plant: oak_sapling", BlockRules.plant("oak_sapling"), null);
        check("sensor: stone_pressure_plate", BlockRules.presenceSensor("stone_pressure_plate"), null);
        check("container: shulker", BlockRules.containerBlockEvent("red_shulker_box"), null);
    }

    static Cand cand(int id, String name, double x, double eyeY, double z, float yaw, float pitch) {
        double[] l = Tracker.look(yaw, pitch);
        return new Cand(id, name, UUID.nameUUIDFromBytes(name.getBytes()), false, x, eyeY, z, l[0], l[1], l[2], eyeY - 1.62);
    }

    static void attributor() {
        long now = System.currentTimeMillis();
        Tracker t = new Tracker();
        // block at 0,64,3; player at 0.5,64,0.5 eye 65.62 looking +z and a bit down
        Cand a = cand(1, "Alice", 0.5, 65.62, 0.5, 0f, 25f);
        t.swing(1, now - 200);
        Attribution r = Attributor.blame(t, List.of(a), 0.5, 64.5, 3.5, now, 6, 1500, 300);
        check("blame: one player swinging and looking = HIGH", r.confidence() == Confidence.HIGH && "Alice".equals(r.name()), r);

        Cand b = cand(2, "Bob", 1.5, 65.62, 0.5, 0f, 25f);
        t.swing(2, now - 100);
        r = Attributor.blame(t, List.of(a, b), 0.5, 64.5, 3.5, now, 6, 1500, 300);
        check("blame: two players both swinging and looking = MEDIUM", r.confidence() == Confidence.MEDIUM, r);

        Cand c = cand(3, "Carol", 0.5, 65.62, 0.5, 180f, 0f);
        r = Attributor.blame(t, List.of(c), 0.5, 64.5, 3.5, now, 6, 1500, 300);
        check("blame: only player, facing away, no swing = LOW", r.confidence() == Confidence.LOW, r);

        Cand d = cand(4, "Dave", 20.5, 65.62, 0.5, 0f, 0f);
        r = Attributor.blame(t, List.of(d), 0.5, 64.5, 3.5, now, 6, 1500, 300);
        check("blame: nobody in reach = UNKNOWN", r.confidence() == Confidence.UNKNOWN && r.name() == null, r);

        r = Attributor.blame(t, List.of(a), 0.5, 64.5, 3.5, now + 5000, 6, 1500, 300);
        check("blame: old swing does not count (looking only) = MEDIUM", r.confidence() == Confidence.MEDIUM, r);

        t.cracking(5, 6, 7, 42, now);
        check("tracker: crack animation remembered", t.cracker(5, 6, 7, now + 1000, 30_000) == 42, null);
        t.selfUse(10, 64, 10, now);
        check("tracker: block placed against a used face counts as self", t.selfActed(10, 65, 10, now + 100, 2000), null);
        check("tracker: unrelated block is not self", !t.selfActed(15, 65, 10, now + 100, 2000), null);
    }

    static void states() {
        Block door = BlockRegistry.REGISTRY.get("oak_door");
        int closed = -1, open = -1;
        for (int s = door.minStateId(); s <= door.maxStateId(); s++) {
            Boolean o = World.getBlockStateProperty(s, BlockStateProperties.OPEN);
            if (Boolean.FALSE.equals(o) && closed < 0) closed = s;
        }
        for (int s = door.minStateId(); s <= door.maxStateId(); s++) {
            Map<String, String[]> ch = Names.stateChanges(closed, s);
            if (ch.size() == 1 && ch.containsKey("open")) open = s;
        }
        check("states: found closed and open oak_door states", closed >= 0 && open >= 0, closed + "/" + open);
        Map<String, String[]> ch = Names.stateChanges(closed, open);
        check("states: diff is open false->true", ch.size() == 1 && "true".equals(ch.get("open")[1]), Names.stateDiff(closed, open));
        check("phrase: opened oak_door", "opened oak_door".equals(BlockWatcher.phrase("oak_door", ch)), BlockWatcher.phrase("oak_door", ch));
        check("phrase: closing is reported too", "closed oak_door".equals(BlockWatcher.phrase("oak_door", Names.stateChanges(open, closed))), null);
        check("states: water source offset 0", Names.stateOffset(state("water")) == 0, null);
        check("states: flowing water offset 1", Names.stateOffset(state("water") + 1) == 1, null);
        check("names: block name", "obsidian".equals(Names.blockName(state("obsidian"))), Names.blockName(state("obsidian")));
    }

    static void nbt() {
        CompoundTag sign = new CompoundTag();
        CompoundTag front = new CompoundTag();
        ListTag<StringTag> msgs = new ListTag<>(StringTag.class);
        msgs.add(new StringTag("\"Hello\""));
        msgs.add(new StringTag("{\"text\":\"World\"}"));
        msgs.add(new StringTag("\"\""));
        msgs.add(new StringTag("plain"));
        front.put("messages", msgs);
        sign.put("front_text", front);
        String t = Nbt.signText(sign);
        check("nbt: sign text from strings", "Hello | World | plain".equals(t), t);

        CompoundTag sign2 = new CompoundTag();
        CompoundTag back = new CompoundTag();
        ListTag<CompoundTag> msgs2 = new ListTag<>(CompoundTag.class);
        CompoundTag line = new CompoundTag();
        line.putString("text", "Keep out");
        msgs2.add(line);
        back.put("messages", msgs2);
        sign2.put("back_text", back);
        String t2 = Nbt.signText(sign2);
        check("nbt: sign back text from compounds", "(back) Keep out".equals(t2), t2);
        check("nbt: empty sign is null", Nbt.signText(new CompoundTag()) == null, null);
    }

    static void hubAndAlerts(Hub hub) throws Exception {
        long before = hub.eventCount();
        SentryEvent in = SentryEvent.of(com.aquariusnetwork.sentry.Category.BLOCKS, "block_break").at("overworld", 5, 64, 5)
            .player("Alice", null, Confidence.HIGH, "test").msg("Alice broke obsidian");
        hub.emit(in);
        check("hub: event inside a zone is tagged with the zone", "base".equals(in.data.get("zone")), in.data);
        check("hub: zone event queued as alert", hub.alerts.pendingCount() == 1, hub.alerts.pendingCount());
        hub.emit(SentryEvent.of(com.aquariusnetwork.sentry.Category.BLOCKS, "block_break").at("overworld", 5, 64, 6)
            .player("Alice", null, Confidence.HIGH, "test").msg("Alice broke obsidian"));
        check("alerts: identical messages merge into one line", hub.alerts.pendingCount() == 1, hub.alerts.pendingCount());
        hub.emit(SentryEvent.of(com.aquariusnetwork.sentry.Category.BLOCKS, "block_break").at("overworld", 500, 64, 5)
            .player("Alice", null, Confidence.HIGH, "test").msg("Alice broke dirt far away"));
        check("hub: event outside zones logged but not alerted", hub.alerts.pendingCount() == 1 && hub.eventCount() == before + 3, hub.eventCount());
        SentryPlugin.CONFIG.ignorePlayers.add("mallory");
        hub.emit(SentryEvent.of(com.aquariusnetwork.sentry.Category.BLOCKS, "block_break").at("overworld", 5, 64, 5)
            .player("Mallory", null, Confidence.HIGH, "test").msg("Mallory broke obsidian"));
        check("hub: ignored player not alerted", hub.alerts.pendingCount() == 1, hub.alerts.pendingCount());
        hub.emit(SentryEvent.of(com.aquariusnetwork.sentry.Category.BLOCKS, "block_break").at("overworld", 5, 64, 5)
            .player("Eve", null, Confidence.LOW, "test").put("noAlert", true).msg("Eve broke obsidian"));
        check("hub: noAlert respected", hub.alerts.pendingCount() == 1, hub.alerts.pendingCount());
        SentryPlugin.CONFIG.log.put("SOUNDS", false);
        long c = hub.eventCount();
        hub.emit(SentryEvent.of(com.aquariusnetwork.sentry.Category.SOUNDS, "sound").msg("x"));
        check("hub: disabled category not logged", hub.eventCount() == c, hub.eventCount());
        hub.log.flush();
        Path dir = Hub.DATA_DIR.resolve("logs");
        long lines = 0;
        try (var files = Files.list(dir)) {
            for (Path p : files.toList()) lines += Files.readAllLines(p).size();
        }
        check("log: JSON lines written", lines >= 5, lines);
    }

    static void blocks(Hub hub) {
        ExplosionWatcher ex = new ExplosionWatcher(hub);
        ChunkWatcher cw = new ChunkWatcher(hub);
        BlockWatcher bw = new BlockWatcher(hub, ex, cw);
        long now = System.currentTimeMillis();
        Cand alice = cand(1, "Alice", 5.5, 65.62, 2.5, 0f, 25f);
        hub.tracker.swing(1, now - 100);
        long n0 = hub.eventCount();
        bw.resolve(new BlockWatcher.Change(5, 64, 5, state("obsidian"), state("air"), now, "overworld", List.of(alice)));
        SentryEvent last = hub.log.recent(1, e -> true).get(0);
        check("blocks: break blamed on the swinging player", hub.eventCount() == n0 + 1 && "block_break".equals(last.type)
            && "Alice".equals(last.player) && last.confidence == Confidence.HIGH, last.msg + " " + last.confidence);

        n0 = hub.eventCount();
        bw.resolve(new BlockWatcher.Change(6, 70, 6, state("oak_leaves"), state("air"), now, "overworld", List.of()));
        check("blocks: leaf decay with nobody around is ignored", hub.eventCount() == n0, hub.eventCount());

        bw.resolve(new BlockWatcher.Change(7, 64, 7, state("ender_chest"), state("air"), now, "overworld", List.of()));
        last = hub.log.recent(1, e -> true).get(0);
        check("blocks: unexplained break inside a zone is logged as someone", hub.eventCount() == n0 + 1
            && last.msg.startsWith("someone broke ender_chest"), last.msg);

        n0 = hub.eventCount();
        bw.resolve(new BlockWatcher.Change(700, 64, 7, state("ender_chest"), state("air"), now, "overworld", List.of()));
        check("blocks: unexplained break outside zones is not logged", hub.eventCount() == n0, null);

        hub.tracker.cracking(8, 64, 8, 77, now - 2000);
        bw.resolve(new BlockWatcher.Change(8, 64, 8, state("diamond_block"), state("air"), now, "overworld", List.of()));
        last = hub.log.recent(1, e -> true).get(0);
        check("blocks: crack animation gives CONFIRMED", last.confidence == Confidence.CONFIRMED, last.msg + " " + last.confidence);

        hub.tracker.swing(1, now - 50);
        bw.resolve(new BlockWatcher.Change(5, 65, 5, state("air"), state("wheat"), now, "overworld", List.of(alice)));
        last = hub.log.recent(1, e -> true).get(0);
        check("blocks: crop placed by a player is 'planted'", "planted".equals(last.type), last.type + " " + last.msg);

        bw.resolve(new BlockWatcher.Change(5, 64, 6, state("air"), state("water"), now, "overworld", List.of(alice)));
        last = hub.log.recent(1, e -> true).get(0);
        check("blocks: water source placed by a player is a bucket pour", "bucket_pour".equals(last.type), last.type);

        n0 = hub.eventCount();
        bw.resolve(new BlockWatcher.Change(9, 64, 9, state("air"), state("water") + 3, now, "overworld", List.of(alice)));
        check("blocks: flowing water is not a bucket pour", hub.eventCount() == n0, null);

        bw.blockEvent("chest", 5, 64, 4, 1, 1, now, "overworld", List.of(alice));
        last = hub.log.recent(1, e -> true).get(0);
        check("containers: chest open blamed", "container_open".equals(last.type) && "Alice".equals(last.player), last.msg);
        bw.blockEvent("chest", 5, 64, 4, 1, 0, now, "overworld", List.of(alice));
        last = hub.log.recent(1, e -> true).get(0);
        check("containers: chest close logged", "container_close".equals(last.type), last.type);
    }

    static ChunkSection[] emptyChunk() {
        PalettedWorldState pws = new PalettedWorldState(24, BLOCK_DATA.blockStateRegistrySize(), state("air"), 100, 0);
        ChunkSection[] s = new ChunkSection[24];
        for (int i = 0; i < 24; i++) {
            s[i] = new ChunkSection(0, DataPalette.createForChunk(pws), DataPalette.createForBiome(pws));
            s[i].setBlock(0, 0, 0, state("air")); // palette entry 0 = air, so every untouched spot reads as air
        }
        return s;
    }

    static void set(ChunkSection[] s, int x, int y, int z, int state) {
        int si = (y + 64) >> 4;
        int before = s[si].getBlock(x, y & 15, z);
        s[si].setBlock(x, y & 15, z, state);
        if (before == state("air") && state != state("air")) s[si].setBlockCount(s[si].getBlockCount() + 1);
    }

    static void chunks(Hub hub) {
        ChunkWatcher cw = new ChunkWatcher(hub);
        cw.catalog.open("selftest-" + System.currentTimeMillis());
        ChunkSection[] fresh = emptyChunk();
        set(fresh, 3, 20, 3, state("stone"));
        set(fresh, 4, 21, 4, state("copper_ore"));
        cw.processChunk("overworld", 100, 100, -64, fresh, new BlockEntityInfo[0], false);
        SentryEvent last = hub.log.recent(1, e -> e.type.equals("chunk_era")).get(0);
        check("chunks: copper ore above y 0 = new chunk", "new".equals(last.data.get("era")), last.msg);

        ChunkSection[] old = emptyChunk();
        set(old, 3, 20, 3, state("stone"));
        set(old, 4, -20, 4, state("copper_ore")); // below y 0 does not count (2b2t generated that part later)
        cw.processChunk("overworld", 101, 100, -64, old, new BlockEntityInfo[0], false);
        last = hub.log.recent(1, e -> e.type.equals("chunk_era")).get(0);
        check("chunks: no new blocks above y 0 = old chunk", "old".equals(last.data.get("era")), last.msg);

        long n0 = hub.eventCount();
        cw.processChunk("overworld", 101, 100, -64, old, new BlockEntityInfo[0], false);
        check("chunks: era reported once per chunk", hub.eventCount() == n0, null);

        cw.liveFlow("overworld", 101, 100);
        last = hub.log.recent(1, e -> true).get(0);
        check("chunks: liquid flow in a still chunk = new-chunk hint", "new_chunk_hint".equals(last.type), last.type);

        ChunkSection[] flowing = emptyChunk();
        set(flowing, 1, 30, 1, state("water") + 2);
        cw.processChunk("overworld", 102, 100, -64, flowing, new BlockEntityInfo[0], false);
        n0 = hub.eventCount();
        cw.liveFlow("overworld", 102, 100);
        check("chunks: no hint when liquid was already flowing at load", hub.eventCount() == n0, null);

        ChunkSection[] portal = emptyChunk();
        set(portal, 2, 70, 2, state("nether_portal"));
        cw.processChunk("overworld", 103, 100, -64, portal, new BlockEntityInfo[0], false);
        last = hub.log.recent(1, e -> e.type.equals("portal")).isEmpty() ? null : hub.log.recent(1, e -> e.type.equals("portal")).get(0);
        check("chunks: nether portal found", last != null && last.x == 103 * 16 + 2, last == null ? null : last.msg);

        // away diff: zone covers chunk 0,0
        ChunkSection[] base = emptyChunk();
        set(base, 5, 64, 5, state("obsidian"));
        set(base, 6, 64, 5, state("ender_chest"));
        set(base, 7, 64, 5, state("oak_leaves"));
        cw.processChunk("overworld", 0, 0, -64, base, new BlockEntityInfo[0], true);
        last = hub.log.recent(1, e -> e.category.name().equals("AWAY")).get(0);
        check("away: first load saves a baseline", "baseline".equals(last.type), last.type);
        ChunkSection[] later = emptyChunk();
        set(later, 5, 64, 5, state("obsidian"));
        set(later, 8, 64, 5, state("cobblestone")); // placed (maybeNatural: ignored as not a break)
        set(later, 9, 64, 5, state("tnt"));         // placed
        cw.processChunk("overworld", 0, 0, -64, later, new BlockEntityInfo[0], true);
        last = hub.log.recent(1, e -> e.category.name().equals("AWAY")).get(0);
        @SuppressWarnings("unchecked") Map<String, Integer> broken = (Map<String, Integer>) last.data.get("broken");
        @SuppressWarnings("unchecked") Map<String, Integer> placed = (Map<String, Integer>) last.data.get("placed");
        check("away: ender chest broken while away is reported, leaves ignored", "changed_while_away".equals(last.type)
            && broken != null && broken.containsKey("ender_chest") && !broken.containsKey("oak_leaves"), last.msg);
        check("away: tnt placed while away is reported", placed != null && placed.containsKey("tnt") && !placed.containsKey("cobblestone"), last.msg);
        check("away: alert queued for zone change", hub.alerts.pendingCount() >= 2, hub.alerts.pendingCount());
        cw.catalog.close();
    }
}
