package dev.zxter.soulgraves;

import net.minecraft.core.block.*;
import net.minecraft.core.block.material.Materials;

public final class DecorBlock extends BlockLogic {
    public static Block<DecorBlock> block;

    public DecorBlock(Block<?> block) {
        super(block, Materials.STONE);
        setBlockBounds(2/16.0, 0, 5/16.0, 14/16.0, 1, 11/16.0);
    }
    @Override public boolean isSolidRender() { return false; }

    public static void register() {
        int id = SoulGraves.decorBlockId;
        if (id < 1 || id >= Blocks.blocksList.length || Blocks.blocksList[id] != null)
            throw new IllegalStateException("Invalid or occupied soulgraves decorBlockId: " + id);
        block = Blocks.register("soulgraves.gravestone", "soulgraves:block/gravestone", id, DecorBlock::new);
        block.withHardness(1.5f).withBlastResistance(6f).withLightBlock(0);
    }
}
