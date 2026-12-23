package net.darkhax.bookshelf.common.api.menu.slot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A basic input slot implementation.
 */
public class InputSlot extends Slot {

    private final ResourceLocation emptyTexture;
    private final Predicate<ItemStack> canPlace;

    /**
     * @param emptyTexture The icon to display while the slot is empty. This is the ID of a GUI sprite, for example
     *                     "minecraft:container/slot/ingot" and not a texture on the block atlas.
     */
    public InputSlot(Container container, int slot, int x, int y, ResourceLocation emptyTexture) {
        this(container, slot, x, y, emptyTexture, stack -> true);
    }

    public InputSlot(Container container, int slot, int x, int y, ResourceLocation emptyTexture, Predicate<ItemStack> canPlace) {
        super(container, slot, x, y);
        this.emptyTexture = emptyTexture;
        this.canPlace = canPlace;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Nullable
    @Override
    public ResourceLocation getNoItemIcon() {
        return this.emptyTexture;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return this.canPlace.test(stack);
    }
}