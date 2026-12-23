package net.darkhax.bookshelf.common.mixin.patch.loot;

import net.darkhax.bookshelf.common.impl.data.loot.modifiers.LootModificationHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ReloadableServerRegistries.class)
public class MixinReloadableServerRegistries {

    /**
     * Applies loot pool additions once all the loot tables have been loaded, but before they have been validated.
     */
    @Inject(method = "createAndValidateFullContext", at = @At("HEAD"))
    private static void bookshelf$modifyLootTables(LayeredRegistryAccess<RegistryLayer> registryAccess, HolderLookup.Provider provider, List<WritableRegistry<?>> registries, CallbackInfoReturnable<ReloadableServerRegistries.LoadResult> cir) {
        for (WritableRegistry<?> registry : registries) {
            if (registry.key().equals(Registries.LOOT_TABLE)) {
                registry.entrySet().forEach(entry -> {
                    if (entry.getValue() instanceof LootTable table) {
                        LootModificationHandler.HANDLER.get().processLootTable(entry.getKey().identifier(), table);
                    }
                });
            }
        }
    }
}
