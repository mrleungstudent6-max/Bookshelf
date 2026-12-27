package net.darkhax.bookshelf.internal.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.world.storage.loot.LootTableManager;
import net.minecraftforge.registries.ForgeRegistries;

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

    public static LiteralArgumentBuilder<CommandSource> build() {
        final LiteralArgumentBuilder<CommandSource> root = Commands.literal("loot").requires(source -> source.hasPermissionLevel(2));
        root.then(Commands.argument("table", ResourceLocationArgument.resourceLocation()).suggests((context, builder) -> ISuggestionProvider.suggestIterable(context.getSource().getServer().getLootTableManager().getLootTableKeys(), builder)).executes(CommandLoot::describe));
        return root;
    }

    private static int describe(CommandContext<CommandSource> context) {
        final CommandSource source = context.getSource();
        final ResourceLocation id = ResourceLocationArgument.getResourceLocation(context, "table");
        final MinecraftServer server = source.getServer();
        if (!server.getLootTableManager().getLootTableKeys().contains(id)) {
            CommandText.fail(source, CommandText.translate("commands.bookshelf.loot.error.unknown", id.toString()));
            return 0;
        }
        final ITextComponent text = CommandText.color(CommandText.translate("commands.bookshelf.loot.title", id.toString()), TextFormatting.GOLD);
        final List<LootOdds.Pool> pools = LootOdds.of(LootTableManager.toJson(server.getLootTableManager().getLootTableFromLocation(id)), CommandLoot::tagSize);
        int count = 0;
        boolean hasConditions = false;
        for (int i = 0; i < pools.size(); i++) {
            final LootOdds.Pool pool = pools.get(i);
            final ITextComponent header = CommandText.translate("commands.bookshelf.loot.pool", i + 1, pool.rolls == null ? CommandText.translate("commands.bookshelf.loot.varies") : pool.rolls.toString());
            CommandText.line(text, CommandText.color(header.appendSibling(conditionMarker(pool.conditions)), TextFormatting.YELLOW));
            hasConditions |= !pool.conditions.isEmpty();
            final Set<String> names = new HashSet<>();
            final Set<String> repeatedNames = new HashSet<>();
            pool.entries.stream().filter(entry -> entry.type.equals("minecraft:item")).map(entry -> entry.name).distinct().forEach(name -> {
                if (!names.add(item(name).getTranslationKey())) {
                    repeatedNames.add(item(name).getTranslationKey());
                }
            });
            for (LootOdds.Entry entry : pool.entries.subList(0, Math.min(MAX_ENTRIES, pool.entries.size()))) {
                CommandText.line(text, describe(entry, repeatedNames));
                hasConditions |= !entry.conditions.isEmpty();
            }
            if (pool.entries.size() > MAX_ENTRIES) {
                CommandText.line(text, CommandText.color(CommandText.translate("commands.bookshelf.loot.more", pool.entries.size() - MAX_ENTRIES), TextFormatting.GRAY));
            }
            count += pool.entries.size();
        }
        if (count == 0) {
            CommandText.line(text, CommandText.translate("commands.bookshelf.loot.empty"));
        }
        if (hasConditions) {
            CommandText.line(text, CommandText.color(CommandText.translate("commands.bookshelf.loot.conditions.note"), TextFormatting.GRAY));
        }
        CommandText.send(source, text);
        return count;
    }

    private static ITextComponent describe(LootOdds.Entry entry, Set<String> repeatedNames) {
        final ITextComponent line = CommandText.color(CommandText.literal("  " + percent(entry.chance) + " "), TextFormatting.GRAY);
        ITextComponent name;
        if (entry.type.equals("minecraft:loot_table")) {
            name = CommandText.click(CommandText.color(CommandText.translate("commands.bookshelf.loot.table", entry.name), TextFormatting.AQUA), ClickEvent.Action.RUN_COMMAND, "/bookshelf loot " + entry.name);
        }
        else if (entry.type.equals("minecraft:item")) {
            final Item item = item(entry.name);
            name = CommandText.translate(item.getTranslationKey());
            if (repeatedNames.contains(item.getTranslationKey())) {
                // Some items, like music discs, all have the same name.
                name.appendSibling(CommandText.literal(" (" + entry.name + ")"));
            }
            name = CommandText.color(CommandText.hover(name, CommandText.literal(entry.name)), TextFormatting.WHITE);
        }
        else if (entry.type.equals("minecraft:tag")) {
            name = CommandText.color(CommandText.literal("#" + entry.name), TextFormatting.WHITE);
        }
        else if (entry.type.equals("minecraft:empty")) {
            name = CommandText.color(CommandText.translate("commands.bookshelf.loot.no_items"), TextFormatting.WHITE);
        }
        else {
            name = CommandText.color(CommandText.literal(entry.name.isEmpty() ? entry.type : entry.type + " " + entry.name), TextFormatting.WHITE);
        }
        line.appendSibling(name);
        if (entry.count == null) {
            line.appendSibling(CommandText.literal(" \u00D7?"));
        }
        else if (!entry.count.isOne()) {
            line.appendSibling(CommandText.literal(" \u00D7" + entry.count));
        }
        return line.appendSibling(conditionMarker(entry.conditions));
    }

    private static ITextComponent conditionMarker(List<String> conditions) {
        if (conditions.isEmpty()) {
            return CommandText.literal("");
        }
        final ITextComponent hover = CommandText.translate("commands.bookshelf.loot.conditions");
        conditions.stream().distinct().forEach(id -> hover.appendSibling(CommandText.literal("\n  " + id)));
        return CommandText.hover(CommandText.literal("*"), hover);
    }

    private static String percent(double chance) {
        final double value = chance * 100;
        return Double.isNaN(value) ? "?%" : value > 0 && value < 0.01 ? "<0.01%" : String.format(Locale.ROOT, value < 1 ? "%.2f%%" : "%.1f%%", value);
    }

    private static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }

    private static int tagSize(String id) {
        final Tag<Item> tag = ItemTags.getCollection().get(new ResourceLocation(id));
        return tag == null ? 0 : tag.getAllElements().size();
    }
}
