package net.darkhax.bookshelf.internal.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;

import java.util.Comparator;
import java.util.List;

/**
 * Reports which mods use Bookshelf and which versions they accept.
 */
public class CommandDoctor {

    public static LiteralArgumentBuilder<CommandSource> build() {
        return Commands.literal("doctor").executes(CommandDoctor::report);
    }

    private static int report(CommandContext<CommandSource> context) {
        final ITextComponent report = CommandText.color(CommandText.translate("commands.bookshelf.doctor.title", ModDependent.version("bookshelf"), ModDependent.PLATFORM, SharedConstants.getVersion().getName()), TextFormatting.GOLD);
        final List<ModDependent> dependents = ModDependent.of("bookshelf");
        dependents.sort(Comparator.comparing((ModDependent entry) -> entry.name, String.CASE_INSENSITIVE_ORDER));
        int problems = 0;
        CommandText.line(report, CommandText.translate("commands.bookshelf.doctor.dependents", dependents.size()));
        for (ModDependent dependent : dependents) {
            final ITextComponent line = CommandText.color(CommandText.translate("commands.bookshelf.doctor.entry", dependent.name, dependent.version, dependent.versionRange.isEmpty() ? CommandText.translate("commands.bookshelf.doctor.any_version") : dependent.versionRange), dependent.satisfied ? TextFormatting.GREEN : TextFormatting.RED);
            if (!dependent.satisfied) {
                problems++;
                line.appendSibling(CommandText.literal(" ")).appendSibling(CommandText.translate("commands.bookshelf.doctor.incompatible"));
            }
            if (!dependent.required) {
                line.appendSibling(CommandText.literal(" ")).appendSibling(CommandText.color(CommandText.translate("commands.bookshelf.doctor.optional"), TextFormatting.GRAY));
            }
            CommandText.line(report, CommandText.literal("  ").appendSibling(line));
        }
        CommandText.line(report, problems == 0 ? CommandText.color(CommandText.translate("commands.bookshelf.doctor.healthy"), TextFormatting.GREEN) : CommandText.color(CommandText.translate("commands.bookshelf.doctor.problems", problems), TextFormatting.RED));
        CommandText.send(context.getSource(), report);
        return dependents.size();
    }
}
