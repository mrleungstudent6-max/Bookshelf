package net.darkhax.bookshelf.crafting.brewing;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.world.item.ItemStack;

/**
 * Holds custom recipes for the brewing stand.
 */
public final class BrewingRecipes {
    
    private static final List<BrewingRecipe> RECIPES = new CopyOnWriteArrayList<>();
    
    private BrewingRecipes() {
        
    }
    
    public static <T extends BrewingRecipe> T register (T recipe) {
        
        RECIPES.add(recipe);
        return recipe;
    }
    
    public static List<BrewingRecipe> getRecipes () {
        
        return Collections.unmodifiableList(RECIPES);
    }
    
    public static boolean isIngredient (ItemStack stack) {
        
        for (final BrewingRecipe recipe : RECIPES) {
            
            if (recipe.isIngredient(stack)) {
                
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Gets the result of brewing an item.
     *
     * @param input The item in one of the bottle slots.
     * @param ingredient The item in the ingredient slot.
     * @return The result, or an empty stack if no custom recipe matched.
     */
    public static ItemStack getOutput (ItemStack input, ItemStack ingredient) {
        
        if (!input.isEmpty() && !ingredient.isEmpty()) {
            
            for (final BrewingRecipe recipe : RECIPES) {
                
                final ItemStack output = recipe.getOutput(input, ingredient);
                
                if (!output.isEmpty()) {
                    
                    return output;
                }
            }
        }
        
        return ItemStack.EMPTY;
    }
}
