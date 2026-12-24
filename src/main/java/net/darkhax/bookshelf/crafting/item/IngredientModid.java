package net.darkhax.bookshelf.crafting.item;

import java.util.List;

import com.google.gson.JsonObject;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class IngredientModid extends IngredientCustom {
    
    public static final Serializer SERIALIZER = new Serializer();
    
    private final String modid;
    
    private IngredientModid(String modid, List<ItemStack> items) {
        
        super(items);
        this.modid = modid;
    }
    
    @Override
    public boolean test (ItemStack stack) {
        
        return !stack.isEmpty() && Registry.ITEM.getKey(stack.getItem()).getNamespace().equals(this.modid);
    }
    
    @Override
    public IIngredientSerializer<IngredientModid> getSerializer () {
        
        return SERIALIZER;
    }
    
    static class Serializer implements IIngredientSerializer<IngredientModid> {
        
        @Override
        public IngredientModid parse (FriendlyByteBuf buffer) {
            
            final String modid = buffer.readUtf(32767);
            return new IngredientModid(modid, readDisplayItems(buffer));
        }
        
        @Override
        public IngredientModid parse (JsonObject json) {
            
            final String modid = GsonHelper.getAsString(json, "modid");
            return new IngredientModid(modid, this.getMatchingItems(modid));
        }
        
        @Override
        public void write (FriendlyByteBuf buffer, IngredientModid ingredient) {
            
            buffer.writeUtf(ingredient.modid);
            
            writeDisplayItems(buffer, ingredient);
        }
        
        @Override
        public void write (JsonObject json, IngredientModid ingredient) {
            
            json.addProperty("modid", ingredient.modid);
        }
        
        private List<ItemStack> getMatchingItems (String modid) {
            
            final List<ItemStack> matchingItems = NonNullList.create();
            
            for (final Item item : Registry.ITEM) {
                
                if (Registry.ITEM.getKey(item).getNamespace().equals(modid)) {
                    
                    matchingItems.add(new ItemStack(item));
                }
            }
            
            return matchingItems;
        }
    }
}
