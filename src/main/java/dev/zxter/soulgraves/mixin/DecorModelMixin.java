package dev.zxter.soulgraves.mixin;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import dev.zxter.soulgraves.client.DecorModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockModelDispatcher.class)
abstract class DecorModelMixin {
    @Inject(method="reload", at=@At("TAIL"))
    private void registerGravestoneModel(CallbackInfo ci) {
        ((BlockModelDispatcher)(Object)this).addDispatch(new DecorModel().render3D(true));
    }
}
