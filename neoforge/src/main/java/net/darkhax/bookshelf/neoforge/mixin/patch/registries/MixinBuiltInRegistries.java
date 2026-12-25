package net.darkhax.bookshelf.neoforge.mixin.patch.registries;

import net.darkhax.bookshelf.common.impl.legacy.LegacyContent;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltInRegistries.class)
public class MixinBuiltInRegistries {

    // This is after vanilla has registered its content, and before the registries are frozen.
    @Inject(method = "createContents()V", at = @At("TAIL"))
    private static void registerLegacyContent(CallbackInfo callback) {
        LegacyContent.registerBuiltInContent();
    }
}
