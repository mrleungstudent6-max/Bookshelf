package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.apache.logging.log4j.Logger;

import net.darkhax.bookshelf.util.RecipeUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

public class RecipeTypeRegistry {
    
    /**
     * The registries that have at least one recipe type.
     */
    private static final List<RecipeTypeRegistry> INSTANCES = new CopyOnWriteArrayList<>();
    
    /**
     * Called when the client has received the recipes from the server.
     */
    public static void onRecipesSynced (RecipeManager manager) {
        
        INSTANCES.forEach(registry -> registry.logRecipes(manager));
    }
    
    private final String ownerId;
    private final Logger logger;
    private final Map<ResourceLocation, RecipeType<?>> recipeTypes;
    
    public RecipeTypeRegistry(String ownerId, Logger logger) {
        
        this.ownerId = ownerId;
        this.logger = logger;
        this.recipeTypes = new HashMap<>();
    }
    
    public <T extends Recipe<?>> RecipeType<T> register (final String key) {
        
        final ResourceLocation id = new ResourceLocation(this.ownerId, key);
        final RecipeType<T> type = RecipeType.register(this.ownerId + ":" + key);
        this.recipeTypes.put(id, type);
        return type;
    }
    
    public void initialize () {
        
        if (!this.recipeTypes.isEmpty()) {
            
            INSTANCES.add(this);
        }
    }
    
    private void logRecipes (RecipeManager manager) {
        
        for (final RecipeType<?> type : this.recipeTypes.values()) {
            
            final Map<ResourceLocation, ?> recipes = RecipeUtils.getRecipes(type, manager);
            final int namespaces = recipes.keySet().stream().map(ResourceLocation::getNamespace).collect(Collectors.toSet()).size();
            this.logger.info("Loaded {} {} recipes from {} namespaces", recipes.size(), type.toString(), namespaces);
        }
    }
}
