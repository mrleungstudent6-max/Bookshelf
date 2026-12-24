package net.darkhax.bookshelf.internal.mixin;

import java.util.Arrays;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import net.darkhax.bookshelf.internal.banner.IBannerPatternValues;
import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * Allows new banner patterns to be added to the enum.
 */
@Mixin(BannerPattern.class)
public class MixinBannerPattern implements IBannerPatternValues {
    
    /**
     * The array created by the compiler to hold the enum values. Compiler generated fields are
     * not visible when the mod is compiled, so the name used outside of the development
     * environment has to be given here.
     */
    @Shadow(remap = false, aliases = "field_11833")
    @Final
    @Mutable
    private static BannerPattern[] $VALUES;
    
    @Override
    public void bookshelf$addValue (BannerPattern pattern) {
        
        final BannerPattern[] values = Arrays.copyOf($VALUES, $VALUES.length + 1);
        values[$VALUES.length] = pattern;
        $VALUES = values;
    }
}
