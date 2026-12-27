package net.darkhax.bookshelf.internal.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Creates the text that is used by the commands.
 */
final class CommandText {

    /**
     * The English text of this mod. A dedicated server only knows the text of the base game.
     */
    private static final Map<String, String> ENGLISH = new HashMap<>();

    static {
        try (InputStream stream = CommandText.class.getResourceAsStream("/assets/bookshelf/lang/en_us.json")) {
            final JsonObject json = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                if (entry.getKey().startsWith("commands.bookshelf.")) {
                    ENGLISH.put(entry.getKey(), entry.getValue().getAsString());
                }
            }
        }
        catch (Exception e) {
            throw new IllegalStateException("Could not read the language file.", e);
        }
    }

    static MutableComponent literal(String text) {
        return new TextComponent(text);
    }

    static MutableComponent translate(String key, Object... args) {
        return new TranslatableComponent(key, args);
    }

    /**
     * Adds a line that does not have the color of the first line.
     */
    static MutableComponent line(MutableComponent text, Component line) {
        return text.append(color(literal("\n"), ChatFormatting.WHITE).append(line));
    }

    static MutableComponent color(MutableComponent text, ChatFormatting color) {
        return text.withStyle(color);
    }

    static MutableComponent hover(MutableComponent text, Component hover) {
        return text.withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
    }

    static MutableComponent click(MutableComponent text, ClickEvent.Action action, String value) {
        return text.withStyle(style -> style.withClickEvent(new ClickEvent(action, value)));
    }

    /**
     * Creates text that can be clicked to copy something.
     */
    static MutableComponent copy(String value) {
        return click(color(translate("commands.bookshelf.copy"), ChatFormatting.AQUA), ClickEvent.Action.COPY_TO_CLIPBOARD, value);
    }

    /**
     * Sends text that can be copied. The console gets the text in English, because it can not translate it.
     */
    static void send(CommandSourceStack source, MutableComponent text) {
        source.sendSuccess(source.getEntity() == null ? literal(plain(text)) : line(text, copy(plain(text))), false);
    }

    /**
     * Sends an error. The console gets the text in English, because it can not translate it.
     */
    static void fail(CommandSourceStack source, MutableComponent text) {
        source.sendFailure(source.getEntity() == null ? literal(plain(text)) : text);
    }

    /**
     * Gets the text in English and without formatting. Unlike the text of the component itself, this also works on a
     * dedicated server.
     */
    static String plain(Component text) {
        final StringBuilder builder = new StringBuilder();
        final String english = text instanceof TranslatableComponent ? ENGLISH.get(((TranslatableComponent) text).getKey()) : null;
        if (english != null) {
            final Object[] args = ((TranslatableComponent) text).getArgs().clone();
            for (int i = 0; i < args.length; i++) {
                args[i] = args[i] instanceof Component ? plain((Component) args[i]) : args[i];
            }
            builder.append(String.format(english, args));
        }
        else {
            builder.append(text.getContents());
        }
        text.getSiblings().forEach(sibling -> builder.append(plain(sibling)));
        return builder.toString();
    }
}
