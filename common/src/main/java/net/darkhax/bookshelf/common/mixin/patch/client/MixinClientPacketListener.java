package net.darkhax.bookshelf.common.mixin.patch.client;

import net.darkhax.bookshelf.common.impl.Constants;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientPacketListener.class, priority = 1005)
public class MixinClientPacketListener {

    /**
     * The client no longer has a recipe manager, however the server still sends this packet every time the recipes have
     * been reloaded.
     */
    @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    private void onRecipesUpdated(ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
        Constants.CLIENT_REVISION++;
    }
}
