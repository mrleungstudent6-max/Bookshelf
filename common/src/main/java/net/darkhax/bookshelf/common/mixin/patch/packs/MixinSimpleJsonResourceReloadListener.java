package net.darkhax.bookshelf.common.mixin.patch.packs;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.darkhax.bookshelf.common.api.data.conditions.LoadConditions;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(SimpleJsonResourceReloadListener.class)
public class MixinSimpleJsonResourceReloadListener {

    /**
     * A marker result for entries that were skipped because their load conditions were not met.
     */
    @Unique
    private static final DataResult<?> BOOKSHELF$SKIPPED = DataResult.error(() -> "Bookshelf load conditions were not met.");

    /**
     * This patch introduces load conditions for all JSON based resource loaders, including recipes and loot tables. These
     * conditions are independent of the loader platform allowing them to be used in loader agnostic sourcesets.
     */
    @WrapOperation(method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;", remap = false))
    private static DataResult<?> bookshelf$testLoadConditions(Codec<?> codec, DynamicOps<?> ops, Object input, Operation<DataResult<?>> original) {
        return input instanceof JsonObject obj && !LoadConditions.canLoad(obj) ? BOOKSHELF$SKIPPED : original.call(codec, ops, input);
    }

    /**
     * Prevents intentionally skipped entries from being logged as errors.
     */
    @WrapOperation(method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/DataResult;ifError(Ljava/util/function/Consumer;)Lcom/mojang/serialization/DataResult;", remap = false))
    private static DataResult<?> bookshelf$ignoreSkippedEntries(DataResult<?> result, Consumer<?> handler, Operation<DataResult<?>> original) {
        return result == BOOKSHELF$SKIPPED ? result : original.call(result, handler);
    }
}
