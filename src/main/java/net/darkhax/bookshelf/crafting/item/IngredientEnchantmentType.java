package net.darkhax.bookshelf.crafting.item;

import java.util.List;

import com.google.gson.JsonObject;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class IngredientEnchantmentType extends IngredientCustom {
    
    public static Serializer create (EnchantmentCategory type) {
        
        return new Serializer(type);
    }
    
    private final Serializer serializer;
    private final EnchantmentCategory type;
    
    private IngredientEnchantmentType(EnchantmentCategory type, Serializer serializer, List<ItemStack> items) {
        
        super(items);
        this.serializer = serializer;
        this.type = type;
    }
    
    @Override
    public boolean test (ItemStack stack) {
        
        return this.type.canEnchant(stack.getItem());
    }
    
    @Override
    public IIngredientSerializer<IngredientEnchantmentType> getSerializer () {
        
        return this.serializer;
    }
    
    static class Serializer implements IIngredientSerializer<IngredientEnchantmentType> {
        
        private final EnchantmentCategory type;
        private IngredientEnchantmentType ingredient;
        
        private Serializer(EnchantmentCategory type) {
            
            this.type = type;
        }
        
        @Override
        public IngredientEnchantmentType parse (FriendlyByteBuf buffer) {
            
            return new IngredientEnchantmentType(this.type, this, readDisplayItems(buffer));
        }
        
        @Override
        public IngredientEnchantmentType parse (JsonObject json) {
            
            if (this.ingredient == null) {
                
                this.ingredient = new IngredientEnchantmentType(this.type, this, this.getMatchingItems());
            }
            
            return this.ingredient;
        }
        
        @Override
        public void write (FriendlyByteBuf buffer, IngredientEnchantmentType ingredient) {
            
            writeDisplayItems(buffer, ingredient);
        }
        
        private List<ItemStack> getMatchingItems () {
            
            final List<ItemStack> matchingItems = NonNullList.create();
            
            for (final Item item : Registry.ITEM) {
                
                if (this.type.canEnchant(item)) {
                    
                    matchingItems.add(new ItemStack(item));
                }
            }
            
            return matchingItems;
        }
    }
}
