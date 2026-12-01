package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.DecorBlock;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockModelDispatcher.class)
abstract class DecorModelMixin {
    @Inject(method="reload", at=@At("TAIL"))
    private void registerGravestoneModel(CallbackInfo ci) {
        ((BlockModelDispatcher)(Object)this).addDispatch(new BlockModelGeneric<>(DecorBlock.block,
                BlockModelDispatcher.loadDataModel("soulgraves:block/gravestone")).render3D(true));
    }
}
