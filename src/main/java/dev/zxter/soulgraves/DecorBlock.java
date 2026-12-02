package dev.zxter.soulgraves;

import net.minecraft.core.block.*;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;

import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

public final class DecorBlock extends BlockLogic {
    public static Block<DecorBlock> block;

    public DecorBlock(Block<?> block) {
        super(block, Materials.STONE);
        setBlockBounds(2/16.0, 0, 5/16.0, 14/16.0, 1, 11/16.0);
    }
    @Override public boolean isSolidRender() { return false; }

    private static final AABBdc EAST_WEST_BOUNDS = new AABBd(5/16.0, 0, 2/16.0, 11/16.0, 1, 14/16.0);

    @Override public void onPlacedByMob(World world, TilePosc pos, Side side, Mob placer, double u, double v) {
        Direction front = Direction.fromYaw(placer.yRot).opposite();
        int turns = switch (front) {
            case WEST -> 1;
            case SOUTH -> 2;
            case EAST -> 3;
            default -> 0;
        };
        world.setBlockDataNotify(pos, turns);
    }

    @Override public AABBdc getBoundsFromState(WorldSource world, TilePosc pos) {
        return (world.getBlockData(pos) & 1) == 0 ? getBounds() : EAST_WEST_BOUNDS;
    }

    @Override public boolean onInteracted(World world, TilePosc pos, Player player, Side side, double u, double v) {
        if (player.getCurrentEquippedItem() != null) return false;
        if (!world.isClientSide && world.setBlockDataNotify(pos, (world.getBlockData(pos) + 1) & 3)) {
            playStatueSound(world, pos.x() + 0.5, pos.y() + 0.5, pos.z() + 0.5);
        }
        return true;
    }

    static void playStatueSound(World world, double x, double y, double z) {
        world.playSoundEffect(null, SoundCategory.WORLD_SOUNDS, x, y, z, "tile.scrape",
                0.7f, 0.2f + world.rand.nextFloat() * 0.4f);
    }

    public static void register() {
        int id = SoulGraves.decorBlockId;
        if (id < 1 || id >= Blocks.blocksList.length || Blocks.blocksList[id] != null)
            throw new IllegalStateException("Invalid or occupied soulgraves decorBlockId: " + id);
        block = Blocks.register("soulgraves.gravestone", "soulgraves:block/gravestone", id, DecorBlock::new);
        block.withHardness(1.5f).withBlastResistance(6f).withLightBlock(0).withTags(BlockTags.MINEABLE_BY_PICKAXE);
    }
}
