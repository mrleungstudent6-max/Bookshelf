package net.darkhax.bookshelf.util;

import javax.annotation.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

/**
 * Keeps track of the server that is currently running.
 */
public final class ServerUtils {
    
    @Nullable
    private static volatile MinecraftServer currentServer;
    
    private ServerUtils() {
        
    }
    
    /**
     * Gets the dedicated or integrated server that is currently running.
     */
    @Nullable
    public static MinecraftServer getCurrentServer () {
        
        return currentServer;
    }
    
    /**
     * Starts tracking the server. This is called by Bookshelf.
     */
    public static void init () {
        
        ServerLifecycleEvents.SERVER_STARTING.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> currentServer = null);
    }
}
