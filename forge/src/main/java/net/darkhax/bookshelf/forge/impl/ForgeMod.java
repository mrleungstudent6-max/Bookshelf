package net.darkhax.bookshelf.forge.impl;

import net.darkhax.bookshelf.common.api.registry.ContentProvider;
import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.impl.BookshelfMod;
import net.darkhax.bookshelf.common.impl.Constants;
import net.darkhax.bookshelf.forge.impl.legacy.LegacyContentAdapter;
import net.darkhax.bookshelf.forge.impl.legacy.LegacyContentClient;
import net.darkhax.bookshelf.forge.impl.util.ForgeRegistryHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class ForgeMod {

    public ForgeMod(FMLJavaModLoadingContext loadingContext) {
        BookshelfMod.getInstance().init();
        final IEventBus modBus = loadingContext.getModEventBus();
        for (ContentProvider content : Services.CONTENT.get()) {
            if (content instanceof LegacyContentAdapter) {
                // The namespace of a legacy provider was never required to match the ID of a mod.
                new ForgeRegistryHelper(content, modBus);
            }
            else {
                new ForgeRegistryHelper(content);
            }
        }
        if (Services.PLATFORM.isPhysicalClient()) {
            modBus.addListener(LegacyContentClient::registerParticles);
        }
    }
}
