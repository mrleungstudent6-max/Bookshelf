package net.darkhax.bookshelf.crafting.item;

import java.util.Arrays;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Assigns items to ingredients without caring about the order they are in. The vanilla code
 * for this only compares the item type, which is not enough for custom ingredients.
 */
public final class IngredientMatcher {
    
    private IngredientMatcher() {
        
    }
    
    /**
     * Checks if any of the ingredients need the more accurate matching.
     */
    public static boolean hasCustom (List<Ingredient> ingredients) {
        
        for (final Ingredient ingredient : ingredients) {
            
            if (ingredient instanceof IngredientCustom) {
                
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Checks if every input can be paired with an ingredient of its own.
     *
     * @param inputs The items to test. Every entry counts as one item.
     * @param ingredients The ingredients to test.
     * @return Whether or not the inputs and ingredients can be paired one to one.
     */
    public static boolean matches (List<ItemStack> inputs, List<Ingredient> ingredients) {
        
        if (inputs.size() != ingredients.size()) {
            
            return false;
        }
        
        // The index of the ingredient that has been assigned to each input.
        final int[] assigned = new int[inputs.size()];
        Arrays.fill(assigned, -1);
        
        for (int ingredient = 0; ingredient < ingredients.size(); ingredient++) {
            
            if (!assign(ingredient, inputs, ingredients, assigned, new boolean[inputs.size()])) {
                
                return false;
            }
        }
        
        return true;
    }
    
    private static boolean assign (int ingredient, List<ItemStack> inputs, List<Ingredient> ingredients, int[] assigned, boolean[] visited) {
        
        for (int input = 0; input < inputs.size(); input++) {
            
            if (!visited[input] && ingredients.get(ingredient).test(inputs.get(input))) {
                
                visited[input] = true;
                
                // Use the input if it is free, or if its current owner can use another one.
                if (assigned[input] == -1 || assign(assigned[input], inputs, ingredients, assigned, visited)) {
                    
                    assigned[input] = ingredient;
                    return true;
                }
            }
        }
        
        return false;
    }
}
