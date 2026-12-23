package net.darkhax.bookshelf.neoforge.impl.util;

import net.darkhax.bookshelf.common.api.util.IGameplayHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Set;
import java.util.function.BiFunction;

public class NeoForgeGameplayHelper implements IGameplayHelper {

    @Override
    public ItemStack getCraftingRemainder(ItemStack input) {
        return input.getCraftingRemainder();
    }

    @Override
    public ItemStack inventoryInsert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack) {
        final ResourceHandler<ItemResource> inventory = level.getCapability(Capabilities.Item.BLOCK, pos, side);
        return inventory != null ? insertItemStacked(inventory, stack) : IGameplayHelper.super.inventoryInsert(level, pos, side, stack);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... validBlocks) {
        return new BlockEntityType<>(factory::apply, Set.of(validBlocks));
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
     * @param stack     The item to be inserted. This stack is not modified.
     * @return The remaining ItemStack that was not inserted.
     */
    private static ItemStack insertItemStacked(ResourceHandler<ItemResource> inventory, ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        try (Transaction transaction = Transaction.open(null)) {
            final int inserted = ResourceHandlerUtil.insertStacking(inventory, ItemResource.of(stack), stack.getCount(), transaction);
            transaction.commit();
            return inserted >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - inserted);
        }
    }
}
