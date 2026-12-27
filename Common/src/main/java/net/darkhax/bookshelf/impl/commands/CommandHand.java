package net.darkhax.bookshelf.impl.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

/**
 * Turns the held item into something that can be used in commands and data packs.
 */
public class CommandHand {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("hand");
        root.then(format("give", HandFormats::give));
        root.then(format("recipe", HandFormats::recipe));
        root.then(format("loot_table", HandFormats::lootTable));
        return root;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> format(String name, Function<ItemStack, String> format) {
        return Commands.literal(name).executes(context -> {
            final CommandSourceStack source = context.getSource();
            final ItemStack stack = source.getEntity() instanceof LivingEntity ? ((LivingEntity) source.getEntity()).getMainHandItem() : ItemStack.EMPTY;
            if (stack.isEmpty()) {
                source.sendFailure(CommandText.translate("commands.bookshelf.hand.error.not_air"));
                return 0;
            }
            final String text = format.apply(stack);
            source.sendSuccess(ComponentUtils.wrapInSquareBrackets(CommandText.click(CommandText.hover(CommandText.color(CommandText.literal(text), ChatFormatting.GREEN), CommandText.translate("commands.bookshelf.copy")), ClickEvent.Action.COPY_TO_CLIPBOARD, text)), false);
            if (name.equals("recipe") && stack.hasTag()) {
                source.sendSuccess(CommandText.color(CommandText.translate("commands.bookshelf.hand.recipe.nbt"), ChatFormatting.YELLOW), false);
            }
            return 1;
        });
    }
}
