package net.darkhax.bookshelf.internal.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * Allows new banner patterns to be created.
 */
@Mixin(BannerPattern.class)
public interface AccessorBannerPattern {
    
    @Invoker("<init>")
    static BannerPattern bookshelf$create (String enumName, int ordinal, String fileName, String hashName, boolean hasPatternItem) {
        
        throw new AssertionError();
    }
}
