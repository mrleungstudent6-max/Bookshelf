package net.darkhax.bookshelf.network;

import java.util.concurrent.CompletableFuture;

import net.darkhax.bookshelf.Bookshelf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;

/**
 * The parts of the {@link NetworkHelper} that can only be loaded by the client.
 */
@Environment(EnvType.CLIENT)
final class ClientNetworkHandler {
    
    private ClientNetworkHandler() {
        
    }
    
    static void register (NetworkHelper helper) {
        
        ClientPlayNetworking.registerGlobalReceiver(helper.getChannel(), (client, handler, buffer, sender) -> helper.receive(buffer, new NetworkContext(client, null)));
        
        ClientLoginNetworking.registerGlobalReceiver(helper.getChannel(), (client, handler, buffer, listeners) -> {
            
            final String serverVersion = buffer.readUtf(32767);
            
            if (!helper.isServerAccepted(serverVersion)) {
                
                Bookshelf.LOG.error("The server uses version {} of the network channel {}, but the client uses {}.", serverVersion, helper.getChannel(), helper.getProtocolVersion());
                
                // Disconnecting on the network thread can show a generic reason to the player.
                final String reason = NetworkHelper.getMismatchMessage(helper.getChannel(), serverVersion, helper.getProtocolVersion());
                client.execute( () -> handler.connection.disconnect(new TextComponent(reason)));
            }
            
            return CompletableFuture.completedFuture(PacketByteBufs.create().writeUtf(helper.getProtocolVersion()));
        });
    }
    
    static void send (NetworkHelper helper, FriendlyByteBuf buffer) {
        
        ClientPlayNetworking.send(helper.getChannel(), buffer);
    }
}
