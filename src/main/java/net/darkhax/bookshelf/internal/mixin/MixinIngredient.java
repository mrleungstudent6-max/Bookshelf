package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.gson.JsonElement;

import net.darkhax.bookshelf.crafting.item.IngredientCustom;
import net.darkhax.bookshelf.crafting.item.IngredientSerializers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Adds support for custom ingredient types.
 */
@Mixin(Ingredient.class)
public class MixinIngredient {
    
    @Inject(method = "fromJson", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$fromJson (JsonElement json, CallbackInfoReturnable<Ingredient> info) {
        
        final Ingredient ingredient = IngredientSerializers.fromJson(json);
        
        if (ingredient != null) {
            
            info.setReturnValue(ingredient);
        }
    }
    
    @Inject(method = "fromNetwork", at = @At("HEAD"), cancellable = true)
    private static void bookshelf$fromNetwork (FriendlyByteBuf buffer, CallbackInfoReturnable<Ingredient> info) {
        
        final Ingredient ingredient = IngredientSerializers.fromNetwork(buffer);
        
        if (ingredient != null) {
            
            info.setReturnValue(ingredient);
        }
    }
    
    @Inject(method = "toNetwork", at = @At("HEAD"), cancellable = true)
    private void bookshelf$toNetwork (FriendlyByteBuf buffer, CallbackInfo info) {
        
        if ((Object) this instanceof IngredientCustom) {
            
            IngredientSerializers.toNetwork(buffer, (IngredientCustom) (Object) this);
            info.cancel();
        }
    }
}
