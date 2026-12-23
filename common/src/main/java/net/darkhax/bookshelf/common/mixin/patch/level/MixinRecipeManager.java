package net.darkhax.bookshelf.common.mixin.patch.level;

import net.darkhax.bookshelf.common.impl.Constants;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public class MixinRecipeManager {

    /**
     * The recipe manager only exists on the logical server, so every reload invalidates the server caches.
     */
    @Inject(method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("RETURN"))
    private void onReload(RecipeMap recipes, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        Constants.SERVER_REVISION++;
    }
}
