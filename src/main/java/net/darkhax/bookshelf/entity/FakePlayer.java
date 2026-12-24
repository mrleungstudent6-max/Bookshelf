package net.darkhax.bookshelf.entity;

import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import net.darkhax.bookshelf.util.ServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQuery;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ServerboundContainerAckPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import net.minecraft.network.protocol.game.ServerboundEntityTagQuery;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.network.protocol.game.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundPickItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.network.protocol.game.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetStructureBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.Stat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A player that is not controlled by a real person. Mods use these to perform actions that need
 * a player, like using an item. This is the Fabric version of Forge's FakePlayer.
 */
public class FakePlayer extends ServerPlayer {
    
    public FakePlayer(ServerLevel world, GameProfile profile) {
        
        super(world.getServer(), world, profile, new ServerPlayerGameMode(world));
        this.connection = new FakePlayerNetHandler(world.getServer(), this);
    }
    
    @Override
    public Vec3 position () {
        
        return Vec3.ZERO;
    }
    
    @Override
    public BlockPos blockPosition () {
        
        return BlockPos.ZERO;
    }
    
    @Override
    public void displayClientMessage (Component component, boolean actionBar) {
        
    }
    
    @Override
    public void sendMessage (Component component, UUID sender) {
        
    }
    
    @Override
    public void awardStat (Stat<?> stat, int amount) {
        
    }
    
    @Override
    public boolean isInvulnerableTo (DamageSource source) {
        
        return true;
    }
    
    @Override
    public boolean canHarmPlayer (Player player) {
        
        return false;
    }
    
    @Override
    public void die (DamageSource source) {
        
    }
    
    @Override
    public void tick () {
        
    }
    
    @Override
    public void updateOptions (ServerboundClientInformationPacket packet) {
        
    }
    
    @Override
    @Nullable
    public MinecraftServer getServer () {
        
        return ServerUtils.getCurrentServer();
    }
    
    /**
     * A connection that ignores everything, because there is no client to talk to.
     */
    private static class FakePlayerNetHandler extends ServerGamePacketListenerImpl {
        
        private static final Connection DUMMY_CONNECTION = new Connection(PacketFlow.CLIENTBOUND);
        
        public FakePlayerNetHandler(MinecraftServer server, ServerPlayer player) {
            
            super(server, DUMMY_CONNECTION, player);
        }
        
        @Override
        public void tick () {
            
        }
        
        @Override
        public void resetPosition () {
            
        }
        
        @Override
        public void disconnect (Component component) {
            
        }
        
        @Override
        public void handlePlayerInput (ServerboundPlayerInputPacket serverboundPlayerInputPacket) {
            
        }
        
        @Override
        public void handleMoveVehicle (ServerboundMoveVehiclePacket serverboundMoveVehiclePacket) {
            
        }
        
        @Override
        public void handleAcceptTeleportPacket (ServerboundAcceptTeleportationPacket serverboundAcceptTeleportationPacket) {
            
        }
        
        @Override
        public void handleRecipeBookSeenRecipePacket (ServerboundRecipeBookSeenRecipePacket serverboundRecipeBookSeenRecipePacket) {
            
        }
        
        @Override
        public void handleRecipeBookChangeSettingsPacket (ServerboundRecipeBookChangeSettingsPacket serverboundRecipeBookChangeSettingsPacket) {
            
        }
        
        @Override
        public void handleSeenAdvancements (ServerboundSeenAdvancementsPacket serverboundSeenAdvancementsPacket) {
            
        }
        
        @Override
        public void handleCustomCommandSuggestions (ServerboundCommandSuggestionPacket serverboundCommandSuggestionPacket) {
            
        }
        
        @Override
        public void handleSetCommandBlock (ServerboundSetCommandBlockPacket serverboundSetCommandBlockPacket) {
            
        }
        
        @Override
        public void handleSetCommandMinecart (ServerboundSetCommandMinecartPacket serverboundSetCommandMinecartPacket) {
            
        }
        
        @Override
        public void handlePickItem (ServerboundPickItemPacket serverboundPickItemPacket) {
            
        }
        
        @Override
        public void handleRenameItem (ServerboundRenameItemPacket serverboundRenameItemPacket) {
            
        }
        
        @Override
        public void handleSetBeaconPacket (ServerboundSetBeaconPacket serverboundSetBeaconPacket) {
            
        }
        
        @Override
        public void handleSetStructureBlock (ServerboundSetStructureBlockPacket serverboundSetStructureBlockPacket) {
            
        }
        
        @Override
        public void handleSetJigsawBlock (ServerboundSetJigsawBlockPacket serverboundSetJigsawBlockPacket) {
            
        }
        
        @Override
        public void handleJigsawGenerate (ServerboundJigsawGeneratePacket serverboundJigsawGeneratePacket) {
            
        }
        
        @Override
        public void handleSelectTrade (ServerboundSelectTradePacket serverboundSelectTradePacket) {
            
        }
        
        @Override
        public void handleEditBook (ServerboundEditBookPacket serverboundEditBookPacket) {
            
        }
        
        @Override
        public void handleEntityTagQuery (ServerboundEntityTagQuery serverboundEntityTagQuery) {
            
        }
        
        @Override
        public void handleBlockEntityTagQuery (ServerboundBlockEntityTagQuery serverboundBlockEntityTagQuery) {
            
        }
        
        @Override
        public void handleMovePlayer (ServerboundMovePlayerPacket serverboundMovePlayerPacket) {
            
        }
        
        @Override
        public void teleport (double d, double e, double f, float g, float h) {
            
        }
        
        @Override
        public void teleport (double d, double e, double f, float g, float h, Set<ClientboundPlayerPositionPacket.RelativeArgument> set) {
            
        }
        
        @Override
        public void handlePlayerAction (ServerboundPlayerActionPacket serverboundPlayerActionPacket) {
            
        }
        
        @Override
        public void handleUseItemOn (ServerboundUseItemOnPacket serverboundUseItemOnPacket) {
            
        }
        
        @Override
        public void handleUseItem (ServerboundUseItemPacket serverboundUseItemPacket) {
            
        }
        
        @Override
        public void handleTeleportToEntityPacket (ServerboundTeleportToEntityPacket serverboundTeleportToEntityPacket) {
            
        }
        
        @Override
        public void handleResourcePackResponse (ServerboundResourcePackPacket serverboundResourcePackPacket) {
            
        }
        
        @Override
        public void handlePaddleBoat (ServerboundPaddleBoatPacket serverboundPaddleBoatPacket) {
            
        }
        
        @Override
        public void onDisconnect (Component component) {
            
        }
        
        @Override
        public void send (Packet<?> packet) {
            
        }
        
        @Override
        public void send (Packet<?> packet, @Nullable GenericFutureListener<? extends Future<? super Void>> genericFutureListener) {
            
        }
        
        @Override
        public void handleSetCarriedItem (ServerboundSetCarriedItemPacket serverboundSetCarriedItemPacket) {
            
        }
        
        @Override
        public void handleChat (ServerboundChatPacket serverboundChatPacket) {
            
        }
        
        @Override
        public void handleAnimate (ServerboundSwingPacket serverboundSwingPacket) {
            
        }
        
        @Override
        public void handlePlayerCommand (ServerboundPlayerCommandPacket serverboundPlayerCommandPacket) {
            
        }
        
        @Override
        public void handleInteract (ServerboundInteractPacket serverboundInteractPacket) {
            
        }
        
        @Override
        public void handleClientCommand (ServerboundClientCommandPacket serverboundClientCommandPacket) {
            
        }
        
        @Override
        public void handleContainerClose (ServerboundContainerClosePacket serverboundContainerClosePacket) {
            
        }
        
        @Override
        public void handleContainerClick (ServerboundContainerClickPacket serverboundContainerClickPacket) {
            
        }
        
        @Override
        public void handlePlaceRecipe (ServerboundPlaceRecipePacket serverboundPlaceRecipePacket) {
            
        }
        
        @Override
        public void handleContainerButtonClick (ServerboundContainerButtonClickPacket serverboundContainerButtonClickPacket) {
            
        }
        
        @Override
        public void handleSetCreativeModeSlot (ServerboundSetCreativeModeSlotPacket serverboundSetCreativeModeSlotPacket) {
            
        }
        
        @Override
        public void handleContainerAck (ServerboundContainerAckPacket serverboundContainerAckPacket) {
            
        }
        
        @Override
        public void handleSignUpdate (ServerboundSignUpdatePacket serverboundSignUpdatePacket) {
            
        }
        
        @Override
        public void handleKeepAlive (ServerboundKeepAlivePacket serverboundKeepAlivePacket) {
            
        }
        
        @Override
        public void handlePlayerAbilities (ServerboundPlayerAbilitiesPacket serverboundPlayerAbilitiesPacket) {
            
        }
        
        @Override
        public void handleClientInformation (ServerboundClientInformationPacket serverboundClientInformationPacket) {
            
        }
        
        @Override
        public void handleCustomPayload (ServerboundCustomPayloadPacket serverboundCustomPayloadPacket) {
            
        }
        
        @Override
        public void handleChangeDifficulty (ServerboundChangeDifficultyPacket serverboundChangeDifficultyPacket) {
            
        }
        
        @Override
        public void handleLockDifficulty (ServerboundLockDifficultyPacket serverboundLockDifficultyPacket) {
            
        }
    }
}
