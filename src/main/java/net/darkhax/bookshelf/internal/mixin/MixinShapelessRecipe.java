package net.darkhax.bookshelf.internal.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.darkhax.bookshelf.crafting.item.IngredientMatcher;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

/**
 * The vanilla code only compares the item type. Recipes that use custom ingredients need to
 * test the ingredients instead.
 */
@Mixin(ShapelessRecipe.class)
public class MixinShapelessRecipe {
    
    @Shadow
    @Final
    private NonNullList<Ingredient> ingredients;
    
    @Inject(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true)
    private void bookshelf$matches (CraftingContainer inventory, Level level, CallbackInfoReturnable<Boolean> info) {
        
        if (IngredientMatcher.hasCustom(this.ingredients)) {
            
            final List<ItemStack> inputs = new ArrayList<>();
            
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
                
                final ItemStack stack = inventory.getItem(slot);
                
                if (!stack.isEmpty()) {
                    
                    inputs.add(stack);
                }
            }
            
            info.setReturnValue(IngredientMatcher.matches(inputs, this.ingredients));
        }
    }
}
