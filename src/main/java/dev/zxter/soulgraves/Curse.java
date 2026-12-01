package dev.zxter.soulgraves;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import java.util.UUID;

public final class Curse {
    public static final String KEY = "soulgraves:grave";
    public static boolean marked(ItemStack stack) {
        return stack != null && stack.getData().containsKey(KEY) && stack.getItem() == Items.PAPER;
    }
    public static boolean owned(ItemStack stack, UUID owner) {
        return marked(stack) && owner.toString().equals(stack.getData().getString("graveOwner"));
    }
    static void update(Player p, Site site, GraveStore store) throws java.io.IOException {
        boolean found = false;
        int free = -1;
        var inv = p.inventory;
        for (int i = 0; i < inv.mainInventory.length; i++) {
            ItemStack stack = inv.mainInventory[i];
            if (marked(stack)) {
                if (!found && site != null && owned(stack, Owner.of(p)) && site.id().toString().equals(stack.getData().getString(KEY))) {
                    found = true;
                    updateMaps(p, stack, site);
                } else inv.setItem(i, null);
            }
            if (inv.mainInventory[i] == null) free = i;
        }
        if (found || site == null || store.get(Owner.of(p)).issued()) return;
        ItemStack curse = new ItemStack(Items.PAPER);
        var tag = curse.getData();
        tag.putString(KEY, site.id().toString());
        tag.putString("graveOwner", Owner.of(p).toString());
        tag.putInt("dimension", site.dimension());
        tag.putInt("x", site.x()); tag.putInt("z", site.z());
        var dimension = net.minecraft.core.world.Dimension.getDimensionList().get(site.dimension());
        String name = dimension == null ? Integer.toString(site.dimension()) : dimension.getTranslatedName();
        curse.setCustomName("Проклятие души · " + name + " · " + site.x() + ", " + site.y() + ", " + site.z());
        int hand = inv.getCurrentSlot();
        if (inv.getItem(hand) != null && free < 0) return;
        updateMaps(p, curse, site);
        store.markIssued(Owner.of(p));
        if (inv.getItem(hand) != null) inv.setItem(free, inv.getItem(hand));
        inv.setItem(hand, curse);
    }

    private static void updateMaps(Player p, ItemStack curse, Site site) {
        var markers = new com.mojang.nbt.tags.CompoundTag();
        for (int i = 0; i < p.inventory.getContainerSize(); i++) {
            var stack = p.inventory.getItem(i);
            if (stack == null || stack.getItem() != Items.MAP) continue;
            var map = Items.MAP.getOrCreateSavedData(stack, p.world);
            if (map == null || map.dimension != site.dimension()) continue;
            int scale = 1 << map.scale;
            int mx = Math.max(2, Math.min(125, 64 + Math.floorDiv(site.x() - map.x, scale)));
            int mz = Math.max(2, Math.min(125, 64 + Math.floorDiv(site.z() - map.z, scale)));
            int pixel = mz * 128 + mx;
            markers.putInt(map.id, pixel);
            markers.putInt("map_" + stack.getMetadata() + "_scale_" + map.scale, pixel);
        }
        // The server knows the real center even for maps created far away from world spawn.
        if (!markers.equals(curse.getData().getCompound("graveMapPixels"))) {
            curse.getData().putCompound("graveMapPixels", markers);
            // BTA compares id, count and metadata when synchronizing inventory slots.
            curse.setMetadata(curse.getMetadata() == 0 ? 1 : 0);
        }
    }
}
