package net.darkhax.bookshelf.impl.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class BookshelfCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("bookshelf");
        root.then(CommandDoctor.build());
        root.then(CommandHand.build());
        root.then(CommandLoot.build());
        dispatcher.register(root);
    }
}
