package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.gson.JsonElement;

import net.darkhax.bookshelf.crafting.predicate.ItemPredicates;
import net.minecraft.advancements.critereon.ItemPredicate;

/**
 * Adds support for custom item predicate types.
 */
@Mixin(ItemPredicate.class)
public class MixinItemPredicate {
    
    @Inject(method = "fromJson", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$fromJson (JsonElement json, CallbackInfoReturnable<ItemPredicate> info) {
        
        final ItemPredicate predicate = ItemPredicates.fromJson(json);
        
        if (predicate != null) {
            
            info.setReturnValue(predicate);
        }
    }
}
