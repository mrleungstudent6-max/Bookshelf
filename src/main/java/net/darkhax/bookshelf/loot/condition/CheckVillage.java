package net.darkhax.bookshelf.loot.condition;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.darkhax.bookshelf.Bookshelf;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * A loot condition that checks for a village.
 */
public class CheckVillage extends LootConditionPositional {
    
    public static final Serializer SERIALIZER = new Serializer();
    
    private CheckVillage() {
        
        super(CheckVillage::test);
    }
    
    private static boolean test (LootContext ctx, BlockPos pos) {
        
        return ctx.getLevel().isVillage(pos);
    }
    
    static class Serializer extends LootItemCondition.Serializer<CheckVillage> {
        
        private Serializer() {
            
            super(new ResourceLocation(Bookshelf.MOD_ID, "check_village"), CheckVillage.class);
        }
        
        private final CheckVillage instance = new CheckVillage();
        
        @Override
        public void serialize (JsonObject json, CheckVillage value, JsonSerializationContext context) {
            
        }
        
        @Override
        public CheckVillage deserialize (JsonObject json, JsonDeserializationContext context) {
            
            return this.instance;
        }
    }
}
