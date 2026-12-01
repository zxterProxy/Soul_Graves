package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.Graves;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(World.class)
abstract class WorldMixin {
    @Inject(method="tick", at=@At("TAIL"))
    private void spawnQueuedMarkers(CallbackInfo ci) { Graves.flush((World)(Object)this); }
}
