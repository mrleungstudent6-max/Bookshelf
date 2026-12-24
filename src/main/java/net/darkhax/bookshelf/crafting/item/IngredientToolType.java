package net.darkhax.bookshelf.crafting.item;

import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.google.gson.JsonObject;

import net.darkhax.bookshelf.util.StackUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class IngredientToolType extends IngredientCustom {
    
    public static Serializer create (Predicate<Item> condition, @Nullable Tag<Item> type) {
        
        final Predicate<Item> itemPred = i -> condition.test(i);
        final Predicate<ItemStack> stackPred = s -> !s.isEmpty() && (itemPred.test(s.getItem()) || type != null && StackUtils.hasToolType(type, s));
        return new Serializer(itemPred, stackPred);
    }
    
    private final Serializer serializer;
    private final Predicate<ItemStack> stackPred;
    
    private IngredientToolType(Predicate<ItemStack> stackPred, Serializer serializer, List<ItemStack> items) {
        
        super(items);
        this.serializer = serializer;
        this.stackPred = stackPred;
    }
    
    @Override
    public boolean test (ItemStack stack) {
        
        return this.stackPred.test(stack);
    }
    
    @Override
    public IIngredientSerializer<IngredientToolType> getSerializer () {
        
        return this.serializer;
    }
    
    static class Serializer implements IIngredientSerializer<IngredientToolType> {
        
        final Predicate<Item> itemPred;
        final Predicate<ItemStack> stackPred;
        
        private IngredientToolType ingredient;
        
        private Serializer(Predicate<Item> itemPred, Predicate<ItemStack> stackPred) {
            
            this.itemPred = itemPred;
            this.stackPred = stackPred;
        }
        
        @Override
        public IngredientToolType parse (FriendlyByteBuf buffer) {
            
            return new IngredientToolType(this.stackPred, this, readDisplayItems(buffer));
        }
        
        @Override
        public IngredientToolType parse (JsonObject json) {
            
            if (this.ingredient == null) {
                
                this.ingredient = new IngredientToolType(this.stackPred, this, this.getMatchingItems());
            }
            
            return this.ingredient;
        }
        
        @Override
        public void write (FriendlyByteBuf buffer, IngredientToolType ingredient) {
            
            writeDisplayItems(buffer, ingredient);
        }
        
        private List<ItemStack> getMatchingItems () {
            
            final List<ItemStack> matchingItems = NonNullList.create();
            
            for (final Item item : Registry.ITEM) {
                
                if (this.itemPred.test(item)) {
                    
                    matchingItems.add(new ItemStack(item));
                }
            }
            
            return matchingItems;
        }
    }
}
