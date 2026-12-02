package dev.zxter.soulgraves;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import java.util.UUID;

public final class Curse {
    public static final String NAME = "Soul Curse";
    public static final String KEY = "soulgraves:grave";
    // A distinct metadata value survives BTA's recipe sync and distinguishes the unbound recipe output.
    private static final int UNBOUND_META = 2084;
    public static ItemStack unboundStack() {
        return new ItemStack(Items.PAPER, 1, UNBOUND_META);
    }
    public static boolean unbound(ItemStack stack) {
        return stack != null && stack.getItem() == Items.PAPER && stack.getMetadata() == UNBOUND_META;
    }
    public static boolean isCurse(ItemStack stack) {
        return unbound(stack) || marked(stack);
    }
    public static boolean marked(ItemStack stack) {
        return stack != null && stack.getData().containsKey(KEY) && stack.getItem() == Items.PAPER;
    }
    public static boolean owned(ItemStack stack, UUID owner) {
        return marked(stack) && owner.toString().equals(stack.getData().getString("graveOwner"));
    }
    static void update(Player p, Site site, GraveStore store) throws java.io.IOException {
        boolean found = false;
        int free = -1;
        int spare = -1;
        var inv = p.inventory;
        for (int i = 0; i < inv.mainInventory.length; i++) {
            ItemStack stack = inv.mainInventory[i];
            if (unbound(stack) && (spare < 0 || stack.stackSize == 1)) spare = i;
            if (marked(stack)) {
                if (!found && site != null && owned(stack, Owner.of(p)) && site.id().toString().equals(stack.getData().getString(KEY))) {
                    found = true;
                    boolean migrated = !stack.getData().containsKey("y") || !NAME.equals(stack.getCustomName());
                    if (migrated) {
                        stack.getData().putInt("y", site.y());
                        stack.setCustomName(NAME);
                    }
                    updateMaps(p, stack, site, migrated);
                } else inv.setItem(i, null);
            }
            if (inv.mainInventory[i] == null) free = i;
        }
        if (found || site == null) return;
        boolean replacing = store.get(Owner.of(p)).issued();
        if (replacing && spare < 0) return;
        ItemStack curse = new ItemStack(Items.PAPER);
        var tag = curse.getData();
        tag.putString(KEY, site.id().toString());
        tag.putString("graveOwner", Owner.of(p).toString());
        tag.putInt("dimension", site.dimension());
        tag.putInt("x", site.x()); tag.putInt("z", site.z());
        tag.putInt("y", site.y());
        curse.setCustomName(NAME);
        updateMaps(p, curse, site, false);
        if (replacing) {
            ItemStack blanks = inv.getItem(spare);
            if (blanks.stackSize == 1) inv.setItem(spare, curse);
            else if (free >= 0) {
                inv.removeItem(spare, 1);
                inv.setItem(free, curse);
            }
            return;
        }
        int hand = inv.getCurrentSlot();
        if (inv.getItem(hand) != null && free < 0) return;
        store.markIssued(Owner.of(p));
        if (inv.getItem(hand) != null) inv.setItem(free, inv.getItem(hand));
        inv.setItem(hand, curse);
    }

    private static void updateMaps(Player p, ItemStack curse, Site site, boolean forceSync) {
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
        if (forceSync || !markers.equals(curse.getData().getCompound("graveMapPixels"))) {
            curse.getData().putCompound("graveMapPixels", markers);
            // BTA compares id, count and metadata when synchronizing inventory slots.
            curse.setMetadata(curse.getMetadata() == 0 ? 1 : 0);
        }
    }
}
