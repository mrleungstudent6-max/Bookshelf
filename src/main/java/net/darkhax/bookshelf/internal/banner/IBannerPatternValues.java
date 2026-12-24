package net.darkhax.bookshelf.internal.banner;

import net.minecraft.world.level.block.entity.BannerPattern;

/**
 * Implemented by {@link BannerPattern} to give access to the array that holds its values.
 */
public interface IBannerPatternValues {
    
    void bookshelf$addValue (BannerPattern pattern);
}
