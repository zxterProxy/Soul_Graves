package dev.zxter.soulgraves;

import com.mojang.nbt.tags.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.*;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

public final class Graves {
    private static final Map<Path, GraveStore> stores = new HashMap<>();
    private static final Map<World, GraveStore> worlds = new WeakHashMap<>();
    private static final Map<World, Set<Long>> pending = new WeakHashMap<>();

    private static final Map<World, Map<UUID, Double>> fallStarts = new WeakHashMap<>();

    private static GraveStore store(World world) throws IOException {
        GraveStore store = worlds.get(world);
        if (store != null) return store;
        // LevelStorage.getDataFile only constructs a path. No grave file is written there.
        Path root = world.getLevelStorage().getDataFile("identity").toPath().toAbsolutePath().normalize().getParent().getParent();
        Path gameDir = SoulGraves.data.getParent().toAbsolutePath().normalize();
        String key = (root.startsWith(gameDir) ? gameDir.relativize(root) : root).toString().replace('\\', '/')
                + "|" + world.getRandomSeed();
        Path path = SoulGraves.data.resolve(UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString());
        store = stores.get(path);
        if (store == null) { store = new GraveStore(path); stores.put(path, store); }
        worlds.put(world, store);
        return store;
    }
    public static boolean death(Player player) {
        if (player.world.isClientSide) return false;
        try {
            var store = store(player.world);
            var site = chooseSite(player, store);
            ListTag items = new ListTag();
            for (int i = 0; i < player.inventory.getContainerSize(); i++) {
                ItemStack stack = player.inventory.getItem(i);
                if (stack == null || Curse.marked(stack)) continue;
                CompoundTag tag = stack.writeToNBT(new CompoundTag());
                tag.putInt("graveSlot", i);
                items.addTag(tag);
            }
            store.death(Owner.of(player), site, items);
            for (int i = 0; i < player.inventory.getContainerSize(); i++) player.inventory.setItem(i, null);
            double start = Math.min(player.world.getHeightBlocks() - 1, player.bb.minY);
            for (int y = site.y(); y <= Math.floor(start); y++) {
                if (crushable(player.world.getBlockType(new TilePos(site.x(), y, site.z()))))
                    player.world.setBlockWithNotify(site.x(), y, site.z(), 0);
            }
            if (start > site.floorY()) fallStarts.computeIfAbsent(player.world, ignored -> new HashMap<>()).put(site.id(), start);
            queue(player.world, site.x() >> 4, site.z() >> 4);
            return true;
        } catch (IOException e) {
            System.err.println("[Soul Graves] Inventory will drop normally: " + e);
            return false;
        }
    }

    private static Site chooseSite(Player p, GraveStore store) throws IOException {
        World w = p.world;
        int x = (int)Math.floor(p.x), z = (int)Math.floor(p.z);
        int top = w.getHeightBlocks() - 1;
        int start = Math.max(0, Math.min(top, (int)Math.floor(p.bb.minY)));
        var column = new AABBd(x + 0.125, -1, z + 0.125, x + 0.875, top + 2, z + 0.875);
        List<AABBdc> boxes = new ArrayList<>();
        double floor = 0;
        for (int y = start; y >= 0; y--) {
            var pos = new TilePos(x, y, z);
            var block = w.getBlockType(pos);
            if (block == Blocks.AIR || crushable(block)) continue;
            block.getCollisionAABBs(w, pos, column, boxes);
            if (!boxes.isEmpty()) {
                for (var box : boxes) floor = Math.max(floor, box.maxY());
                break;
            }
        }
        // Keep separate markers reachable when several players die in the same column.
        var sites = store.inChunk(w.dimension.id, x >> 4, z >> 4);
        for (var other : sites.stream().filter(s -> s.x() == x && s.z() == z)
                .sorted(Comparator.comparingDouble(Site::floorY)).toList()) {
            if (other.floorY() <= Math.max(start, floor) && other.floorY() + 1 > floor)
                floor = other.floorY() + 1;
        }
        return new Site(UUID.randomUUID(), w.dimension.id, x, floor, z);
    }

    private static boolean crushable(Block<?> block) {
        return block == Blocks.TALLGRASS || block == Blocks.TALLGRASS_FERN
                || block.getLogic() instanceof BlockLogicFlowerStackable;
    }

    public static void playerTick(Player player) {
        if (player.world.isClientSide || player.getHealth() <= 0) return;
        try { var store = store(player.world); Curse.update(player, store.active(Owner.of(player)), store); }
        catch (IOException e) { System.err.println("[Soul Graves] Cannot read grave: " + e); }
    }

    public static void breakInCreative(Player player, GraveEntity marker) {
        World world = marker.world;
        if (world.isClientSide || marker.removed || player.world != world || !player.isAlive()
                || player.getGamemode() != net.minecraft.core.player.gamemode.Gamemodes.CREATIVE
                || marker.distanceToSqr(player) > 36) return;
        try {
            var store = store(world);
            var location = store.locate(marker.graveId);
            if (location == null) return;
            var record = store.get(location.owner());
            List<ItemStack> drops = new ArrayList<>();
            if (marker.graveId.equals(record.active())) {
                for (int i = 0; i < record.items().tagCount(); i++) {
                    var item = ItemStack.readItemStackFromNbt((CompoundTag)record.items().tagAt(i));
                    if (item == null) throw new IOException("Missing item in grave " + marker.graveId);
                    drops.add(item);
                }
            }
            store.remove(location);
            marker.remove();
            for (var item : drops) world.dropItem(marker.x, marker.y + 0.25, marker.z, item, 0.1);
        } catch (IOException e) {
            System.err.println("[Soul Graves] Could not break grave: " + e);
            player.sendMessageTranslated("soulgraves.grave.save");
        }
    }

    public static boolean claim(Player player, UUID grave) {
        if (grave == null) return false;
        try {
            var store = store(player.world);
            var record = store.get(Owner.of(player));
            if (record == null || !grave.equals(record.active())) {
                player.sendStatusMessageTranslated("soulgraves.grave.empty");
                return false;
            }
            var inv = player.inventory;
            ItemStack[] plan = new ItemStack[inv.getContainerSize()];
            for (int i = 0; i < plan.length; i++) {
                var old = inv.getItem(i);
                if (!Curse.marked(old)) plan[i] = old;
            }
            List<ItemStack> displaced = new ArrayList<>();
            for (int i = 0; i < record.items().tagCount(); i++) {
                var tag = (CompoundTag)record.items().tagAt(i);
                var item = ItemStack.readItemStackFromNbt(tag);
                if (item == null) throw new IOException("Missing item in grave " + grave);
                int slot = tag.getInteger("graveSlot");
                if (slot >= 0 && slot < plan.length && plan[slot] == null) plan[slot] = item;
                else displaced.add(item);
            }
            for (var item : displaced) {
                int slot = 0;
                while (slot < inv.mainInventory.length && plan[slot] != null) slot++;
                if (slot == inv.mainInventory.length) {
                    player.sendMessageTranslated("soulgraves.grave.full");
                    return false;
                }
                plan[slot] = item;
            }
            store.clear(Owner.of(player), grave);
            for (int i = 0; i < plan.length; ++i) if (plan[i] != inv.getItem(i)) inv.setItem(i, plan[i]);
            inv.setChanged();
            player.sendStatusMessageTranslated("soulgraves.grave.claim");
            return true;
        } catch (IOException e) {
            System.err.println("[Soul Graves] Claim failed: " + e);
            player.sendMessageTranslated("soulgraves.grave.error");
            return false;
        }
    }

    public static void loaded(Chunk chunk) {
        if (!chunk.world.isClientSide) queue(chunk.world, chunk.pos.x, chunk.pos.z);
    }
    private static void queue(World w, int x, int z) {
        pending.computeIfAbsent(w, ignored -> new HashSet<>()).add(((long)x << 32) | (z & 0xffffffffL));
    }
    public static void flush(World w) {
        Set<Long> work = pending.remove(w);
        if (work == null) return;
        try {
            var store = store(w);
            for (long key : work) {
                int x = (int)(key >> 32), z = (int)key;
                for (Site site : store.inChunk(w.dimension.id, x, z)) {
                    if (!w.isChunkLoaded(x, z)) break;
                    double cx = site.x() + 0.5, cz = site.z() + 0.5;
                    List<GraveEntity> nearby = new ArrayList<>();
                    double mid = w.getHeightBlocks() * 0.5;
                    w.getChunkFromChunkCoords(x, z).getEntitiesWithinRadius(GraveEntity.class, cx, mid, cz, mid + 3, nearby);
                    boolean present = nearby.stream().anyMatch(entity -> site.id().equals(entity.graveId) && !entity.removed);
                    if (present) continue;
                    var starts = fallStarts.get(w);
                    Double start = starts == null ? null : starts.remove(site.id());
                    var marker = new GraveEntity(w, cx, start == null ? site.floorY() : start, cz);
                    marker.landingY = site.floorY();
                    marker.graveId = site.id();
                    w.entityJoinedWorld(marker);
                }
            }
        } catch (IOException e) { System.err.println("[Soul Graves] Chunk restore failed: " + e); }
    }
}
