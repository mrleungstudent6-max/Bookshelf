package net.darkhax.bookshelf.forge.impl.util;

import net.darkhax.bookshelf.common.api.util.IGameplayHelper;
import net.darkhax.bookshelf.common.impl.registry.adapter.CreativeModeTabAdapter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.Collection;

public class ForgeGameplayHelper implements IGameplayHelper {

    @Override
    public ItemStack getCraftingRemainder(ItemStack input) {
        final ItemStackTemplate remainder = input.getItem().getCraftingRemainder(input);
        return remainder != null ? remainder.create() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack inventoryInsert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack) {
        final BlockEntity be = level.getBlockEntity(pos);
        if (be != null && !be.isRemoved()) {
            final IItemHandler inventory = be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve().orElse(null);
            if (inventory != null) {
                return ItemHandlerHelper.insertItemStacked(inventory, stack, false);
            }
        }
        return IGameplayHelper.super.inventoryInsert(level, pos, side, stack);
    }

    @Override
    public CreativeModeTab.Builder tabBuilder() {
        return CreativeModeTab.builder();
    }

    /**
     * Attempts to insert an item into an inventory, stacking it with other stackable entries before occupying new
     * slots. This logic is similar to when a player picks up an item from the ground.
     *
     * @param inventory The inventory to insert the item into.
     * @param stack     The item to be inserted.
     * @param simulate  If the transaction is simulated and should not be committed.
     * @return The remaining ItemStack that was not inserted.
     */
    @Override
    public void setTabOutputs(CreativeModeTab.Builder tab, CreativeModeTabAdapter.OutputBuilder output) {
        tab.displayItems((p, o) -> {
            output.build(p, new CreativeModeTabAdapter.OutputWrapper() {
                @Override
                public void accept(ItemStack stack) {
                    o.accept(stack);
                }

                @Override
                public void accept(ItemLike item) {
                    o.accept(item);
                }

                @Override
                public void acceptAll(Collection<ItemStack> stacks) {
                    o.acceptAll(stacks);
                }
            });
        });
    }
}
