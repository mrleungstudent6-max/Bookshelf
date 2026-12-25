package net.darkhax.bookshelf.util;

import javax.annotation.Nullable;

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
     * Changes the server that is running. This is called by Bookshelf.
     */
    public static void setCurrentServer (@Nullable MinecraftServer server) {
        
        currentServer = server;
    }
}
