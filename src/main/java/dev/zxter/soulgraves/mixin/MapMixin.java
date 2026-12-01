package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.Curse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.MapItemRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.item.*;
import net.minecraft.core.world.saveddata.maps.ItemMapSavedData;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MapItemRenderer.class)
abstract class MapMixin {
    @Shadow @Final private int[] mapImageData;
    @Inject(method="renderMap", at=@At(value="INVOKE", target="Lnet/minecraft/client/render/TextureManager;updateTextureData([IIII)V"))
    private void drawGrave(TessellatorGeneral t, ItemMapSavedData map, CallbackInfo ci) {
        var p = Minecraft.getMinecraft().thePlayer;
        if (p == null) return;
        boolean hasMap = false;
        ItemStack curse = null;
        for (int i = 0; i < p.inventory.getContainerSize(); i++) {
            var stack = p.inventory.getItem(i);
            if (stack == null) continue;
            if (stack.getItem() == Items.MAP) hasMap = true;
            if (Curse.owned(stack, dev.zxter.soulgraves.Owner.of(p))) curse = stack;
        }
        if (!hasMap || curse == null || curse.getData().getInteger("dimension") != p.world.dimension.id) return;
        var pixels = curse.getData().getCompound("graveMapPixels");
        if (!pixels.containsKey(map.id)) return;
        int pixel = pixels.getInteger(map.id);
        int cx = pixel & 127, cz = pixel >> 7;
        if (cx < 2 || cx > 125 || cz < 2 || cz > 125) return;
        for (int d = -2; d <= 2; d++) {
            int row = (cz + d) * 128 + cx;
            int color = Math.abs(d) == 2 ? 0xff990e18 : 0xffff2934;
            mapImageData[row + d] = color;
            mapImageData[row - d] = color;
        }
    }
}
