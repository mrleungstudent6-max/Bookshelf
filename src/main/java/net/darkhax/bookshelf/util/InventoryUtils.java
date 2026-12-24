/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.util;

import java.util.Random;

import javax.annotation.Nullable;

import net.darkhax.bookshelf.Bookshelf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class InventoryUtils {
    
    /**
     * Returned when a position does not have an inventory.
     */
    public static final Container EMPTY = new SimpleContainer(0);
    
    /**
     * Gets an inventory from a position within the world. If no inventory exists the empty
     * inventory will be returned. Both halves of a double chest are included.
     *
     * @param world The world instance.
     * @param pos The position of the expected inventory.
     * @param side The side to access the inventory from. An inventory that has no slots for the
     *        side is treated as if it does not exist.
     * @return The inventory. Will be empty if none was found.
     */
    public static Container getInventory (Level world, BlockPos pos, @Nullable Direction side) {
        
        final BlockState state = world.getBlockState(pos);
        final Block block = state.getBlock();
        final BlockEntity tileEntity = world.getBlockEntity(pos);
        Container inventory = null;
        
        // Some blocks like composters are not tile entities.
        if (block instanceof WorldlyContainerHolder) {
            
            inventory = ((WorldlyContainerHolder) block).getContainer(state, world, pos);
        }
        
        else if (block instanceof ChestBlock && tileEntity instanceof ChestBlockEntity) {
            
            inventory = ChestBlock.getContainer((ChestBlock) block, state, world, pos, true);
        }
        
        else if (tileEntity instanceof Container) {
            
            inventory = (Container) tileEntity;
        }
        
        if (inventory instanceof WorldlyContainer && side != null && ((WorldlyContainer) inventory).getSlotsForFace(side).length == 0) {
            
            return EMPTY;
        }
        
        return inventory != null ? inventory : EMPTY;
    }
    
    /**
     * Checks if a position has an inventory. The empty inventory will be considered invalid.
     *
     * @param world The world instance.
     * @param pos The position of the expected inventory.
     * @param side The side to access the inventory from.
     * @return Whether or not the inventory exists.
     */
    public static boolean hasInventory (Level world, BlockPos pos, @Nullable Direction side) {
        
        return getInventory(world, pos, side) != EMPTY;
    }
    
    /**
     * Gives an item to a player. The parts that don't fit in the inventory are dropped.
     *
     * @param player The player to give the item to.
     * @param stack The item to give.
     */
    public static void giveItem (Player player, ItemStack stack) {
        
        if (!player.inventory.add(stack) || !stack.isEmpty()) {
            
            player.drop(stack, false);
        }
        
        player.inventoryMenu.broadcastChanges();
    }
    
    /**
     * Gets the container backing a CraftingContainer. This is normally private however it has
     * been made accessible through an access transformer.
     *
     * @param craftingInv The crafting inventory.
     * @return The container backing the crafting inventory.
     */
    @Nullable
    public static AbstractContainerMenu getCraftingContainer (CraftingContainer craftingInv) {
        
        return craftingInv.menu;
    }
    
    @Nullable
    public static Player getCraftingPlayer (Container inventory) {
        
        return getCraftingPlayer(inventory, null);
    }
    
    /**
     * Attempts to locate a player from an inventory. This method is specifically intended for
     * crafting related inventories and is not guaranteed to work with every or even most
     * inventories or containers.
     *
     * @param inventory The inventory to search.
     * @param world The world instance.
     * @return The player that was found. This may be null if no player could be found.
     */
    @Nullable
    public static Player getCraftingPlayer (Container inventory, Level world) {
        
        if (inventory instanceof Inventory) {
            
            return ((Inventory) inventory).player;
        }
        
        else if (inventory instanceof CraftingContainer) {
            
            final AbstractContainerMenu container = getCraftingContainer((CraftingContainer) inventory);
            
            if (container instanceof CraftingMenu) {
                
                return ((CraftingMenu) container).player;
            }
            
            else if (container instanceof InventoryMenu) {
                
                return ((InventoryMenu) container).owner;
            }
        }
        
        // TODO add a way for other mods to add special handling for their inventories and
        // containers if they want to.
        return null;
    }
    
    /**
     * An extension of the IRecipe getRemainingItems method which attempts to keep items that
     * have durability. Instead of being consumed these items will attempt to have their
     * durability decreased. Things like unbreaking and unbreakable nbt settings are considered
     * depending on the input arguments.
     *
     * @param inv The inventory doing the crafting.
     * @param keptItems The list of items being kept.
     * @param ignoreUnbreaking Whether or not unbreaking enchantments should be ignored.
     * @param damageAmount The amount of damage to set on the item.
     * @return The list of items being kept.
     */
    public static NonNullList<ItemStack> keepDamageableItems (CraftingContainer inv, NonNullList<ItemStack> keptItems, boolean ignoreUnbreaking, int damageAmount) {
        
        for (int i = 0; i < keptItems.size(); i++) {
            
            final ItemStack stack = inv.getItem(i);
            
            // Checks if the item has durability or has the unbreaking tag.
            if (stack.getItem().canBeDepleted() || stack.hasTag() && stack.getTag().getBoolean("Unbreakable")) {
                
                @Nullable
                final Player player = InventoryUtils.getCraftingPlayer(inv);
                final Random random = player != null ? player.getRandom() : Bookshelf.RANDOM;
                final ItemStack retainedStack = stack.copy();
                
                // Sometimes you may want to ignore/bypass the unbreaking enchantment.
                if (ignoreUnbreaking) {
                    
                    // Checks if the stack can be damaged. If so continue and bypass all the
                    // other item damaging mechanics.
                    if (retainedStack.isDamageableItem()) {
                        
                        retainedStack.setDamageValue(retainedStack.getDamageValue() + damageAmount);
                    }
                }
                
                else {
                    
                    // Attempts to damage the item, taking things like the unbreaking
                    // enchantment into consideration.
                    retainedStack.hurt(damageAmount, random, player instanceof ServerPlayer ? (ServerPlayer) player : null);
                }
                
                // Items that have used up all of their durability are broken.
                final boolean isBroken = retainedStack.isDamageableItem() && retainedStack.getDamageValue() >= retainedStack.getMaxDamage();
                keptItems.set(i, isBroken ? ItemStack.EMPTY : retainedStack);
            }
        }
        
        return keptItems;
    }
}
