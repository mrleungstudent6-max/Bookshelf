/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.network;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.darkhax.bookshelf.util.ServerUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * Sends and receives messages using a single network channel. The protocol version of the
 * channel is compared while a player is joining, and players with an incompatible version are
 * not able to join.
 */
public class NetworkHelper {
    
    /**
     * The version that is given to the validators when the other side does not have the
     * channel.
     */
    public static final String ABSENT = "ABSENT";
    
    private final ResourceLocation channel;
    private final Supplier<String> protocolVersion;
    
    /**
     * Tests the version of the server. This runs on the client.
     */
    private final Predicate<String> clientValidator;
    
    /**
     * Tests the version of the client. This runs on the server.
     */
    private final Predicate<String> serverValidator;
    
    private final List<MessageType<?>> messages = new ArrayList<>();
    private final Map<Class<?>, Integer> messageIds = new HashMap<>();
    
    public NetworkHelper(String channelName, String protocolVersion) {
        
        this(new ResourceLocation(channelName), protocolVersion);
    }
    
    public NetworkHelper(ResourceLocation channelName, String protocolVersion) {
        
        this(channelName, () -> protocolVersion, protocolVersion::equals, protocolVersion::equals);
    }
    
    /**
     * @param channelName The ID of the channel.
     * @param protocolVersion Provides the version used by this side.
     * @param clientValidator Used on the client to test the version of the server.
     * @param serverValidator Used on the server to test the version of the client. This is
     *        given {@link #ABSENT} when the client does not have the channel.
     */
    public NetworkHelper(ResourceLocation channelName, Supplier<String> protocolVersion, Predicate<String> clientValidator, Predicate<String> serverValidator) {
        
        this.channel = channelName;
        this.protocolVersion = protocolVersion;
        this.clientValidator = clientValidator;
        this.serverValidator = serverValidator;
        
        ServerPlayNetworking.registerGlobalReceiver(channelName, (server, player, handler, buffer, sender) -> this.receive(buffer, new NetworkContext(server, player)));
        ServerLoginConnectionEvents.QUERY_START.register( (handler, server, sender, synchronizer) -> sender.sendPacket(channelName, PacketByteBufs.create().writeUtf(this.getProtocolVersion())));
        ServerLoginNetworking.registerGlobalReceiver(channelName, (server, handler, understood, buffer, synchronizer, sender) -> {
            
            final String clientVersion = understood ? buffer.readUtf(32767) : ABSENT;
            
            if (!this.serverValidator.test(clientVersion)) {
                
                handler.disconnect(new TextComponent(getMismatchMessage(channelName, this.getProtocolVersion(), clientVersion)));
            }
        });
        
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            
            ClientNetworkHandler.register(this);
        }
    }
    
    /**
     * Registers a message that is handled on the main thread. Both sides must register the same
     * messages in the same order.
     */
    public <T> void registerEnqueuedMessage (Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, NetworkContext> messageConsumer) {
        
        this.registerMessage(messageType, encoder, decoder, (message, context) -> context.enqueueWork( () -> messageConsumer.accept(message, context)));
    }
    
    /**
     * Registers a message that is handled on the network thread. Both sides must register the
     * same messages in the same order.
     */
    public <T> void registerMessage (Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, NetworkContext> messageConsumer) {
        
        if (this.messageIds.putIfAbsent(messageType, this.messages.size()) != null) {
            
            throw new IllegalArgumentException("The message " + messageType.getName() + " has already been registered to " + this.channel);
        }
        
        this.messages.add(new MessageType<>(encoder, decoder, messageConsumer));
    }
    
    /**
     * Sends a message to the server. This can only be used on the client.
     */
    public void sendToServer (Object message) {
        
        ClientNetworkHandler.send(this, this.encode(message));
    }
    
    /**
     * Sends a message to many players.
     */
    public void send (Collection<ServerPlayer> players, Object message) {
        
        for (final ServerPlayer player : players) {
            
            this.sendToPlayer(player, message);
        }
    }
    
    /**
     * Sends a message to a player.
     */
    public void sendToPlayer (ServerPlayer player, Object message) {
        
        ServerPlayNetworking.send(player, this.channel, this.encode(message));
    }
    
    /**
     * Sends a message to all the players in a dimension.
     */
    public void sendToDimension (ResourceKey<Level> dimension, Object message) {
        
        final ServerLevel level = getServer().getLevel(dimension);
        
        if (level != null) {
            
            this.send(PlayerLookup.world(level), message);
        }
    }
    
    /**
     * Sends a message to all the players that are close to a position.
     */
    public void sendToNearbyPlayers (double x, double y, double z, double radius, ResourceKey<Level> dimension, Object message) {
        
        final ServerLevel level = getServer().getLevel(dimension);
        
        if (level != null) {
            
            this.send(PlayerLookup.around(level, new Vec3(x, y, z), radius), message);
        }
    }
    
    /**
     * Sends a message to all the players that are close to a position.
     */
    public void sendToNearbyPlayers (BlockPos pos, double radius, ResourceKey<Level> dimension, Object message) {
        
        this.sendToNearbyPlayers(pos.getX(), pos.getY(), pos.getZ(), radius, dimension, message);
    }
    
    /**
     * Sends a message to all the players on the server.
     */
    public void sendToAllPlayers (Object message) {
        
        this.send(PlayerLookup.all(getServer()), message);
    }
    
    /**
     * Sends a message to all the players that have a chunk loaded.
     */
    public void sendToChunk (LevelChunk chunk, Object message) {
        
        this.send(PlayerLookup.tracking((ServerLevel) chunk.getLevel(), chunk.getPos()), message);
    }
    
    public ResourceLocation getChannel () {
        
        return this.channel;
    }
    
    public String getProtocolVersion () {
        
        return this.protocolVersion.get();
    }
    
    boolean isServerAccepted (String version) {
        
        return this.clientValidator.test(version);
    }
    
    void receive (FriendlyByteBuf buffer, NetworkContext context) {
        
        final int id = buffer.readVarInt();
        
        if (id < 0 || id >= this.messages.size()) {
            
            throw new IllegalArgumentException("Received an unknown message with ID " + id + " on channel " + this.channel);
        }
        
        this.messages.get(id).receive(buffer, context);
    }
    
    @SuppressWarnings("unchecked")
    private FriendlyByteBuf encode (Object message) {
        
        final Integer id = this.messageIds.get(message.getClass());
        
        if (id == null) {
            
            throw new IllegalArgumentException("The message " + message.getClass().getName() + " has not been registered to " + this.channel);
        }
        
        final FriendlyByteBuf buffer = PacketByteBufs.create();
        buffer.writeVarInt(id);
        ((MessageType<Object>) this.messages.get(id)).encoder.accept(message, buffer);
        return buffer;
    }
    
    static String getMismatchMessage (ResourceLocation channel, String serverVersion, String clientVersion) {
        
        return "Incompatible version of " + channel + ". Server: " + serverVersion + " Client: " + clientVersion;
    }
    
    private static MinecraftServer getServer () {
        
        final MinecraftServer server = ServerUtils.getCurrentServer();
        
        if (server == null) {
            
            throw new IllegalStateException("Messages can only be sent to players while a server is running.");
        }
        
        return server;
    }
    
    private static class MessageType<T> {
        
        private final BiConsumer<T, FriendlyByteBuf> encoder;
        private final Function<FriendlyByteBuf, T> decoder;
        private final BiConsumer<T, NetworkContext> consumer;
        
        private MessageType(BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, NetworkContext> consumer) {
            
            this.encoder = encoder;
            this.decoder = decoder;
            this.consumer = consumer;
        }
        
        private void receive (FriendlyByteBuf buffer, NetworkContext context) {
            
            this.consumer.accept(this.decoder.apply(buffer), context);
        }
    }
}
