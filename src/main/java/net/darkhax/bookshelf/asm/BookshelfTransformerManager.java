package net.darkhax.bookshelf.asm;

import net.darkhax.bookshelf.asm.transformers.TransformerBootstrap;
import net.darkhax.bookshelf.asm.transformers.TransformerCrashReport;
import net.darkhax.bookshelf.asm.transformers.TransformerEnchantmentHelper;
import net.minecraft.launchwrapper.IClassTransformer;

public class BookshelfTransformerManager implements IClassTransformer {

    @Override
    public byte[] transform (String name, String transformedName, byte[] classBytes) {

        if ("net.minecraft.enchantment.EnchantmentHelper".equals(transformedName))
            return TransformerEnchantmentHelper.transform(name, transformedName, classBytes);

        else if ("net.minecraft.crash.CrashReport".equals(transformedName))
            return TransformerCrashReport.transform(name, transformedName, classBytes);

        else if ("net.minecraft.init.Bootstrap".equals(transformedName))
            return TransformerBootstrap.transform(name, transformedName, classBytes);

        return classBytes;
    }
}