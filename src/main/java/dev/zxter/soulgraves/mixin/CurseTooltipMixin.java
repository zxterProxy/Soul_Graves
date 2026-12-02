package dev.zxter.soulgraves.mixin;

import dev.zxter.soulgraves.Curse;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.world.Dimension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TooltipElement.class)
abstract class CurseTooltipMixin {
    @Inject(method="getTooltipText(Lnet/minecraft/core/item/ItemStack;ZLnet/minecraft/core/player/inventory/slot/Slot;)Ljava/lang/String;",
            at=@At("HEAD"), cancellable=true)
    private void describeSoulCurse(ItemStack stack, boolean description, Slot slot, CallbackInfoReturnable<String> result) {
        if (!Curse.isCurse(stack)) return;
        var lang = I18n.getInstance();
        if (Curse.unbound(stack)) {
            result.setReturnValue(TextFormatting.LIGHT_BLUE + lang.translateKey("soulgraves.curse.name")
                    + "\n" + TextFormatting.WHITE + lang.translateKey("soulgraves.curse.unbound"));
            return;
        }
        var tag = stack.getData();
        int dim = tag.getInteger("dimension");
        var dimension = Dimension.getDimensionList().get(dim);
        String realm = dimension == null ? Integer.toString(dim) : dimension.getTranslatedName();
        String y = tag.containsKey("y") ? Integer.toString(tag.getInteger("y")) : "…";
        result.setReturnValue(TextFormatting.LIGHT_BLUE + lang.translateKey("soulgraves.curse.name")
                + "\n" + TextFormatting.WHITE + lang.translateKey("soulgraves.curse.world") + " " + realm
                + "\n" + TextFormatting.GRAY + lang.translateKey("soulgraves.curse.seek")
                + "\n" + TextFormatting.WHITE + "X " + tag.getInteger("x") + "   Y " + y + "   Z " + tag.getInteger("z"));
    }
}
