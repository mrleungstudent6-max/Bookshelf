package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.darkhax.bookshelf.crafting.brewing.BrewingRecipes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;

/**
 * Adds support for custom brewing recipes.
 */
@Mixin(PotionBrewing.class)
public class MixinPotionBrewing {
    
    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$isIngredient (ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        
        if (BrewingRecipes.isIngredient(stack)) {
            
            info.setReturnValue(true);
        }
    }
    
    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$hasMix (ItemStack input, ItemStack ingredient, CallbackInfoReturnable<Boolean> info) {
        
        if (!BrewingRecipes.getOutput(input, ingredient).isEmpty()) {
            
            info.setReturnValue(true);
        }
    }
    
    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$mix (ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> info) {
        
        final ItemStack output = BrewingRecipes.getOutput(input, ingredient);
        
        if (!output.isEmpty()) {
            
            info.setReturnValue(output);
        }
    }
}
