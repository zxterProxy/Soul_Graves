package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.DecorBlock;
import net.minecraft.core.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Blocks.class)
abstract class DecorBlocksMixin {
    @Inject(method="init", at=@At(value="INVOKE", target="Lnet/minecraft/core/block/Blocks;resetCaches()V", shift=At.Shift.AFTER))
    private static void registerGravestone(CallbackInfo ci) { DecorBlock.register(); }
}
