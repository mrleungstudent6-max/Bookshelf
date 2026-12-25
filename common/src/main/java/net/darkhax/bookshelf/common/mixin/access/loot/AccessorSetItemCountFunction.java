package net.darkhax.bookshelf.common.mixin.access.loot;

import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SetItemCountFunction.class)
public interface AccessorSetItemCountFunction {

    @Accessor("value")
    NumberProvider bookshelf$value();

    @Accessor("add")
    boolean bookshelf$add();
}
