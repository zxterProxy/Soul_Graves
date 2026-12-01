package dev.zxter.soulgraves.mixin;
import dev.zxter.soulgraves.DecorBlock;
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
        var stone = new net.minecraft.core.data.registry.recipe.RecipeSymbol(new ItemStack(Blocks.STONE));
        var pattern = new net.minecraft.core.data.registry.recipe.RecipeSymbol[]{null, stone, null, stone, stone, stone};
        var recipe = new net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped(
                3, 2, pattern, new ItemStack(DecorBlock.block));
        ((RecipeRegistry)(Object)this).WORKBENCH.register("soulgraves_gravestone", recipe);
    }
}
