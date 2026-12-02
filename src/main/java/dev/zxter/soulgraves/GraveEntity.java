package dev.zxter.soulgraves;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.world.World;
import org.joml.Vector3d;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import java.util.UUID;

public final class GraveEntity extends Entity {
    UUID graveId;
    double landingY;
    private double fallSpeed;
    public GraveEntity(World world, double x, double y, double z) {
        super(world);
        setSize(0.75f, 1f);
        setPos(x, y, z);
        xo = x; yo = y; zo = z;
    }
    protected void defineSynchedData() {}
    public void tick() {
        xo = x; yo = y; zo = z;
        if (world.isClientSide || y <= landingY) return;
        fallSpeed = Math.min(1.5, fallSpeed + 0.08);
        setPos(x, Math.max(landingY, y - fallSpeed), z);
    }
    public boolean isPickable() { return true; }
    public boolean interact(Player player) {
        if (world.isClientSide || removed || player.world != world || !player.isAlive() || distanceToSqr(player) > 36)
            return true;
        var held = player.getCurrentEquippedItem();
        boolean usingCurse = graveId != null && Curse.owned(held, Owner.of(player))
                && graveId.toString().equals(held.getData().getString(Curse.KEY));
        if (Graves.claim(player, graveId)) {
            remove();
            if (usingCurse) playReleaseEffect();
        }
        return true;
    }

    private void playReleaseEffect() {
        double centerY = y + 0.8;
        DecorBlock.playStatueSound(world, x, centerY, z);
        // Match the paired flash and smoke trajectories of BTA's cannonball.
        var offset = new Vector3d();
        for (int i = 0; i < 64; i++) {
            offset.set(0, 0, 0.25).rotateY(world.rand.nextDouble() * 2 * Math.PI)
                    .rotateX(world.rand.nextDouble() * 2 * Math.PI).mul(1 - world.rand.nextDouble() * 0.25);
            double px = x + offset.x, py = centerY + offset.y, pz = z + offset.z;
            world.spawnParticle("explode", px, py, pz, offset.x * 2, offset.y * 2, offset.z * 2, 0, 24.0, true);
            world.spawnParticle("smoke", px, py, pz, offset.x * 2, offset.y * 2, offset.z * 2, 0, 24.0, true);
            if (i % 4 == 0) {
                // puffrgb uses the three motion arguments as RGB channels.
                int tint = i % 16 == 0 ? 0xA6D8FF : 0xBBE9B9;
                world.spawnParticle("puffrgb", x + offset.x * 3, centerY + offset.y * 3, z + offset.z * 3,
                        (tint >> 16) / 255.0, ((tint >> 8) & 255) / 255.0, (tint & 255) / 255.0, -1, 24.0, true);
            }
        }
    }
    public boolean save(CompoundTag ignored) { return false; }
    public void readAdditionalSaveData(CompoundTag ignored) {}
    public void addAdditionalSaveData(CompoundTag ignored) {}
}
