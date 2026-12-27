package net.darkhax.bookshelf.common.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.darkhax.bookshelf.common.api.util.TextHelper;
import net.darkhax.bookshelf.common.impl.BookshelfMod;
import net.darkhax.bookshelf.common.impl.data.loot.LootOdds;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorLootTable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lists the items that a loot table can generate and how likely they are.
 */
public class LootCommand {

    /**
     * The most entries that will be shown for a single pool. Some mods have pools with hundreds of entries.
     */
    private static final int MAX_ENTRIES = 50;

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("loot").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        root.then(Commands.argument("table", IdentifierArgument.id()).suggests(SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggestResource(lootTables(server).listElementIds().map(ResourceKey::identifier), builder))).executes(LootCommand::describe));
        return root;
    }

    private static int describe(CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final Identifier id = IdentifierArgument.getId(context, "table");
        final Optional<Holder.Reference<LootTable>> table = lootTables(source.getServer()).get(ResourceKey.create(Registries.LOOT_TABLE, id));
        if (table.isEmpty()) {
            source.sendFailure(CommandText.translate("commands.bookshelf.loot.error.unknown", id.toString()));
            return 0;
        }
        final MutableComponent text = CommandText.translate("commands.bookshelf.loot.title", id.toString()).withStyle(ChatFormatting.GOLD);
        final List<LootPool> pools = ((AccessorLootTable) table.get().value()).bookshelf$pools();
        int count = 0;
        boolean hasConditions = false;
        for (int i = 0; i < pools.size(); i++) {
            final LootOdds.Pool pool = LootOdds.of(source.getServer(), pools.get(i));
            final MutableComponent header = CommandText.translate("commands.bookshelf.loot.pool", i + 1, pool.rolls() == null ? CommandText.translate("commands.bookshelf.loot.varies") : Component.literal(pool.rolls().toString()));
            append(text, header.append(conditionMarker(pool.conditions())).withStyle(ChatFormatting.YELLOW));
            hasConditions |= !pool.conditions().isEmpty();
            final Set<String> names = new HashSet<>();
            final Set<String> repeatedNames = pool.entries().stream().flatMap(entry -> entry.items().stream()).map(ItemStack::getItem).distinct().map(LootCommand::defaultName).filter(name -> !names.add(name)).collect(Collectors.toSet());
            for (LootOdds.Entry entry : pool.entries().subList(0, Math.min(MAX_ENTRIES, pool.entries().size()))) {
                append(text, describe(entry, repeatedNames));
                hasConditions |= !entry.conditions().isEmpty();
            }
            if (pool.entries().size() > MAX_ENTRIES) {
                append(text, CommandText.translate("commands.bookshelf.loot.more", pool.entries().size() - MAX_ENTRIES).withStyle(ChatFormatting.GRAY));
            }
            count += pool.entries().size();
        }
        if (count == 0) {
            append(text, CommandText.translate("commands.bookshelf.loot.empty"));
        }
        if (hasConditions) {
            append(text, CommandText.translate("commands.bookshelf.loot.conditions.note").withStyle(ChatFormatting.GRAY));
        }
        final MutableComponent copy = TextHelper.setCopyText(CommandText.translate("commands.bookshelf.copy").withStyle(ChatFormatting.AQUA), text.getString());
        source.sendSuccess(() -> append(text, copy), false);
        return count;
    }

    private static HolderLookup.RegistryLookup<LootTable> lootTables(MinecraftServer server) {
        return server.reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE);
    }

    private static Component describe(LootOdds.Entry entry, Set<String> repeatedNames) {
        final MutableComponent line = Component.literal("  " + percent(entry.chance()) + " ").withStyle(ChatFormatting.GRAY);
        final MutableComponent name;
        if (entry.table() != null) {
            name = CommandText.translate("commands.bookshelf.loot.table", entry.table().toString()).withStyle(style -> style.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent.RunCommand("/" + BookshelfMod.MOD_ID + " loot " + entry.table())));
        }
        else if (entry.items().isEmpty()) {
            name = CommandText.translate("commands.bookshelf.loot.no_items").withStyle(ChatFormatting.WHITE);
        }
        else {
            name = TextHelper.join(Component.literal(", "), entry.items().stream().<Component>map(stack -> describe(stack, repeatedNames)).toList()).withStyle(ChatFormatting.WHITE);
        }
        line.append(name);
        if (entry.count() == null) {
            line.append(" ×?");
        }
        else if (!entry.count().isOne()) {
            line.append(" ×" + entry.count());
        }
        return line.append(conditionMarker(entry.conditions()));
    }

    private static Component describe(ItemStack stack, Set<String> repeatedNames) {
        final MutableComponent name = stack.getHoverName().copy();
        if (repeatedNames.contains(defaultName(stack.getItem()))) {
            // Some items, like music discs, all have the same name.
            name.append(" (" + BuiltInRegistries.ITEM.getKey(stack.getItem()) + ")");
        }
        return TextHelper.withHover(name, ItemStackTemplate.fromNonEmptyStack(stack));
    }

    private static String defaultName(Item item) {
        return item.getDefaultInstance().getItemName().getString();
    }

    private static Component conditionMarker(List<LootItemCondition> conditions) {
        if (conditions.isEmpty()) {
            return Component.empty();
        }
        final MutableComponent hover = CommandText.translate("commands.bookshelf.loot.conditions");
        conditions.stream().map(condition -> String.valueOf(BuiltInRegistries.LOOT_CONDITION_TYPE.getKey(condition.codec()))).distinct().forEach(id -> hover.append("\n  " + id));
        return TextHelper.withHover(Component.literal("*"), hover);
    }

    private static String percent(double chance) {
        final double value = chance * 100;
        return Double.isNaN(value) ? "?%" : value > 0 && value < 0.01 ? "<0.01%" : String.format(Locale.ROOT, value < 1 ? "%.2f%%" : "%.1f%%", value);
    }

    private static MutableComponent append(MutableComponent text, Component line) {
        // The first line has a color, which must not be inherited by the others.
        return text.append(Component.literal("\n").withStyle(ChatFormatting.WHITE).append(line));
    }
}
