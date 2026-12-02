package dev.zxter.soulgraves.mixin;

import dev.zxter.soulgraves.Curse;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class CurseNameMixin {
    @Inject(method="getDisplayName", at=@At("HEAD"), cancellable=true)
    private void localizeCurse(CallbackInfoReturnable<String> result) {
        if (Curse.isCurse((ItemStack)(Object)this))
            result.setReturnValue(I18n.getInstance().translateKey("soulgraves.curse.name"));
    }
}
