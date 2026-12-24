package net.darkhax.bookshelf.crafting.item;

import java.util.Collections;

import com.google.gson.JsonObject;

import net.darkhax.bookshelf.util.StackUtils;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/**
 * An ingredient that only matches items which have the exact same NBT data. This has the same
 * properties as the forge:nbt ingredient.
 */
public class IngredientNBT extends IngredientCustom {
    
    public static final Serializer SERIALIZER = new Serializer();
    
    private final ItemStack stack;
    
    public IngredientNBT(ItemStack stack) {
        
        super(Collections.singletonList(stack));
        this.stack = stack;
    }
    
    @Override
    public boolean test (ItemStack input) {
        
        return input != null && this.stack.getItem() == input.getItem() && ItemStack.tagMatches(this.stack, input);
    }
    
    @Override
    public IIngredientSerializer<IngredientNBT> getSerializer () {
        
        return SERIALIZER;
    }
    
    static class Serializer implements IIngredientSerializer<IngredientNBT> {
        
        @Override
        public IngredientNBT parse (FriendlyByteBuf buffer) {
            
            return new IngredientNBT(buffer.readItem());
        }
        
        @Override
        public IngredientNBT parse (JsonObject json) {
            
            return new IngredientNBT(StackUtils.fromJson(json));
        }
        
        @Override
        public void write (FriendlyByteBuf buffer, IngredientNBT ingredient) {
            
            buffer.writeItem(ingredient.stack);
        }
        
        @Override
        public void write (JsonObject json, IngredientNBT ingredient) {
            
            json.addProperty("item", Registry.ITEM.getKey(ingredient.stack.getItem()).toString());
            json.addProperty("count", ingredient.stack.getCount());
            
            if (ingredient.stack.hasTag()) {
                
                json.addProperty("nbt", ingredient.stack.getTag().toString());
            }
        }
    }
}
