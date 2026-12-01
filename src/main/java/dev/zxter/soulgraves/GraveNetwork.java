package dev.zxter.soulgraves;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.entity.*;
import net.minecraft.core.net.packet.PacketAddEntity;
import net.minecraft.core.world.World;

final class GraveNetwork implements IVehicleEntry<GraveEntity>, ITrackedEntry<GraveEntity> {
    public Class<GraveEntity> getAppliedClass() { return GraveEntity.class; }
    public int getTrackingDistance() { return 64; }
    public int getMovementPacketDelay() { return 100; }
    public boolean sendMotionUpdates() { return false; }
    public void onEntityTracked(EntityTracker tracker, EntityTrackerEntry entry, GraveEntity grave) {}
    public PacketAddEntity getSpawnPacket(EntityTrackerEntry entry, GraveEntity grave) { return new PacketAddEntity(grave); }
    public Entity getEntity(World world, double x, double y, double z, int meta, boolean velocity,
                            double dx, double dy, double dz, Entity owner, CompoundTag tag) {
        return new GraveEntity(world, x, y, z);
    }
}
