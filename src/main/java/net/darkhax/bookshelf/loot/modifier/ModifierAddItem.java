package net.darkhax.bookshelf.loot.modifier;

import java.util.List;

import com.google.gson.JsonObject;

import net.darkhax.bookshelf.serialization.Serializers;
import net.darkhax.bookshelf.util.StackUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ModifierAddItem extends LootModifier {
    
    public static final Serializer SERIALIZER = new Serializer();
    
    private final ItemStack toAdd;
    
    public ModifierAddItem(LootItemCondition[] conditions, ItemStack toAdd) {
        
        super(conditions);
        this.toAdd = toAdd;
    }
    
    @Override
    protected List<ItemStack> doApply (List<ItemStack> loot, LootContext ctx) {
        
        loot.add(this.toAdd.copy());
        return loot;
    }
    
    static class Serializer extends LootModifierSerializer<ModifierAddItem> {
        
        @Override
        public ModifierAddItem read (ResourceLocation location, JsonObject data, LootItemCondition[] conditions) {
            
            final ItemStack item = StackUtils.fromJson(data.getAsJsonObject("item"));
            return new ModifierAddItem(conditions, item);
        }
        
        @Override
        public JsonObject write (ModifierAddItem instance) {
            
            final JsonObject json = new JsonObject();
            json.add("item", Serializers.ITEMSTACK.write(instance.toAdd));
            return json;
        }
    }
}
