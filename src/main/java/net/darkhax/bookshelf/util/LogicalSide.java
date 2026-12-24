package net.darkhax.bookshelf.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/**
 * The logical sides of the game. A single player world has both a logical client and a logical
 * server.
 */
public enum LogicalSide {
    
    CLIENT,
    SERVER;
    
    public boolean isClient () {
        
        return this == CLIENT;
    }
    
    public boolean isServer () {
        
        return this == SERVER;
    }
    
    /**
     * Gets the logical side that the current thread belongs to.
     */
    public static LogicalSide getCurrent () {
        
        // The server thread and the network threads of the server are all named after it.
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER || Thread.currentThread().getName().contains("Server") ? SERVER : CLIENT;
    }
}
