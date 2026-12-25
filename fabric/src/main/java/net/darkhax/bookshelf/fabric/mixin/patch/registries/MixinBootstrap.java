package net.darkhax.bookshelf.fabric.mixin.patch.registries;

import net.darkhax.bookshelf.common.impl.legacy.LegacyContent;
import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Bootstrap.class)
public class MixinBootstrap {

    // Fabric API starts tracking new content, like the IDs of block states, at the end of wrapStreams. Anything that is
    // registered earlier is treated as vanilla content. The registries are not frozen until mods are initialized.
    @Inject(method = "bootStrap()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/Bootstrap;wrapStreams()V", shift = At.Shift.AFTER))
    private static void registerLegacyContent(CallbackInfo callback) {
        LegacyContent.registerBuiltInContent();
    }
}
