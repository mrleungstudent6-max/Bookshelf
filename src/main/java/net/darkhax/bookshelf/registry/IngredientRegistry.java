package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Map;

import org.apache.logging.log4j.Logger;

import net.darkhax.bookshelf.crafting.item.IIngredientSerializer;
import net.darkhax.bookshelf.crafting.item.IngredientSerializers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

public class IngredientRegistry {
    
    private final String ownerId;
    private final Logger logger;
    
    private final Map<ResourceLocation, IIngredientSerializer<?>> serializers;
    
    public IngredientRegistry(String ownerId, Logger logger) {
        
        this.ownerId = ownerId;
        this.logger = logger;
        this.serializers = new HashMap<>();
    }
    
    public <T extends Ingredient> IIngredientSerializer<T> register (String id, IIngredientSerializer<T> serializer) {
        
        this.serializers.put(new ResourceLocation(this.ownerId, id), serializer);
        return serializer;
    }
    
    public void initialize () {
        
        if (!this.serializers.isEmpty()) {
            
            this.registerIngredientSerializers();
        }
    }
    
    private void registerIngredientSerializers () {
        
        for (final Entry<ResourceLocation, IIngredientSerializer<?>> serializer : this.serializers.entrySet()) {
            
            IngredientSerializers.register(serializer.getKey(), serializer.getValue());
        }
        
        this.logger.info("Registered {} ingredient serializers.", this.serializers.size());
    }
}
