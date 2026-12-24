package net.darkhax.bookshelf.data;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.google.gson.JsonObject;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.HashCache;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * A layer on RecipeProvider which aims to improve the readability of your data generator code.
 *
 * @param <T> The type of recipes to generate.
 */
public abstract class RecipeProviderBase<T extends FinishedRecipe> extends RecipeProvider {
    
    @Nullable
    private Consumer<FinishedRecipe> recipes;
    
    private final DataGenerator generator;
    
    public RecipeProviderBase(DataGenerator generator) {
        
        super(generator);
        this.generator = generator;
    }
    
    @Override
    public void run (HashCache cache) throws IOException {
        
        final Path output = this.generator.getOutputFolder();
        final Set<ResourceLocation> ids = new HashSet<>();
        
        this.buildRecipes(recipe -> {
            
            final ResourceLocation id = recipe.getId();
            
            if (!ids.add(id)) {
                
                throw new IllegalStateException("Duplicate recipe " + id);
            }
            
            RecipeProvider.saveRecipe(cache, recipe.serializeRecipe(), output.resolve("data/" + id.getNamespace() + "/recipes/" + id.getPath() + ".json"));
            
            final JsonObject advancement = recipe.serializeAdvancement();
            
            if (advancement != null) {
                
                final ResourceLocation advancementId = recipe.getAdvancementId();
                this.writeAdvancement(cache, advancement, output.resolve("data/" + advancementId.getNamespace() + "/advancements/" + advancementId.getPath() + ".json"));
            }
        });
    }
    
    protected void buildRecipes (Consumer<FinishedRecipe> recipes) {
        
        this.recipes = recipes;
        this.register(recipes);
        this.recipes = null;
    }
    
    protected void writeAdvancement (HashCache cache, JsonObject advancementJson, Path path) {
        
        // Ignore advancements by default.
    }
    
    /**
     * Gets the recipe consumer. This is used to add a recipe to the data generator.
     *
     * @return The recipe consumer used to add recipes to the generator.
     */
    @Nullable
    public Consumer<FinishedRecipe> getRecipeConsumer () {
        
        return this.recipes;
    }
    
    /**
     * Adds a new recipe to be generated.
     *
     * @param recipe The recipe to be generated.
     */
    public void addRecipe (T recipe) {
        
        this.recipes.accept(recipe);
    }
    
    /**
     * Register all your recipes in here. The {@link #recipes} field will be bound allowing
     * {@link #getRecipeConsumer()} to be used.
     *
     * @param recipes The normal recipe consumer. This will be the same value as
     *        {@link #getRecipeConsumer()}.
     */
    public abstract void register (Consumer<FinishedRecipe> recipes);
    
    /**
     * Gets the modid that owns the recipes being generated. Can be used by helper functions to
     * generate your recipes.
     *
     * @return The modid that owns the recipe provider.
     */
    public abstract String getModId ();
}
