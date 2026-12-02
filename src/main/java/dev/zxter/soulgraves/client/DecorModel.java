package dev.zxter.soulgraves.client;

import dev.zxter.soulgraves.DecorBlock;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

public final class DecorModel extends BlockModelGeneric<DecorBlock> {
    public DecorModel() {
        super(DecorBlock.block, BlockModelDispatcher.loadDataModel("soulgraves:block/gravestone"));
    }

    @Override public boolean renderAttached(TessellatorGeneral tessellator, WorldSource world, TilePosc pos,
                                            boolean renderAllFaces, IconCoordinate overrideTexture) {
        int turns = world.getBlockData(pos) & 3;
        return getModel(world, pos).renderAttached(this, tessellator, world, pos, 0, turns, 0,
                0, 0, 0, false, renderAllFaces, overrideTexture);
    }
}
