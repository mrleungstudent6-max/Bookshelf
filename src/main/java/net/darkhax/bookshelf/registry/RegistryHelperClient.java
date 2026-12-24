package net.darkhax.bookshelf.registry;

import org.apache.logging.log4j.Logger;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;


@Environment(EnvType.CLIENT)
public class RegistryHelperClient extends RegistryHelper {
    
    public final SpriteRegistry sprites;
    
    public RegistryHelperClient(String ownerId, Logger logger) {
        
        super(ownerId, logger);
        this.sprites = new SpriteRegistry(ownerId, logger);
    }
    
    @Override
    public void initialize () {
        
        super.initialize();
        
        this.sprites.initialize();
    }
}
