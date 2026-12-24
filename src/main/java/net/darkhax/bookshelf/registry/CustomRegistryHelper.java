package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.apache.logging.log4j.Logger;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/**
 * Creates entirely new registries. This is the Fabric version of the
 * ForgeRegistryRegistryHelper.
 */
public class CustomRegistryHelper {
    
    private final String ownerId;
    private final Logger logger;
    private final Map<ResourceLocation, Registry<?>> registries = new HashMap<>();
    
    public CustomRegistryHelper(String ownerId, Logger logger) {
        
        this.ownerId = ownerId;
        this.logger = logger;
    }
    
    /**
     * Creates a new registry with the default settings. The registry can be used right away.
     *
     * @param <T> The type of value held by the registry.
     * @param id The path of the registry ID.
     * @param type The class of the values held by the registry.
     * @return The newly created registry.
     */
    public <T> MappedRegistry<T> register (String id, Class<T> type) {
        
        return this.register(id, type, UnaryOperator.identity());
    }
    
    /**
     * Creates a new registry. The registry can be used right away.
     *
     * @param <T> The type of value held by the registry.
     * @param id The path of the registry ID.
     * @param type The class of the values held by the registry.
     * @param settings A function that can configure the registry, for example to make it sync.
     * @return The newly created registry.
     */
    public <T> MappedRegistry<T> register (String id, Class<T> type, UnaryOperator<FabricRegistryBuilder<T, MappedRegistry<T>>> settings) {
        
        final ResourceLocation registryId = new ResourceLocation(this.ownerId, id);
        final MappedRegistry<T> registry = settings.apply(FabricRegistryBuilder.createSimple(type, registryId)).buildAndRegister();
        this.registries.put(registryId, registry);
        return registry;
    }
    
    public void initialize () {
        
        if (!this.registries.isEmpty()) {
            
            this.logger.info("Created {} new registries.", this.registries.size());
        }
    }
}
