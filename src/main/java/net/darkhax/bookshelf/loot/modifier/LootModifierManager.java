package net.darkhax.bookshelf.loot.modifier;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import net.darkhax.bookshelf.Bookshelf;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Loads global loot modifiers from data packs. The files use the same format and locations as
 * Forge, which allows the same data pack to be used with both.
 *
 * The modifiers are read from data/namespace/loot_modifiers. A modifier is only active if it
 * was added to the entries of loot_modifiers/global_loot_modifiers.json in the forge or the
 * bookshelf namespace.
 */
public class LootModifierManager implements IdentifiableResourceReloadListener, ResourceManagerReloadListener {
    
    public static final LootModifierManager INSTANCE = new LootModifierManager();
    
    private static final ResourceLocation ID = new ResourceLocation("bookshelf", "loot_modifiers");
    private static final String FOLDER = "loot_modifiers";
    private static final Gson GSON = LootTables.GSON;
    private static final String[] LIST_NAMESPACES = { "forge", "bookshelf" };
    
    private Map<ResourceLocation, LootModifier> modifiers = ImmutableMap.of();
    
    private LootModifierManager() {
        
    }
    
    @Override
    public ResourceLocation getFabricId () {
        
        return ID;
    }
    
    /**
     * Gets all the active modifiers in the order that they are applied.
     */
    public Collection<LootModifier> getModifiers () {
        
        return this.modifiers.values();
    }
    
    /**
     * Applies all the active modifiers to newly generated loot.
     */
    public List<ItemStack> modifyLoot (List<ItemStack> loot, LootContext context) {
        
        List<ItemStack> modified = loot;
        
        for (final LootModifier modifier : this.modifiers.values()) {
            
            modified = modifier.apply(modified, context);
        }
        
        return modified;
    }
    
    @Override
    public void onResourceManagerReload (ResourceManager manager) {
        
        final ImmutableMap.Builder<ResourceLocation, LootModifier> builder = ImmutableMap.builder();
        
        for (final ResourceLocation id : getActiveModifiers(manager)) {
            
            try {
                
                builder.put(id, readModifier(id, readFile(id, manager)));
            }
            
            catch (final Exception e) {
                
                Bookshelf.LOG.error("Couldn't parse loot modifier {}", id, e);
            }
        }
        
        this.modifiers = builder.build();
        
        if (!this.modifiers.isEmpty()) {
            
            Bookshelf.LOG.info("Loaded {} global loot modifiers.", this.modifiers.size());
        }
    }
    
    private static JsonElement readFile (ResourceLocation id, ResourceManager manager) throws IOException {
        
        try (Resource resource = manager.getResource(new ResourceLocation(id.getNamespace(), FOLDER + "/" + id.getPath() + ".json")); Reader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            
            return GSON.fromJson(reader, JsonElement.class);
        }
        
        catch (final FileNotFoundException e) {
            
            throw new JsonParseException("The file for the loot modifier does not exist.", e);
        }
    }
    
    private static LootModifier readModifier (ResourceLocation id, JsonElement json) {
        
        final JsonObject obj = GsonHelper.convertToJsonObject(json, "loot modifier");
        final LootItemCondition[] conditions = obj.has("conditions") ? GSON.fromJson(obj.get("conditions"), LootItemCondition[].class) : new LootItemCondition[0];
        final ResourceLocation type = new ResourceLocation(GsonHelper.getAsString(obj, "type", id.toString()));
        final LootModifierSerializer<?> serializer = LootModifierSerializer.REGISTRY.get(type);
        
        if (serializer == null) {
            
            throw new JsonParseException("Unknown loot modifier type " + type);
        }
        
        return serializer.read(id, obj, conditions);
    }
    
    private static Set<ResourceLocation> getActiveModifiers (ResourceManager manager) {
        
        final Set<ResourceLocation> active = new LinkedHashSet<>();
        
        for (final String namespace : LIST_NAMESPACES) {
            
            final Set<ResourceLocation> found = new LinkedHashSet<>();
            final ResourceLocation listId = new ResourceLocation(namespace, FOLDER + "/global_loot_modifiers.json");
            
            try {
                
                for (final Resource resource : manager.getResources(listId)) {
                    
                    try (Resource toClose = resource; Reader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                        
                        final JsonObject json = GSON.fromJson(reader, JsonObject.class);
                        
                        if (GsonHelper.getAsBoolean(json, "replace", false)) {
                            
                            found.clear();
                        }
                        
                        for (final JsonElement entry : GsonHelper.getAsJsonArray(json, "entries")) {
                            
                            // Entries that are defined again are moved to the end.
                            final ResourceLocation id = new ResourceLocation(entry.getAsString());
                            found.remove(id);
                            found.add(id);
                        }
                    }
                    
                    catch (final RuntimeException | IOException e) {
                        
                        Bookshelf.LOG.error("Couldn't read global loot modifier list {} in data pack {}", listId, resource.getSourceName(), e);
                    }
                }
            }
            
            catch (final FileNotFoundException e) {
                
                // No data pack has any modifiers for this namespace.
            }
            
            catch (final IOException e) {
                
                Bookshelf.LOG.error("Couldn't read global loot modifier list from {}", listId, e);
            }
            
            active.addAll(found);
        }
        
        return active;
    }
}
