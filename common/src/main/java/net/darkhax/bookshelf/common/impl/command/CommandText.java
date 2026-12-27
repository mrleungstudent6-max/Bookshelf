package net.darkhax.bookshelf.common.impl.command;

import com.google.gson.JsonObject;
import net.darkhax.bookshelf.common.api.function.CachedSupplier;
import net.darkhax.bookshelf.common.impl.BookshelfMod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.GsonHelper;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates translated text that falls back to English. Dedicated servers do not load the translations of mods on every
 * platform, which would only leave the translation key in the console and in text that is prepared for copying.
 */
final class CommandText {

    private static final CachedSupplier<Map<String, String>> ENGLISH = CachedSupplier.cache(CommandText::loadEnglish);

    static MutableComponent translate(String key, Object... args) {
        return Component.translatableWithFallback(key, ENGLISH.get().get(key), args);
    }

    private static Map<String, String> loadEnglish() {
        final Map<String, String> entries = new HashMap<>();
        try (InputStream stream = CommandText.class.getResourceAsStream("/assets/bookshelf/lang/en_us.json")) {
            if (stream != null) {
                final JsonObject json = GsonHelper.parse(new InputStreamReader(stream, StandardCharsets.UTF_8));
                json.entrySet().forEach(entry -> entries.put(entry.getKey(), entry.getValue().getAsString()));
            }
        }
        catch (IOException e) {
            BookshelfMod.LOG.error("Failed to read the English translations.", e);
        }
        return entries;
    }

    private CommandText() {
    }
}
