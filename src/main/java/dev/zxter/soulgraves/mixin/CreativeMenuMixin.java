package dev.zxter.soulgraves.mixin;

import dev.zxter.soulgraves.DecorBlock;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.CreativeMenuContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(CreativeMenuContents.class)
abstract class CreativeMenuMixin {
    @Inject(method="addStoneTypes", at=@At("TAIL"))
    private static void addGravestone(List<ItemStack> items, CallbackInfo ci) {
        items.add(new ItemStack(DecorBlock.block));
    }
}
