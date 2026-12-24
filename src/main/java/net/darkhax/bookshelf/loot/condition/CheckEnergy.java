package net.darkhax.bookshelf.loot.condition;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.darkhax.bookshelf.Bookshelf;
import net.minecraft.advancements.critereon.MinMaxBounds.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;

/**
 * This loot condition checks if the block of the loot generation has a certain amount of
 * energy stored within it.
 */
public class CheckEnergy implements LootItemCondition {
    
    /**
     * The serializer for this function.
     */
    public static final Serializer SERIALIZER = new Serializer();
    
    /**
     * Minecraft 1.16.5 has no common energy system for Fabric. Mods can add providers here to
     * make the energy held by their blocks available to the condition.
     */
    private static final List<Function<BlockEntity, Integer>> PROVIDERS = new CopyOnWriteArrayList<>();
    
    private final Ints energy;
    
    /**
     * Adds a way to read the energy that is stored in a block.
     *
     * @param provider A function that gets the stored energy, or null if it does not know how
     *        to handle the block.
     */
    public static void addProvider (Function<BlockEntity, Integer> provider) {
        
        PROVIDERS.add(provider);
    }
    
    public CheckEnergy(Ints energy) {
        
        this.energy = energy;
    }
    
    @Override
    public boolean test (LootContext ctx) {
        
        final Vec3 pos = ctx.getParamOrNull(LootContextParams.ORIGIN);
        
        if (pos != null) {
            
            final BlockEntity tile = ctx.getLevel().getBlockEntity(new BlockPos(pos));
            
            if (tile != null) {
                
                for (final Function<BlockEntity, Integer> provider : PROVIDERS) {
                    
                    final Integer stored = provider.apply(tile);
                    
                    if (stored != null) {
                        
                        return this.energy.matches(stored);
                    }
                }
            }
        }
        
        return false;
    }
    
    @Override
    public LootItemConditionType getType () {
        
        return Bookshelf.instance.conditionCheckEnergy;
    }
    
    static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<CheckEnergy> {
        
        @Override
        public void serialize (JsonObject json, CheckEnergy value, JsonSerializationContext context) {
            
            json.add("value", value.energy.serializeToJson());
        }
        
        @Override
        public CheckEnergy deserialize (JsonObject json, JsonDeserializationContext context) {
            
            return new CheckEnergy(Ints.fromJson(json.has("value") ? json.get("value") : json));
        }
    }
}
