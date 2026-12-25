package net.darkhax.bookshelf.common.impl.legacy;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.MapCodec;
import net.darkhax.bookshelf.common.api.data.conditions.ILoadCondition;
import net.darkhax.bookshelf.common.api.registry.ContentProvider;
import net.darkhax.bookshelf.common.api.registry.IContentProvider;
import net.darkhax.bookshelf.common.api.registry.adapters.GenericRegistryAdapter;
import net.darkhax.bookshelf.common.api.registry.register.Register;
import net.darkhax.bookshelf.common.api.registry.register.RegisterBlockEntityRenderer;
import net.darkhax.bookshelf.common.api.registry.register.RegisterIngredient;
import net.darkhax.bookshelf.common.api.registry.register.RegisterItemTab;
import net.darkhax.bookshelf.common.api.registry.register.RegisterLootDescription;
import net.darkhax.bookshelf.common.api.registry.register.RegisterLootPoolAdditions;
import net.darkhax.bookshelf.common.api.registry.register.RegisterMenuScreen;
import net.darkhax.bookshelf.common.api.registry.register.RegisterPacket;
import net.darkhax.bookshelf.common.api.registry.register.RegisterVillagerTrades;
import net.darkhax.bookshelf.common.impl.registry.adapter.BlockEntityRendererAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.BlockRenderTypeAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.CreativeModeTabAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.IngredientTypeAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.LootDescriptionAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.LootPoolAdditionAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.MenuScreenAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.PacketAdapter;
import net.darkhax.bookshelf.common.impl.registry.adapter.VillagerTradeAdapter;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.item.alchemy.PotionBrewing;

/**
 * Exposes a legacy content provider to the current system. Content that belongs to a built-in registry is not included
 * because it has already been registered by {@link LegacyContent#registerBuiltInContent()}.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public record LegacyContentAdapter(IContentProvider provider) implements ContentProvider {

    @Override
    public String namespace() {
        return this.provider.contentNamespace();
    }

    @Override
    public void defineCreativeTabs(CreativeModeTabAdapter registry) {
        this.provider.registerItemTabs(new RegisterItemTab(this.namespace(), (id, tab) -> registry.add(id.getPath(), tab)));
    }

    @Override
    public void defineCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection) {
        this.provider.registerCommands(dispatcher, context, selection);
    }

    @Override
    public void defineIngredientTypes(IngredientTypeAdapter registry) {
        this.provider.registerIngredientTypes(new RegisterIngredient(this.namespace(), (id, codec, stream) -> registry.add(id, new IngredientTypeAdapter.IngredientType(codec, stream))));
    }

    @Override
    public void defineTrades(VillagerTradeAdapter registry) {
        final RegisterVillagerTrades trades = new RegisterVillagerTrades();
        this.provider.registerTrades(trades);
        trades.getVillagerTrades().forEach((profession, tiers) -> tiers.forEach((tier, trade) -> registry.addTrade(profession, tier.intValue(), trade)));
        trades.getCommonWanderingTrades().forEach(registry::addCommonWanderingTrade);
        trades.getRareWanderingTrades().forEach(registry::addRareWanderingTrade);
    }

    @Override
    public void defineBrews(PotionBrewing.Builder registry) {
        this.provider.registerBrewing(registry);
    }

    @Override
    public void defineLootPoolAdditions(LootPoolAdditionAdapter registry) {
        this.provider.registerLootPoolAdditions(new RegisterLootPoolAdditions(this.namespace(), registry.registerFunc()::register));
    }

    @Override
    public void defineLootDescriptions(LootDescriptionAdapter registry) {
        this.provider.registerLootDescriptions(new RegisterLootDescription(registry.registryFunc()));
    }

    @Override
    public void defineLoadConditions(GenericRegistryAdapter<MapCodec<? extends ILoadCondition>> registry) {
        this.provider.registerLoadConditions(new Register<>(this.namespace(), (id, codec) -> registry.add(id, codec)));
    }

    @Override
    public void definePackets(PacketAdapter registry) {
        this.provider.registerPackets(new RegisterPacket(this.namespace(), registry.registerFunc()));
    }

    @Override
    public void defineMenuScreens(MenuScreenAdapter registry) {
        this.provider.registerMenuScreens(new RegisterMenuScreen((type, factory) -> registry.func().accept(type, (MenuScreenAdapter.ScreenFactory) factory::create)));
    }

    @Override
    public void defineBlockRenderTypes(BlockRenderTypeAdapter registry) {
        this.provider.bindRenderLayers(registry.bindFunc());
    }

    @Override
    public void defineBlockRenderers(BlockEntityRendererAdapter registry) {
        this.provider.bindBlockEntityRenderer(new RegisterBlockEntityRenderer(registry.bindFunc()));
    }
}
