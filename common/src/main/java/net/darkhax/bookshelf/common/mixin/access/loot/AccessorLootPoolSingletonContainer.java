package net.darkhax.bookshelf.common.mixin.access.loot;

import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(LootPoolSingletonContainer.class)
public interface AccessorLootPoolSingletonContainer {

    @Accessor("weight")
    int bookshelf$weight();

    @Accessor("quality")
    int bookshelf$quality();

    @Accessor("functions")
    List<LootItemFunction> bookshelf$functions();
}
