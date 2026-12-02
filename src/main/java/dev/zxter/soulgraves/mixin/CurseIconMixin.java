package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.Curse;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemModelStandard.class)
abstract class CurseIconMixin {
    @Inject(method="getIcon", at=@At("HEAD"), cancellable=true)
    private void soulIcon(Entity entity, ItemStack stack, CallbackInfoReturnable<IconCoordinate> result) {
        if (Curse.isCurse(stack)) result.setReturnValue(TextureRegistry.getTexture("soulgraves:item/soul_curse"));
    }
}
