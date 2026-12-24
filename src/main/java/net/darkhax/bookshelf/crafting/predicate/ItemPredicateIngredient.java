package net.darkhax.bookshelf.crafting.predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class ItemPredicateIngredient extends ItemPredicate {
    
    private final Ingredient ingredient;
    
    public ItemPredicateIngredient(Ingredient ingredient) {
        
        this.ingredient = ingredient;
    }
    
    @Override
    public boolean matches (ItemStack stack) {
        
        return !stack.isEmpty() && this.ingredient.test(stack);
    }
    
    public static ItemPredicate fromJson (JsonObject json) {
        
        final JsonElement ingredientObj = json.get("ingredient");
        return new ItemPredicateIngredient(Ingredient.fromJson(ingredientObj));
    }
    
    @Override
    public JsonElement serializeToJson () {
        
        final JsonObject json = new JsonObject();
        json.addProperty("type", "bookshelf:ingredient");
        json.add("ingredient", this.ingredient.toJson());
        return json;
    }
}
