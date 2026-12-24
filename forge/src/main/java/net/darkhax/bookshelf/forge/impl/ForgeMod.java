package net.darkhax.bookshelf.forge.impl;

import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.impl.BookshelfMod;
import net.darkhax.bookshelf.common.impl.Constants;
import net.darkhax.bookshelf.forge.impl.util.ForgeRegistryHelper;
import net.minecraftforge.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class ForgeMod {

    public ForgeMod() {
        BookshelfMod.getInstance().init();
        Services.CONTENT.get().forEach(ForgeRegistryHelper::new);
    }
}
