package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.darkhax.bookshelf.util.PlayerUtils;
import net.darkhax.bookshelf.util.ServerUtils;
import net.minecraft.server.MinecraftServer;

/**
 * Tracks when the server is running.
 */
@Mixin(MinecraftServer.class)
public class MixinMinecraftServer {
    
    @Inject(method = "runServer", at = @At("HEAD"))
    private void bookshelf$runServer (CallbackInfo info) {
        
        ServerUtils.setCurrentServer((MinecraftServer) (Object) this);
    }
    
    @Inject(method = "stopServer", at = @At("TAIL"))
    private void bookshelf$stopServer (CallbackInfo info) {
        
        PlayerUtils.clearFakePlayers();
        ServerUtils.setCurrentServer(null);
    }
}
