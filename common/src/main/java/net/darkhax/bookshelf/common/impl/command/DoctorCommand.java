package net.darkhax.bookshelf.common.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.darkhax.bookshelf.common.api.ModDependent;
import net.darkhax.bookshelf.common.api.registry.IContentProvider;
import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.api.util.TextHelper;
import net.darkhax.bookshelf.common.impl.Constants;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reports which mods use Bookshelf, which versions they accept, and which of them still use the old content system.
 */
public class DoctorCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("doctor").executes(DoctorCommand::report);
    }

    private static int report(CommandContext<CommandSourceStack> context) {
        final String version = Services.PLATFORM.getLoadedMods().stream().filter(mod -> mod.modId().equals(Constants.MOD_ID)).map(mod -> mod.version()).findFirst().orElse("?");
        final MutableComponent report = CommandText.translate("commands.bookshelf.doctor.title", version, Services.PLATFORM.getName(), SharedConstants.getCurrentVersion().getName()).withStyle(ChatFormatting.GOLD);
        final List<ModDependent> dependents = Services.PLATFORM.getDependents(Constants.MOD_ID).stream().sorted(Comparator.comparing(entry -> entry.mod().name(), String.CASE_INSENSITIVE_ORDER)).toList();
        final Map<String, String> legacyProviders = new TreeMap<>();
        for (IContentProvider provider : Services.CONTENT_PROVIDERS.get()) {
            legacyProviders.put(provider.contentNamespace(), provider.getClass().getName());
        }
        int problems = 0;
        append(report, CommandText.translate("commands.bookshelf.doctor.dependents", dependents.size()));
        for (ModDependent dependent : dependents) {
            final boolean isLegacy = legacyProviders.remove(dependent.mod().modId()) != null;
            final Component range = dependent.versionRange().isEmpty() ? CommandText.translate("commands.bookshelf.doctor.any_version") : Component.literal(dependent.versionRange());
            final MutableComponent line = CommandText.translate("commands.bookshelf.doctor.entry", dependent.mod().name(), dependent.mod().version(), range);
            line.withStyle(dependent.satisfied() ? ChatFormatting.GREEN : ChatFormatting.RED);
            if (!dependent.satisfied()) {
                problems++;
                line.append(" ").append(CommandText.translate("commands.bookshelf.doctor.incompatible"));
            }
            if (!dependent.required()) {
                line.append(" ").append(CommandText.translate("commands.bookshelf.doctor.optional").withStyle(ChatFormatting.GRAY));
            }
            if (isLegacy) {
                line.append(" ").append(legacyTag());
            }
            append(report, Component.literal("  ").append(line));
        }
        // Anything that is left did not declare that it needs Bookshelf.
        for (Map.Entry<String, String> provider : legacyProviders.entrySet()) {
            problems++;
            append(report, Component.literal("  ").append(CommandText.translate("commands.bookshelf.doctor.undeclared", provider.getKey(), provider.getValue()).withStyle(ChatFormatting.YELLOW)).append(" ").append(legacyTag()));
        }
        append(report, problems == 0 ? CommandText.translate("commands.bookshelf.doctor.healthy").withStyle(ChatFormatting.GREEN) : CommandText.translate("commands.bookshelf.doctor.problems", problems).withStyle(ChatFormatting.RED));
        // The text of the report itself has no hover text, so the legacy tags can use their own.
        final MutableComponent copy = TextHelper.setCopyText(CommandText.translate("commands.bookshelf.copy").withStyle(ChatFormatting.AQUA), report.getString());
        context.getSource().sendSuccess(() -> append(report, copy), false);
        return dependents.size();
    }

    private static MutableComponent legacyTag() {
        return TextHelper.withHover(CommandText.translate("commands.bookshelf.doctor.legacy").withStyle(ChatFormatting.YELLOW), CommandText.translate("commands.bookshelf.doctor.legacy.desc"));
    }

    private static MutableComponent append(MutableComponent text, Component line) {
        // The first line has a color, which must not be inherited by the others.
        return text.append(Component.literal("\n").withStyle(ChatFormatting.WHITE).append(line));
    }
}
