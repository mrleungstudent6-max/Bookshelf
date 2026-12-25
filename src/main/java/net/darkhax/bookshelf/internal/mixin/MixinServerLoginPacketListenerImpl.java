package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

/**
 * The networking API that is included in the mod uses the getter for the connection. Minecraft
 * added this getter in 1.14.4, so it is added here for older versions. The name is the
 * intermediary name of the getter.
 */
@Mixin(ServerLoginPacketListenerImpl.class)
public class MixinServerLoginPacketListenerImpl {
    
    @Shadow
    @Final
    public Connection connection;
    
    public Connection method_2872 () {
        
        return this.connection;
    }
}
