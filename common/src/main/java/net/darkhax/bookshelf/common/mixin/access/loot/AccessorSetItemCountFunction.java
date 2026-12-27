package net.darkhax.bookshelf.common.mixin.access.loot;

import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SetItemCountFunction.class)
public interface AccessorSetItemCountFunction {

    @Accessor("count")
    Holder<ContextIntProvider> bookshelf$count();

    @Accessor("add")
    boolean bookshelf$add();
}
