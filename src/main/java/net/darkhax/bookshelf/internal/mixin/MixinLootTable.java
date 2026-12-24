package net.darkhax.bookshelf.internal.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.darkhax.bookshelf.loot.modifier.LootModifierManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Applies the global loot modifiers.
 */
@Mixin(LootTable.class)
public class MixinLootTable {
    
    @Inject(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Ljava/util/List;", at = @At("RETURN"), cancellable = true)
    private void bookshelf$modifyLoot (LootContext context, CallbackInfoReturnable<List<ItemStack>> info) {
        
        final List<ItemStack> loot = info.getReturnValue();
        final List<ItemStack> modified = LootModifierManager.INSTANCE.modifyLoot(loot, context);
        
        if (loot != modified) {
            
            info.setReturnValue(modified);
        }
    }
}
