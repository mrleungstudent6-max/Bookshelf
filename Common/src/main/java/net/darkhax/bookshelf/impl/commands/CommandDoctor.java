package net.darkhax.bookshelf.impl.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.darkhax.bookshelf.api.ModDependent;
import net.darkhax.bookshelf.api.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.MutableComponent;

import java.util.Comparator;
import java.util.List;

/**
 * Reports which mods use Bookshelf and which versions they accept.
 */
public class CommandDoctor {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("doctor").executes(CommandDoctor::report);
    }

    private static int report(CommandContext<CommandSourceStack> context) {
        final MutableComponent report = CommandText.color(CommandText.translate("commands.bookshelf.doctor.title", Services.PLATFORM.getModVersion("bookshelf"), Services.PLATFORM.getPlatformName(), SharedConstants.getCurrentVersion().getName()), ChatFormatting.GOLD);
        final List<ModDependent> dependents = Services.PLATFORM.getDependents("bookshelf");
        dependents.sort(Comparator.comparing((ModDependent entry) -> entry.name(), String.CASE_INSENSITIVE_ORDER));
        int problems = 0;
        CommandText.line(report, CommandText.translate("commands.bookshelf.doctor.dependents", dependents.size()));
        for (ModDependent dependent : dependents) {
            final MutableComponent line = CommandText.color(CommandText.translate("commands.bookshelf.doctor.entry", dependent.name(), dependent.version(), dependent.versionRange().isEmpty() ? CommandText.translate("commands.bookshelf.doctor.any_version") : dependent.versionRange()), dependent.satisfied() ? ChatFormatting.GREEN : ChatFormatting.RED);
            if (!dependent.satisfied()) {
                problems++;
                line.append(CommandText.literal(" ")).append(CommandText.translate("commands.bookshelf.doctor.incompatible"));
            }
            if (!dependent.required()) {
                line.append(CommandText.literal(" ")).append(CommandText.color(CommandText.translate("commands.bookshelf.doctor.optional"), ChatFormatting.GRAY));
            }
            CommandText.line(report, CommandText.literal("  ").append(line));
        }
        CommandText.line(report, problems == 0 ? CommandText.color(CommandText.translate("commands.bookshelf.doctor.healthy"), ChatFormatting.GREEN) : CommandText.color(CommandText.translate("commands.bookshelf.doctor.problems", problems), ChatFormatting.RED));
        CommandText.send(context.getSource(), report);
        return dependents.size();
    }
}
