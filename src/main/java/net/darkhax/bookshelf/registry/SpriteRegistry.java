package net.darkhax.bookshelf.registry;

import org.apache.logging.log4j.Logger;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class SpriteRegistry {
    
    private final String ownerId;
    private final Logger logger;
    
    private final Multimap<ResourceLocation, ResourceLocation> sprites;
    
    public SpriteRegistry(String ownerId, Logger logger) {
        
        this.ownerId = ownerId;
        this.logger = logger;
        this.sprites = ArrayListMultimap.create();
    }
    
    public void initialize () {
        
        if (!this.sprites.isEmpty()) {
            
            for (final ResourceLocation atlas : this.sprites.keySet()) {
                
                ClientSpriteRegistryCallback.event(atlas).register( (texture, registry) -> this.registerSprites(atlas, registry));
            }
        }
    }
    
    public ResourceLocation registerSprite (ResourceLocation atlas, String sprite) {
        
        return this.registerSprite(atlas, new ResourceLocation(this.ownerId, sprite));
    }
    
    public ResourceLocation registerSprite (ResourceLocation atlas, ResourceLocation sprite) {
        
        this.sprites.put(atlas, sprite);
        return sprite;
    }
    
    private void registerSprites (ResourceLocation atlas, ClientSpriteRegistryCallback.Registry registry) {
        
        for (final ResourceLocation toAdd : this.sprites.get(atlas)) {
            
            registry.register(toAdd);
        }
        
        this.logger.info("Registered {} sprite injections.", this.sprites.get(atlas).size());
    }
}
