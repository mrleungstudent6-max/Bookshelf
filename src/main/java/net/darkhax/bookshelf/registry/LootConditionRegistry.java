package net.darkhax.bookshelf.registry;

import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Map;

import org.apache.logging.log4j.Logger;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class LootConditionRegistry {
    
    private final String ownerId;
    private final Logger logger;
    
    private final Map<ResourceLocation, LootItemConditionType> lootConditions;
    
    public LootConditionRegistry(String ownerId, Logger logger) {
        
        this.ownerId = ownerId;
        this.logger = logger;
        this.lootConditions = new HashMap<>();
    }
    
    public void initialize () {
        
        if (!this.lootConditions.isEmpty()) {
            
            this.registerConditions();
        }
    }
    
    public LootItemConditionType register (Serializer<? extends LootItemCondition> serializer, String id) {
        
        final LootItemConditionType conditionType = new LootItemConditionType(serializer);
        this.lootConditions.put(new ResourceLocation(this.ownerId, id), conditionType);
        return conditionType;
    }
    
    private void registerConditions () {
        
        if (!this.lootConditions.isEmpty()) {
            
            this.logger.info("Registering {} loot conditions.", this.lootConditions.size());
            
            for (final Entry<ResourceLocation, LootItemConditionType> entry : this.lootConditions.entrySet()) {
                
                Registry.register(Registry.LOOT_CONDITION_TYPE, entry.getKey(), entry.getValue());
                this.logger.debug("Registered Loot Condition \"{}\" with type {}.", entry.getKey(), entry.getValue().getClass().getName());
            }
        }
    }
}
