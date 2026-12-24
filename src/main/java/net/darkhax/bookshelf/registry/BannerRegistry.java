package net.darkhax.bookshelf.registry;

import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.annotation.Nullable;

import org.apache.logging.log4j.Logger;

import net.darkhax.bookshelf.internal.banner.IBannerPatternValues;
import net.darkhax.bookshelf.internal.mixin.AccessorBannerPattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.entity.BannerPattern;

public class BannerRegistry {
    
    private final String ownerId;
    private final Logger logger;
    private final GameRegistryHelper<Item> itemRegistry;
    
    private final Map<ResourceLocation, BannerPattern> patterns;
    private final Map<ResourceLocation, Item> patternItems;
    private final Map<BannerPattern, Item> itemsByPattern;
    
    public BannerRegistry(String ownerId, Logger logger, GameRegistryHelper<Item> itemRegistry) {
        
        this.ownerId = ownerId;
        this.logger = logger;
        this.itemRegistry = itemRegistry;
        this.patterns = new HashMap<>();
        this.patternItems = new HashMap<>();
        this.itemsByPattern = new HashMap<>();
    }
    
    @Nullable
    public Item getStencilItem (BannerPattern pattern) {
        
        return this.itemsByPattern.get(pattern);
    }
    
    public void initialize () {
        
        if (!this.patterns.isEmpty()) {
            
            this.logger.info("Registered {} banner patterns.", this.patterns.size());
        }
    }
    
    public BannerPattern registerGenericPattern (String id) {
        
        return this.registerPattern(id, false);
    }
    
    public BannerPattern registerItemPattern (String id) {
        
        return this.registerItemPattern(id, Rarity.UNCOMMON);
    }
    
    public BannerPattern registerItemPattern (String id, Rarity rarity) {
        
        final BannerPattern pattern = this.registerPattern(id, true);
        final Item item = this.itemRegistry.register(new BannerPatternItem(pattern, new Item.Properties().stacksTo(1).rarity(rarity)), id);
        this.patternItems.put(new ResourceLocation(this.ownerId, id), item);
        this.itemsByPattern.put(pattern, item);
        return pattern;
    }
    
    public BannerPattern registerPattern (String id, boolean hasItem) {
        
        final ResourceLocation regId = new ResourceLocation(this.ownerId, id);
        final String snakeName = regId.toString().replace(':', '_');
        final BannerPattern pattern = createPattern(snakeName.toUpperCase(Locale.ROOT), snakeName, hasItem);
        this.patterns.put(regId, pattern);
        return pattern;
    }
    
    public Collection<Item> getStencilItems () {
        
        return this.patternItems.values();
    }
    
    public Collection<BannerPattern> getPatterns () {
        
        return this.patterns.values();
    }
    
    /**
     * Adds a new value to the banner pattern enum. The hash and file name are the same.
     */
    private static synchronized BannerPattern createPattern (String enumName, String name, boolean hasItem) {
        
        final BannerPattern pattern = AccessorBannerPattern.bookshelf$create(enumName, BannerPattern.values().length, name, name, hasItem);
        ((IBannerPatternValues) (Object) BannerPattern.BASE).bookshelf$addValue(pattern);
        return pattern;
    }
}
