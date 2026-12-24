package net.darkhax.bookshelf.crafting.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * The base for ingredients that have custom matching logic. Recipes will use
 * {@link #test(ItemStack)} instead of only comparing the item type.
 */
public abstract class IngredientCustom extends Ingredient {
    
    /**
     * @param displayItems The items that are displayed as options for this ingredient.
     */
    protected IngredientCustom(Collection<ItemStack> displayItems) {
        
        super(Stream.of(new StackList(displayItems)));
    }
    
    /**
     * Gets the serializer for the ingredient. This must be a registered serializer.
     */
    public abstract IIngredientSerializer<? extends Ingredient> getSerializer ();
    
    @Override
    public abstract boolean test (ItemStack stack);
    
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public JsonElement toJson () {
        
        final IIngredientSerializer serializer = this.getSerializer();
        final JsonObject json = new JsonObject();
        json.addProperty("type", IngredientSerializers.getId(serializer).toString());
        serializer.write(json, this);
        return json;
    }
    
    /**
     * Gets the items that are displayed for an ingredient. Unlike the vanilla getter this is
     * also available on a dedicated server.
     */
    public static ItemStack[] getDisplayItems (Ingredient ingredient) {
        
        ingredient.dissolve();
        return ingredient.itemStacks;
    }
    
    protected static void writeDisplayItems (FriendlyByteBuf buffer, Ingredient ingredient) {
        
        final ItemStack[] items = getDisplayItems(ingredient);
        buffer.writeVarInt(items.length);
        
        for (final ItemStack stack : items) {
            
            buffer.writeItem(stack);
        }
    }
    
    protected static List<ItemStack> readDisplayItems (FriendlyByteBuf buffer) {
        
        final int count = buffer.readVarInt();
        final List<ItemStack> items = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            
            items.add(buffer.readItem());
        }
        
        return items;
    }
    
    private static class StackList implements Ingredient.Value {
        
        private final Collection<ItemStack> items;
        
        private StackList(Collection<ItemStack> items) {
            
            this.items = Collections.unmodifiableCollection(items);
        }
        
        @Override
        public Collection<ItemStack> getItems () {
            
            return this.items;
        }
        
        @Override
        public JsonObject serialize () {
            
            throw new UnsupportedOperationException("Custom ingredients are written by their own serializer.");
        }
    }
}
