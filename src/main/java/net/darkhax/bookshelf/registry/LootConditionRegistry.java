package net.darkhax.bookshelf.registry;

import java.util.List;

import org.apache.logging.log4j.Logger;

import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public class LootConditionRegistry {
    
    private final Logger logger;
    private final List<LootItemCondition.Serializer<?>> lootConditions = NonNullList.create();
    
    public LootConditionRegistry(Logger logger) {
        
        this.logger = logger;
    }
    
    public void initialize () {
        
        if (!this.lootConditions.isEmpty()) {
            
            this.logger.info("Registering {} loot conditions.", this.lootConditions.size());
            
            for (final LootItemCondition.Serializer<?> serializer : this.lootConditions) {
                
                LootItemConditions.register(serializer);
                this.logger.debug("Registered Loot Condition \"{}\" with type {}.", serializer.getName(), serializer.getPredicateClass().getName());
            }
        }
    }
    
    public <T extends LootItemCondition.Serializer<?>> T register (T serializer) {
        
        this.lootConditions.add(serializer);
        return serializer;
    }
}
