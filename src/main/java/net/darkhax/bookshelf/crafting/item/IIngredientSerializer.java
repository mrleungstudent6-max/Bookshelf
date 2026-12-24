package net.darkhax.bookshelf.crafting.item;

import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Reads and writes a custom type of ingredient. Serializers must be registered using
 * {@link IngredientSerializers#register(net.minecraft.resources.ResourceLocation, IIngredientSerializer)}.
 *
 * @param <T> The type of ingredient handled by the serializer.
 */
public interface IIngredientSerializer<T extends Ingredient> {
    
    /**
     * Reads the ingredient from a packet.
     */
    T parse (FriendlyByteBuf buffer);
    
    /**
     * Reads the ingredient from JSON.
     */
    T parse (JsonObject json);
    
    /**
     * Writes the ingredient to a packet.
     */
    void write (FriendlyByteBuf buffer, T ingredient);
    
    /**
     * Writes the ingredient to JSON. The type property is added automatically.
     */
    default void write (JsonObject json, T ingredient) {
        
    }
}
