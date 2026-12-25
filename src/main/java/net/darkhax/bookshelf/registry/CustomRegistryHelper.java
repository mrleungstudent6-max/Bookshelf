package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.Logger;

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
     * Creates a new registry. The registry can be used right away.
     *
     * @param <T> The type of value held by the registry.
     * @param id The path of the registry ID.
     * @return The newly created registry.
     */
    public <T> MappedRegistry<T> register (String id) {
        
        final ResourceLocation registryId = new ResourceLocation(this.ownerId, id);
        final MappedRegistry<T> registry = createRegistry(registryId);
        this.registries.put(registryId, registry);
        return registry;
    }
    
    /**
     * Creates a new registry and adds it to the registry of registries.
     */
    public static <T> MappedRegistry<T> createRegistry (ResourceLocation id) {
        
        return Registry.REGISTRY.register(id, new MappedRegistry<T>());
    }
    
    public void initialize () {
        
        if (!this.registries.isEmpty()) {
            
            this.logger.info("Created {} new registries.", this.registries.size());
        }
    }
}
