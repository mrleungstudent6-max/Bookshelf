/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.enchantment;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * An enchantment with hooks for when the user and enchanted items tick.
 */
public class EnchantmentTicking extends Enchantment {
    
    /**
     * Tracks all ticking enchantment types.
     */
    private static final List<EnchantmentTicking> tickingEnchantments = new ArrayList<>();
    
    /**
     * A copy of the slots, vanilla doesn't expose this normally.
     */
    private final EquipmentSlot[] validSlots;
    
    public EnchantmentTicking(Rarity rarity, EnchantmentCategory type, EquipmentSlot... slots) {
        
        super(rarity, type, slots);
        this.validSlots = slots;
        
        // Track the enchantment.
        tickingEnchantments.add(this);
    }
    
    /**
     * Called every tick for living entities. Allows the enchantment to modify them. The level
     * will be 0 if they don't have the enchantment effect, allowing them to clean up any
     * effects left over on the entity.
     *
     * @param user The entity using the enchantment.
     * @param level The combined level of the enchantment from all valid equipment slots.
     */
    public void onUserTick (LivingEntity user, int level) {
        
    }
    
    /**
     * Called for each individual item a user has with the enchantment every time the user is
     * ticked.
     *
     * @param user The entity using the enchantment.
     * @param level The level of the enchantment on the item.
     * @param item The item stack instance.
     * @param slot The slot the item is in.
     */
    public void onItemTick (LivingEntity user, int level, ItemStack item, EquipmentSlot slot) {
        
    }
    
    /**
     * Calculates the total enchantment level and handles ticking the ticking enchantments.
     *
     * @param entity The entity that is being updated.
     */
    public static void tickEnchantments (LivingEntity entity) {
        
        // Iterate all the constructed ticking enchantments
        for (final EnchantmentTicking tickingEnch : tickingEnchantments) {
            
            // Add up the level of all items with this effect.
            int totalLevel = 0;
            
            // Check all equipment to count up their levels.
            for (final EquipmentSlot validSlot : tickingEnch.validSlots) {
                
                // Get the item and add to the total level
                final ItemStack stack = entity.getItemBySlot(validSlot);
                final int level = EnchantmentHelper.getItemEnchantmentLevel(tickingEnch, stack);
                
                if (level > 0) {
                    
                    totalLevel += level;
                    tickingEnch.onItemTick(entity, level, stack, validSlot);
                }
            }
            
            // Tick the enchantment with the user and their total level.
            tickingEnch.onUserTick(entity, totalLevel);
        }
    }
}
