package net.darkhax.bookshelf.forge.mixin.patch.forge.conditions;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.darkhax.bookshelf.common.api.data.conditions.LoadConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(targets = "net.minecraftforge.common.crafting.conditions.ConditionCodec$OptionalConditionalDecoder", remap = false)
public class MixinOptionalConditionalDecoder {

    /**
     * Forge uses this decoder to test the conditions of registry entries and will skip the entry if the result is empty.
     */
    @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
    private void decode(DynamicOps<Object> ops, Object input, CallbackInfoReturnable<DataResult<Pair<Optional<Object>, Object>>> cir) {
        if (input instanceof JsonObject obj && !LoadConditions.canLoad(obj)) {
            cir.setReturnValue(DataResult.success(Pair.of(Optional.empty(), ops.empty())));
        }
    }
}
