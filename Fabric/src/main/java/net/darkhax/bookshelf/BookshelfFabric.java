package net.darkhax.bookshelf;

import net.darkhax.bookshelf.impl.commands.BookshelfCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;

public class BookshelfFabric implements ModInitializer {

    @Override
    public void onInitialize() {

        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> BookshelfCommands.register(dispatcher));
    }
}
