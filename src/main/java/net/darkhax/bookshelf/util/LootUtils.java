/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.util;

import java.util.List;

import javax.annotation.Nullable;

import com.google.common.collect.ImmutableList;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public final class LootUtils {
    
    /**
     * Gets all loot pools within a table.
     *
     * @param table The table to pull from.
     * @return The list of pools within a table.
     */
    public static List<LootPool> getPools (LootTable table) {
        
        return ImmutableList.copyOf(table.pools);
    }
    
    /**
     * Gets all loot entries from a loot pool.
     *
     * @param pool The loot pool to pull from.
     * @return The list of entries within the pool.
     */
    public static List<LootPoolEntryContainer> getEntries (LootPool pool) {
        
        return ImmutableList.copyOf(pool.entries);
    }
    
    /**
     * Gets all loot conditions from a loot pool.
     *
     * @param pool The loot pool to pull from.
     * @return The list of loot conditions.
     */
    public static List<LootItemCondition> getConditions (LootPool pool) {
        
        return ImmutableList.copyOf(pool.conditions);
    }
    
    /**
     * Gets an ItemStack used with a given loot context. It first checks for the tool context.
     * If no tool is found it will check for the killer's held item. If there is no killer it
     * will check the direct killer.
     *
     * @param ctx The loot context to read from.
     * @return The stack that was found for the given context. This may be null.
     */
    @Nullable
    public static ItemStack getItemContext (LootContext ctx) {
        
        ItemStack stack = ctx.getParamOrNull(LootContextParams.TOOL);
        
        // In some cases like killing an entity the tool is null rather than ItemStack.EMPTY.
        if (stack == null) {
            
            Entity killer = ctx.getParamOrNull(LootContextParams.KILLER_ENTITY);
            
            if (killer == null) {
                
                killer = ctx.getParamOrNull(LootContextParams.DIRECT_KILLER_ENTITY);
            }
            
            if (killer instanceof LivingEntity) {
                
                stack = ((LivingEntity) killer).getMainHandItem();
            }
        }
        
        return stack;
    }
    
    /**
     * Creates a builder that starts with everything from an existing context.
     *
     * @param context The context to copy.
     * @return A builder containing the same values as the context.
     */
    public static LootContext.Builder copyContext (LootContext context) {
        
        final LootContext.Builder builder = new LootContext.Builder(context.getLevel()).withRandom(context.getRandom()).withLuck(context.getLuck());
        builder.params.putAll(context.params);
        builder.dynamicDrops.putAll(context.dynamicDrops);
        return builder;
    }
}
