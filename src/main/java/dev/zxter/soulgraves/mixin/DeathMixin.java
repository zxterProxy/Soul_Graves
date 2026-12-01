package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.Graves;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class DeathMixin {
    @Inject(method="attackTargetEntityWithCurrentItem", at=@At("HEAD"), cancellable=true)
    private void breakGravestone(net.minecraft.core.entity.Entity target, CallbackInfo ci) {
        Player player = (Player)(Object)this;
        if (target instanceof dev.zxter.soulgraves.GraveEntity marker
                && player.getGamemode() == net.minecraft.core.player.gamemode.Gamemodes.CREATIVE) {
            Graves.breakInCreative(player, marker);
            ci.cancel();
        }
    }

    @Unique private int soulgraves$ticks;
    @Redirect(method="onDeath", at=@At(value="INVOKE", target="Lnet/minecraft/core/player/inventory/container/ContainerInventory;dropAllItems()V"))
    private void saveInventory(ContainerInventory inventory) {
        if (!Graves.death(inventory.player)) inventory.dropAllItems();
    }
    @Inject(method="tick", at=@At("TAIL"))
    private void updateCurse(CallbackInfo ci) {
        if (soulgraves$ticks++ % 20 == 0) Graves.playerTick((Player)(Object)this);
    }
}
