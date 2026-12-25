package net.darkhax.bookshelf.neoforge.impl;

import net.darkhax.bookshelf.common.api.registry.ContentProvider;
import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.impl.BookshelfMod;
import net.darkhax.bookshelf.common.impl.Constants;
import net.darkhax.bookshelf.common.impl.legacy.LegacyContentAdapter;
import net.darkhax.bookshelf.neoforge.impl.network.NeoForgeNetworkHandler;
import net.darkhax.bookshelf.neoforge.impl.util.NeoForgeRegistryHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class NeoForgeMod {

    public NeoForgeMod(IEventBus eventBus) {
        BookshelfMod.getInstance().init();
        for (ContentProvider content : Services.CONTENT.get()) {
            if (content instanceof LegacyContentAdapter) {
                // The namespace of a legacy provider was never required to match the ID of a mod.
                new NeoForgeRegistryHelper(content, eventBus);
            }
            else {
                new NeoForgeRegistryHelper(content);
            }
        }
        if (Services.PLATFORM.isPhysicalClient()) {
            eventBus.addListener(NeoForgeModClient::registerParticles);
        }
        if (Services.NETWORK instanceof NeoForgeNetworkHandler handler) {
            eventBus.addListener(handler::registerPayloadHandlers);
        }
    }
}