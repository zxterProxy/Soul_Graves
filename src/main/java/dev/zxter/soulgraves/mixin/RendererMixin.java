package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.GraveEntity;
import dev.zxter.soulgraves.client.GraveRenderer;
import net.minecraft.client.render.EntityRendererDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(EntityRendererDispatcher.class)
abstract class RendererMixin {
    @Inject(method="reload", at=@At("TAIL"))
    private void assign(CallbackInfo ci) {
        ((EntityRendererDispatcher)(Object)this).assignRenderer(GraveEntity.class, new GraveRenderer());
    }
}
