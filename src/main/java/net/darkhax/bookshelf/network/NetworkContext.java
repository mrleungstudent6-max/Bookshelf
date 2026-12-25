package net.darkhax.bookshelf.network;

import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.thread.BlockableEventLoop;

/**
 * Information about a message that has been received.
 */
public class NetworkContext {
    
    private final BlockableEventLoop<?> executor;
    
    @Nullable
    private final ServerPlayer sender;
    
    public NetworkContext(BlockableEventLoop<?> executor, @Nullable ServerPlayer sender) {
        
        this.executor = executor;
        this.sender = sender;
    }
    
    /**
     * Gets the player that sent the message to the server.
     *
     * @return The player that sent the message. This is null when the message was sent by the
     *         server.
     */
    @Nullable
    public ServerPlayer getSender () {
        
        return this.sender;
    }
    
    /**
     * Checks if the message was received by the client.
     */
    public boolean isClient () {
        
        return this.sender == null;
    }
    
    /**
     * Runs code on the main thread of the side that received the message. Messages are received
     * on a network thread, which can not safely access the game.
     */
    public CompletableFuture<Void> enqueueWork (Runnable work) {
        
        return CompletableFuture.runAsync(work, this.executor);
    }
}
