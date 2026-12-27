package net.darkhax.bookshelf.internal.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTables;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Lists the items that a loot table can generate and how likely they are.
 */
public class CommandLoot {

    /**
     * The most entries that will be shown for a single pool. Some mods have pools with hundreds of entries.
     */
    private static final int MAX_ENTRIES = 50;

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("loot").requires(source -> source.hasPermission(2));
        root.then(Commands.argument("table", ResourceLocationArgument.id()).suggests((context, builder) -> SharedSuggestionProvider.suggestResource(context.getSource().getServer().getLootTables().getIds(), builder)).executes(CommandLoot::describe));
        return root;
    }

    private static int describe(CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final ResourceLocation id = ResourceLocationArgument.getId(context, "table");
        final MinecraftServer server = source.getServer();
        if (!server.getLootTables().getIds().contains(id)) {
            CommandText.fail(source, CommandText.translate("commands.bookshelf.loot.error.unknown", id.toString()));
            return 0;
        }
        final MutableComponent text = CommandText.color(CommandText.translate("commands.bookshelf.loot.title", id.toString()), ChatFormatting.GOLD);
        final List<LootOdds.Pool> pools = LootOdds.of(LootTables.serialize(server.getLootTables().get(id)), CommandLoot::tagSize);
        int count = 0;
        boolean hasConditions = false;
        for (int i = 0; i < pools.size(); i++) {
            final LootOdds.Pool pool = pools.get(i);
            final MutableComponent header = CommandText.translate("commands.bookshelf.loot.pool", i + 1, pool.rolls == null ? CommandText.translate("commands.bookshelf.loot.varies") : pool.rolls.toString());
            CommandText.line(text, CommandText.color(header.append(conditionMarker(pool.conditions)), ChatFormatting.YELLOW));
            hasConditions |= !pool.conditions.isEmpty();
            final Set<String> names = new HashSet<>();
            final Set<String> repeatedNames = new HashSet<>();
            pool.entries.stream().filter(entry -> entry.type.equals("minecraft:item")).map(entry -> entry.name).distinct().forEach(name -> {
                if (!names.add(item(name).getDescriptionId())) {
                    repeatedNames.add(item(name).getDescriptionId());
                }
            });
            for (LootOdds.Entry entry : pool.entries.subList(0, Math.min(MAX_ENTRIES, pool.entries.size()))) {
                CommandText.line(text, describe(entry, repeatedNames));
                hasConditions |= !entry.conditions.isEmpty();
            }
            if (pool.entries.size() > MAX_ENTRIES) {
                CommandText.line(text, CommandText.color(CommandText.translate("commands.bookshelf.loot.more", pool.entries.size() - MAX_ENTRIES), ChatFormatting.GRAY));
            }
            count += pool.entries.size();
        }
        if (count == 0) {
            CommandText.line(text, CommandText.translate("commands.bookshelf.loot.empty"));
        }
        if (hasConditions) {
            CommandText.line(text, CommandText.color(CommandText.translate("commands.bookshelf.loot.conditions.note"), ChatFormatting.GRAY));
        }
        CommandText.send(source, text);
        return count;
    }

    private static Component describe(LootOdds.Entry entry, Set<String> repeatedNames) {
        final MutableComponent line = CommandText.color(CommandText.literal("  " + percent(entry.chance) + " "), ChatFormatting.GRAY);
        MutableComponent name;
        if (entry.type.equals("minecraft:loot_table")) {
            name = CommandText.click(CommandText.color(CommandText.translate("commands.bookshelf.loot.table", entry.name), ChatFormatting.AQUA), ClickEvent.Action.RUN_COMMAND, "/bookshelf loot " + entry.name);
        }
        else if (entry.type.equals("minecraft:item")) {
            final Item item = item(entry.name);
            name = CommandText.translate(item.getDescriptionId());
            if (repeatedNames.contains(item.getDescriptionId())) {
                // Some items, like music discs, all have the same name.
                name.append(CommandText.literal(" (" + entry.name + ")"));
            }
            name = CommandText.color(CommandText.hover(name, CommandText.literal(entry.name)), ChatFormatting.WHITE);
        }
        else if (entry.type.equals("minecraft:tag")) {
            name = CommandText.color(CommandText.literal("#" + entry.name), ChatFormatting.WHITE);
        }
        else if (entry.type.equals("minecraft:empty")) {
            name = CommandText.color(CommandText.translate("commands.bookshelf.loot.no_items"), ChatFormatting.WHITE);
        }
        else {
            name = CommandText.color(CommandText.literal(entry.name.isEmpty() ? entry.type : entry.type + " " + entry.name), ChatFormatting.WHITE);
        }
        line.append(name);
        if (entry.count == null) {
            line.append(CommandText.literal(" \u00D7?"));
        }
        else if (!entry.count.isOne()) {
            line.append(CommandText.literal(" \u00D7" + entry.count));
        }
        return line.append(conditionMarker(entry.conditions));
    }

    private static Component conditionMarker(List<String> conditions) {
        if (conditions.isEmpty()) {
            return CommandText.literal("");
        }
        final MutableComponent hover = CommandText.translate("commands.bookshelf.loot.conditions");
        conditions.stream().distinct().forEach(id -> hover.append(CommandText.literal("\n  " + id)));
        return CommandText.hover(CommandText.literal("*"), hover);
    }

    private static String percent(double chance) {
        final double value = chance * 100;
        return Double.isNaN(value) ? "?%" : value > 0 && value < 0.01 ? "<0.01%" : String.format(Locale.ROOT, value < 1 ? "%.2f%%" : "%.1f%%", value);
    }

    private static Item item(String id) {
        return Registry.ITEM.get(new ResourceLocation(id));
    }

    private static int tagSize(String id) {
        final Tag<Item> tag = ItemTags.getAllTags().getTag(new ResourceLocation(id));
        return tag == null ? 0 : tag.getValues().size();
    }
}
