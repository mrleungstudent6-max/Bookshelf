package net.darkhax.bookshelf.common.mixin.access.loot;

import net.minecraft.world.level.storage.loot.entries.ExpandableContainerBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExpandableContainerBase.class)
public interface AccessorExpandableContainerBase {

    @Accessor("expand")
    boolean bookshelf$expand();
}
