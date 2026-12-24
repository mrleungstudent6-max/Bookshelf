package net.darkhax.bookshelf.crafting.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Holds the serializers for custom ingredient types. An ingredient JSON object uses a custom
 * type when it has a type property with the ID of a registered serializer.
 */
public final class IngredientSerializers {
    
    /**
     * Written in place of the item count to mark a custom ingredient in a packet. The vanilla
     * format never uses a negative count.
     */
    private static final int CUSTOM_MARKER = -1;
    
    private static final Map<ResourceLocation, IIngredientSerializer<?>> SERIALIZERS = new ConcurrentHashMap<>();
    
    private IngredientSerializers() {
        
    }
    
    /**
     * Registers a new ingredient serializer.
     *
     * @param id The ID of the ingredient type.
     * @param serializer The serializer for the type.
     */
    public static void register (ResourceLocation id, IIngredientSerializer<?> serializer) {
        
        if (SERIALIZERS.putIfAbsent(id, serializer) != null) {
            
            throw new IllegalStateException("Duplicate ingredient serializer: " + id);
        }
    }
    
    @Nullable
    public static IIngredientSerializer<?> get (ResourceLocation id) {
        
        return SERIALIZERS.get(id);
    }
    
    /**
     * Gets the ID of a registered serializer.
     */
    public static ResourceLocation getId (IIngredientSerializer<?> serializer) {
        
        for (final Map.Entry<ResourceLocation, IIngredientSerializer<?>> entry : SERIALIZERS.entrySet()) {
            
            if (entry.getValue() == serializer) {
                
                return entry.getKey();
            }
        }
        
        throw new IllegalStateException("The ingredient serializer " + serializer.getClass().getName() + " has not been registered.");
    }
    
    /**
     * Tries to read an ingredient that uses a custom type.
     *
     * @param json The JSON to read.
     * @return The ingredient, or null if the JSON should be handled by the vanilla code.
     */
    @Nullable
    public static Ingredient fromJson (@Nullable JsonElement json) {
        
        if (json != null && json.isJsonObject()) {
            
            final IIngredientSerializer<?> serializer = getSerializer(json);
            return serializer != null ? serializer.parse(json.getAsJsonObject()) : null;
        }
        
        if (json != null && json.isJsonArray()) {
            
            final JsonArray vanilla = new JsonArray();
            final List<Ingredient> ingredients = new ArrayList<>();
            
            for (final JsonElement element : json.getAsJsonArray()) {
                
                final IIngredientSerializer<?> serializer = getSerializer(element);
                
                if (serializer != null) {
                    
                    ingredients.add(serializer.parse(element.getAsJsonObject()));
                }
                
                else {
                    
                    vanilla.add(element);
                }
            }
            
            if (!ingredients.isEmpty()) {
                
                if (vanilla.size() > 0) {
                    
                    ingredients.add(Ingredient.fromJson(vanilla));
                }
                
                return ingredients.size() == 1 ? ingredients.get(0) : new IngredientCompound(ingredients);
            }
        }
        
        return null;
    }
    
    /**
     * Tries to read an ingredient that uses a custom type.
     *
     * @param buffer The buffer to read.
     * @return The ingredient, or null if the next ingredient uses the vanilla format. The
     *         position of the buffer will not have changed when null is returned.
     */
    @Nullable
    public static Ingredient fromNetwork (FriendlyByteBuf buffer) {
        
        final int start = buffer.readerIndex();
        
        if (buffer.readVarInt() != CUSTOM_MARKER) {
            
            buffer.readerIndex(start);
            return null;
        }
        
        final ResourceLocation id = buffer.readResourceLocation();
        final IIngredientSerializer<?> serializer = get(id);
        
        if (serializer == null) {
            
            throw new IllegalStateException("Received an ingredient of the unknown type " + id);
        }
        
        return serializer.parse(buffer);
    }
    
    /**
     * Writes a custom ingredient to a packet.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static void toNetwork (FriendlyByteBuf buffer, IngredientCustom ingredient) {
        
        final IIngredientSerializer serializer = ingredient.getSerializer();
        buffer.writeVarInt(CUSTOM_MARKER);
        buffer.writeResourceLocation(getId(serializer));
        serializer.write(buffer, ingredient);
    }
    
    @Nullable
    private static IIngredientSerializer<?> getSerializer (JsonElement json) {
        
        if (json.isJsonObject()) {
            
            final JsonElement type = ((JsonObject) json).get("type");
            
            if (type != null && type.isJsonPrimitive()) {
                
                final ResourceLocation id = ResourceLocation.tryParse(type.getAsString());
                return id != null ? get(id) : null;
            }
        }
        
        return null;
    }
}
