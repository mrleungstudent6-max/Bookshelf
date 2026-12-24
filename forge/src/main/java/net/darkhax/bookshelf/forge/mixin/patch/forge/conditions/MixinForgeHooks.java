package net.darkhax.bookshelf.forge.mixin.patch.forge.conditions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import net.darkhax.bookshelf.common.api.data.conditions.LoadConditions;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ForgeHooks.class, remap = false)
public class MixinForgeHooks {

    /**
     * Forge uses this method to test the conditions of reloadable JSON data and will skip the data if the result is null.
     */
    @Inject(method = "readConditional", at = @At("RETURN"), cancellable = true)
    private static void readConditional(DynamicOps<JsonElement> context, JsonElement json, CallbackInfoReturnable<JsonElement> cir) {
        if (cir.getReturnValue() instanceof JsonObject obj && !LoadConditions.canLoad(obj)) {
            cir.setReturnValue(null);
        }
    }
}
