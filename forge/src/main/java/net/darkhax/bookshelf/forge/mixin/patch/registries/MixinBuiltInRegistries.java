package net.darkhax.bookshelf.forge.mixin.patch.registries;

import net.darkhax.bookshelf.forge.impl.legacy.LegacyContent;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInRegistries.class)
public class MixinBuiltInRegistries {

    @Inject(method = "bootStrap()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/registries/BuiltInRegistries;freeze()V"))
    private static void registerLegacyContent(CallbackInfo callback) {
        LegacyContent.registerBuiltInContent();
    }
}
