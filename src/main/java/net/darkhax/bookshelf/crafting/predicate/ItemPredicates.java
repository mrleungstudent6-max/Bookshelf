package net.darkhax.bookshelf.crafting.predicate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.resources.ResourceLocation;

/**
 * Holds custom types of item predicates. An item predicate uses a custom type when it has a
 * type property with the ID of a registered reader.
 */
public final class ItemPredicates {
    
    private static final Map<ResourceLocation, Function<JsonObject, ItemPredicate>> READERS = new ConcurrentHashMap<>();
    
    private ItemPredicates() {
        
    }
    
    public static void register (ResourceLocation id, Function<JsonObject, ItemPredicate> reader) {
        
        READERS.put(id, reader);
    }
    
    /**
     * Tries to read an item predicate that uses a custom type.
     *
     * @param json The JSON to read.
     * @return The predicate, or null if the JSON should be handled by the vanilla code.
     */
    @Nullable
    public static ItemPredicate fromJson (@Nullable JsonElement json) {
        
        if (json != null && json.isJsonObject()) {
            
            final JsonObject obj = json.getAsJsonObject();
            
            if (obj.has("type") && obj.get("type").isJsonPrimitive()) {
                
                final ResourceLocation id = ResourceLocation.tryParse(obj.get("type").getAsString());
                final Function<JsonObject, ItemPredicate> reader = id != null ? READERS.get(id) : null;
                return reader != null ? reader.apply(obj) : null;
            }
        }
        
        return null;
    }
}
