package net.darkhax.bookshelf.crafting.predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.Registry;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

public class ItemPredicateModid extends ItemPredicate {
    
    private final String modid;
    
    public ItemPredicateModid(String modid) {
        
        this.modid = modid;
    }
    
    @Override
    public boolean matches (ItemStack stack) {
        
        return !stack.isEmpty() && Registry.ITEM.getKey(stack.getItem()).getNamespace().equals(this.modid);
    }
    
    public static ItemPredicate fromJson (JsonObject json) {
        
        final String modid = GsonHelper.getAsString(json, "modid");
        return new ItemPredicateModid(modid);
    }
    
    @Override
    public JsonElement serializeToJson () {
        
        final JsonObject json = new JsonObject();
        json.addProperty("type", "bookshelf:modid");
        json.addProperty("modid", this.modid);
        return json;
    }
}
