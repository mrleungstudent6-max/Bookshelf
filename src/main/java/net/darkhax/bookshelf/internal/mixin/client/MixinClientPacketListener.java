package net.darkhax.bookshelf.internal.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.darkhax.bookshelf.registry.RecipeTypeRegistry;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.world.item.crafting.RecipeManager;

/**
 * Notifies the recipe type registries when the client has received the recipes.
 */
@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {
    
    @Shadow
    @Final
    private RecipeManager recipeManager;
    
    @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    private void bookshelf$onRecipesSynced (ClientboundUpdateRecipesPacket packet, CallbackInfo info) {
        
        RecipeTypeRegistry.onRecipesSynced(this.recipeManager);
    }
}
