package net.darkhax.bookshelf.crafting.item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * An ingredient that matches when any of its child ingredients match. This is created when an
 * array of ingredients contains custom ingredient types.
 */
public class IngredientCompound extends IngredientCustom {
    
    public static final Serializer SERIALIZER = new Serializer();
    
    private final List<Ingredient> children;
    
    public IngredientCompound(List<Ingredient> children) {
        
        super(children.stream().flatMap(child -> Arrays.stream(getDisplayItems(child))).collect(Collectors.toList()));
        this.children = children;
    }
    
    @Override
    public boolean test (ItemStack stack) {
        
        return stack != null && this.children.stream().anyMatch(child -> child.test(stack));
    }
    
    @Override
    public IIngredientSerializer<IngredientCompound> getSerializer () {
        
        return SERIALIZER;
    }
    
    @Override
    public JsonElement toJson () {
        
        final JsonArray json = new JsonArray();
        
        for (final Ingredient child : this.children) {
            
            final JsonElement element = child.toJson();
            
            if (element.isJsonArray()) {
                
                json.addAll(element.getAsJsonArray());
            }
            
            else {
                
                json.add(element);
            }
        }
        
        return json;
    }
    
    static class Serializer implements IIngredientSerializer<IngredientCompound> {
        
        @Override
        public IngredientCompound parse (FriendlyByteBuf buffer) {
            
            final int count = buffer.readVarInt();
            final List<Ingredient> children = new ArrayList<>();
            
            for (int i = 0; i < count; i++) {
                
                children.add(Ingredient.fromNetwork(buffer));
            }
            
            return new IngredientCompound(children);
        }
        
        @Override
        public IngredientCompound parse (JsonObject json) {
            
            final List<Ingredient> children = new ArrayList<>();
            
            for (final JsonElement element : GsonHelper.getAsJsonArray(json, "ingredients")) {
                
                children.add(Ingredient.fromJson(element));
            }
            
            return new IngredientCompound(children);
        }
        
        @Override
        public void write (FriendlyByteBuf buffer, IngredientCompound ingredient) {
            
            buffer.writeVarInt(ingredient.children.size());
            
            for (final Ingredient child : ingredient.children) {
                
                child.toNetwork(buffer);
            }
        }
    }
}
