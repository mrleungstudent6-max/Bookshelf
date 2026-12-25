package net.darkhax.bookshelf.registry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.apache.logging.log4j.Logger;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;

public class TradeRegistry {
    
    private final Logger logger;
    private final Map<VillagerProfession, Int2ObjectMap<List<ItemListing>>> trades;
    private final List<ItemListing> basicTrades;
    private final List<ItemListing> rareTrades;
    
    public TradeRegistry(Logger logger) {
        
        this.logger = logger;
        this.trades = new HashMap<>();
        this.basicTrades = NonNullList.create();
        this.rareTrades = NonNullList.create();
    }
    
    public void initialize () {
        
        if (!this.trades.isEmpty()) {
            
            this.registerVillagerTrades();
        }
        
        if (!this.basicTrades.isEmpty() || !this.rareTrades.isEmpty()) {
            
            this.registerWanderingTrades();
        }
    }
    
    public ItemListing registerVillagerTrade (VillagerProfession profession, int level, ItemListing trade) {
        
        // Get or create a new int map
        final Int2ObjectMap<List<ItemListing>> tradesByLevel = this.trades.getOrDefault(profession, new Int2ObjectOpenHashMap<>());
        
        // Get or create a new list of trades for the level.
        final List<ItemListing> tradesForLevel = tradesByLevel.getOrDefault(level, new ArrayList<>());
        
        // Add the trades.
        tradesForLevel.add(trade);
        
        // Add the various maps and lists to their parent collection.
        tradesByLevel.put(level, tradesForLevel);
        this.trades.put(profession, tradesByLevel);
        return trade;
    }
    
    private void registerVillagerTrades () {
        
        this.trades.forEach( (profession, tradesByLevel) -> tradesByLevel.forEach( (level, tradesForLevel) -> {
            
            if (level < 1 || level > 5) {
                
                throw new IllegalArgumentException("Tried to register a trade to a profession level that does not exist!");
            }
            
            final Int2ObjectMap<ItemListing[]> vanillaTrades = VillagerTrades.TRADES.computeIfAbsent(profession, key -> new Int2ObjectOpenHashMap<>());
            vanillaTrades.put(level.intValue(), join(vanillaTrades.get(level.intValue()), tradesForLevel));
        }));
    }
    
    public ItemListing addBasicWanderingTrade (ItemListing trade) {
        
        this.basicTrades.add(trade);
        return trade;
    }
    
    public ItemListing addRareWanderingTrade (ItemListing trade) {
        
        this.rareTrades.add(trade);
        return trade;
    }
    
    private void registerWanderingTrades () {
        
        VillagerTrades.WANDERING_TRADER_TRADES.put(1, join(VillagerTrades.WANDERING_TRADER_TRADES.get(1), this.basicTrades));
        VillagerTrades.WANDERING_TRADER_TRADES.put(2, join(VillagerTrades.WANDERING_TRADER_TRADES.get(2), this.rareTrades));
    }
    
    private static ItemListing[] join (@Nullable ItemListing[] existing, List<ItemListing> added) {
        
        final List<ItemListing> joined = new ArrayList<>(existing != null ? Arrays.asList(existing) : Collections.emptyList());
        joined.addAll(added);
        return joined.toArray(new ItemListing[0]);
    }
}
