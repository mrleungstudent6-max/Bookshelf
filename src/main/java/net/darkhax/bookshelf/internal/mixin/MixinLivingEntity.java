package net.darkhax.bookshelf.internal.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.darkhax.bookshelf.enchantment.EnchantmentTicking;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {
    
    /**
     * Updates the ticking enchantments.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void bookshelf$tick (CallbackInfo info) {
        
        EnchantmentTicking.tickEnchantments((LivingEntity) (Object) this);
    }
    
    /**
     * Uses the method that applies the global loot modifiers for the drops of the entity.
     */
    @Redirect(method = "dropFromLootTable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"))
    private void bookshelf$dropModifiedLoot (LootTable table, LootContext context, Consumer<ItemStack> consumer) {
        
        table.getRandomItems(context).forEach(consumer);
    }
}
