package net.darkhax.bookshelf.loot.modifier;

import com.google.gson.JsonObject;

import net.darkhax.bookshelf.registry.CustomRegistryHelper;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Reads and writes a type of loot modifier.
 *
 * @param <T> The type of loot modifier.
 */
public abstract class LootModifierSerializer<T extends LootModifier> {
    
    /**
     * A registry containing all the types of loot modifiers.
     */
    public static final MappedRegistry<LootModifierSerializer<?>> REGISTRY = CustomRegistryHelper.createRegistry(new ResourceLocation("bookshelf", "loot_modifier_serializers"));
    
    public abstract T read (ResourceLocation location, JsonObject object, LootItemCondition[] conditions);
    
    public abstract JsonObject write (T instance);
}
