package net.darkhax.bookshelf.crafting.brewing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * A recipe for the brewing stand. Recipes must be registered using
 * {@link BrewingRecipes#register(BrewingRecipe)}. The slots of the brewing stand will only
 * accept potions and bottles, so the input should be one of those.
 */
public class BrewingRecipe {
    
    private final Ingredient input;
    private final Ingredient ingredient;
    private final ItemStack output;
    
    public BrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output) {
        
        this.input = input;
        this.ingredient = ingredient;
        this.output = output;
    }
    
    public boolean isInput (ItemStack stack) {
        
        return this.input.test(stack);
    }
    
    public boolean isIngredient (ItemStack stack) {
        
        return this.ingredient.test(stack);
    }
    
    public ItemStack getOutput (ItemStack input, ItemStack ingredient) {
        
        return this.isInput(input) && this.isIngredient(ingredient) ? this.output.copy() : ItemStack.EMPTY;
    }
    
    public Ingredient getInput () {
        
        return this.input;
    }
    
    public Ingredient getIngredient () {
        
        return this.ingredient;
    }
    
    public ItemStack getOutput () {
        
        return this.output;
    }
}
