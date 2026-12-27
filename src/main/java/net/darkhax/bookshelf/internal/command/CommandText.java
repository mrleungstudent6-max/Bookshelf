package net.darkhax.bookshelf.internal.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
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

    static Component literal(String text) {
        return new TextComponent(text);
    }

    static Component translate(String key, Object... args) {
        return new TranslatableComponent(key, args);
    }

    /**
     * Adds a line that does not have the color of the first line.
     */
    static Component line(Component text, Component line) {
        return text.append(color(literal("\n"), ChatFormatting.WHITE).append(line));
    }

    static Component color(Component text, ChatFormatting color) {
        return text.withStyle(color);
    }

    static Component hover(Component text, Component hover) {
        return text.withStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
    }

    static Component click(Component text, ClickEvent.Action action, String value) {
        return text.withStyle(style -> style.setClickEvent(new ClickEvent(action, value)));
    }

    /**
     * Creates text that can be clicked to copy something.
     */
    static Component copy(String value) {
        return click(color(translate("commands.bookshelf.copy"), ChatFormatting.AQUA), ClickEvent.Action.COPY_TO_CLIPBOARD, value);
    }

    /**
     * Sends text that can be copied. The console gets the text in English, because it can not translate it.
     */
    static void send(CommandSourceStack source, Component text) {
        source.sendSuccess(source.getEntity() == null ? literal(plain(text)) : line(text, copy(plain(text))), false);
    }

    /**
     * Sends an error. The console gets the text in English, because it can not translate it.
     */
    static void fail(CommandSourceStack source, Component text) {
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
