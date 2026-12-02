package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.DecorBlock;
import dev.zxter.soulgraves.Curse;
import net.minecraft.core.item.Items;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeRegistry.class)
abstract class DecorRecipeMixin {
    @Inject(method="addProceduralRecipes", at=@At("TAIL"))
    private void registerGravestoneRecipe(CallbackInfo ci) {
        var stone = new net.minecraft.core.data.registry.recipe.RecipeSymbol('S', new ItemStack(Blocks.STONE));
        var pattern = new net.minecraft.core.data.registry.recipe.RecipeSymbol[]{null, stone, null, stone, stone, stone};
        var recipe = new net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped(
                3, 2, pattern, new ItemStack(DecorBlock.block));
        var workbench = ((RecipeRegistry)(Object)this).WORKBENCH;
        workbench.register("soulgraves_gravestone", recipe);
        var pebble = new RecipeSymbol('P', new ItemStack(Items.AMMO_PEBBLE));
        var bone = new RecipeSymbol('B', new ItemStack(Items.BONE));
        var cross = new RecipeSymbol[]{null, pebble, null, pebble, bone, pebble, null, pebble, null};
        workbench.register("soulgraves_recover_curse", new RecipeEntryCraftingShaped(3, 3, cross, Curse.unboundStack()));
    }
}
