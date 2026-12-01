package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.Graves;
import net.minecraft.core.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Chunk.class)
abstract class ChunkMixin {
    @Inject(method="onLoad", at=@At("TAIL"))
    private void queueMarkers(CallbackInfo ci) { Graves.loaded((Chunk)(Object)this); }
}
