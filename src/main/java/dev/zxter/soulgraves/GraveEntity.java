package dev.zxter.soulgraves;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import java.util.UUID;

public final class GraveEntity extends Entity {
    UUID graveId;
    public GraveEntity(World world, double x, double y, double z) {
        super(world);
        setSize(0.75f, 1f);
        setPos(x, y, z);
        xo = x; yo = y; zo = z;
    }
    protected void defineSynchedData() {}
    public void tick() {} // A stationary marker never falls or takes environmental damage.
    public boolean isPickable() { return true; }
    public boolean interact(Player player) {
        if (!world.isClientSide && player.world == world && player.isAlive() && distanceToSqr(player) <= 36
                && !removed && Graves.claim(player, graveId)) remove();
        return true;
    }
    public boolean save(CompoundTag ignored) { return false; }
    public void readAdditionalSaveData(CompoundTag ignored) {}
    public void addAdditionalSaveData(CompoundTag ignored) {}
}
