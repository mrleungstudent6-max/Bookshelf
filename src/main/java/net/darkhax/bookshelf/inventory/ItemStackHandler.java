package net.darkhax.bookshelf.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * An inventory with the same methods and saved data as Forge's ItemStackHandler. It is also a
 * vanilla container, which allows it to be used with slots and hoppers.
 */
public class ItemStackHandler implements Container {
    
    protected NonNullList<ItemStack> stacks;
    
    public ItemStackHandler(int size) {
        
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }
    
    /**
     * Changes the size of the inventory. All the items will be removed.
     */
    public void setSize (int size) {
        
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }
    
    public int getSlots () {
        
        return this.stacks.size();
    }
    
    public ItemStack getStackInSlot (int slot) {
        
        this.validateSlotIndex(slot);
        return this.stacks.get(slot);
    }
    
    public void setStackInSlot (int slot, ItemStack stack) {
        
        this.validateSlotIndex(slot);
        this.stacks.set(slot, stack);
        this.onContentsChanged(slot);
    }
    
    /**
     * Inserts an item into a slot.
     *
     * @param slot The slot to insert into.
     * @param stack The item to insert. This will not be modified.
     * @param simulate When true the inventory is not changed.
     * @return The part of the item that could not be inserted.
     */
    public ItemStack insertItem (int slot, ItemStack stack, boolean simulate) {
        
        if (stack.isEmpty()) {
            
            return ItemStack.EMPTY;
        }
        
        if (!this.isItemValid(slot, stack)) {
            
            return stack;
        }
        
        final ItemStack existing = this.getStackInSlot(slot);
        
        if (!existing.isEmpty() && !canStack(existing, stack)) {
            
            return stack;
        }
        
        final int space = this.getStackLimit(slot, stack) - existing.getCount();
        
        if (space <= 0) {
            
            return stack;
        }
        
        final int inserted = Math.min(space, stack.getCount());
        
        if (!simulate) {
            
            if (existing.isEmpty()) {
                
                final ItemStack added = stack.copy();
                added.setCount(inserted);
                this.stacks.set(slot, added);
            }
            
            else {
                
                existing.grow(inserted);
            }
            
            this.onContentsChanged(slot);
        }
        
        if (inserted == stack.getCount()) {
            
            return ItemStack.EMPTY;
        }
        
        final ItemStack remainder = stack.copy();
        remainder.shrink(inserted);
        return remainder;
    }
    
    /**
     * Takes items from a slot.
     *
     * @param slot The slot to take from.
     * @param amount The most items that should be taken.
     * @param simulate When true the inventory is not changed.
     * @return The items that were taken.
     */
    public ItemStack extractItem (int slot, int amount, boolean simulate) {
        
        final ItemStack existing = this.getStackInSlot(slot);
        
        if (amount <= 0 || existing.isEmpty()) {
            
            return ItemStack.EMPTY;
        }
        
        final ItemStack taken = existing.copy();
        taken.setCount(Math.min(Math.min(amount, existing.getCount()), existing.getMaxStackSize()));
        
        if (!simulate) {
            
            final ItemStack remaining = existing.copy();
            remaining.shrink(taken.getCount());
            this.stacks.set(slot, remaining.isEmpty() ? ItemStack.EMPTY : remaining);
            this.onContentsChanged(slot);
        }
        
        return taken;
    }
    
    public int getSlotLimit (int slot) {
        
        return 64;
    }
    
    protected int getStackLimit (int slot, ItemStack stack) {
        
        return Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
    }
    
    public boolean isItemValid (int slot, ItemStack stack) {
        
        return true;
    }
    
    /**
     * Called when the items in a slot have changed.
     */
    protected void onContentsChanged (int slot) {
        
    }
    
    /**
     * Called after the items have been read from NBT.
     */
    protected void onLoad () {
        
    }
    
    protected void validateSlotIndex (int slot) {
        
        if (slot < 0 || slot >= this.stacks.size()) {
            
            throw new IllegalArgumentException("Slot " + slot + " not in valid range - [0," + this.stacks.size() + ")");
        }
    }
    
    public CompoundTag serializeNBT () {
        
        final ListTag items = new ListTag();
        
        for (int slot = 0; slot < this.stacks.size(); slot++) {
            
            if (!this.stacks.get(slot).isEmpty()) {
                
                final CompoundTag item = new CompoundTag();
                item.putInt("Slot", slot);
                this.stacks.get(slot).save(item);
                items.add(item);
            }
        }
        
        final CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("Size", this.stacks.size());
        return tag;
    }
    
    public void deserializeNBT (CompoundTag tag) {
        
        this.setSize(tag.contains("Size", 3) ? tag.getInt("Size") : this.stacks.size());
        final ListTag items = tag.getList("Items", 10);
        
        for (int i = 0; i < items.size(); i++) {
            
            final CompoundTag item = items.getCompound(i);
            final int slot = item.getInt("Slot");
            
            if (slot >= 0 && slot < this.stacks.size()) {
                
                this.stacks.set(slot, ItemStack.of(item));
            }
        }
        
        this.onLoad();
    }
    
    private static boolean canStack (ItemStack first, ItemStack second) {
        
        return first.isStackable() && first.sameItem(second) && ItemStack.tagMatches(first, second);
    }
    
    @Override
    public int getContainerSize () {
        
        return this.getSlots();
    }
    
    @Override
    public boolean isEmpty () {
        
        return this.stacks.stream().allMatch(ItemStack::isEmpty);
    }
    
    @Override
    public ItemStack getItem (int slot) {
        
        return this.getStackInSlot(slot);
    }
    
    @Override
    public ItemStack removeItem (int slot, int amount) {
        
        return this.extractItem(slot, amount, false);
    }
    
    @Override
    public ItemStack removeItemNoUpdate (int slot) {
        
        final ItemStack removed = this.getStackInSlot(slot);
        this.stacks.set(slot, ItemStack.EMPTY);
        return removed;
    }
    
    @Override
    public void setItem (int slot, ItemStack stack) {
        
        this.setStackInSlot(slot, stack);
    }
    
    @Override
    public boolean canPlaceItem (int slot, ItemStack stack) {
        
        return this.isItemValid(slot, stack);
    }
    
    @Override
    public void setChanged () {
        
        // The container does not say which slot was changed.
        for (int slot = 0; slot < this.getSlots(); slot++) {
            
            this.onContentsChanged(slot);
        }
    }
    
    @Override
    public boolean stillValid (Player player) {
        
        return true;
    }
    
    @Override
    public void clearContent () {
        
        for (int slot = 0; slot < this.getSlots(); slot++) {
            
            this.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }
}
