package net.darkhax.bookshelf.internal.command;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.command.CommandSource;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;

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

    static ITextComponent literal(String text) {
        return new StringTextComponent(text);
    }

    static ITextComponent translate(String key, Object... args) {
        return new TranslationTextComponent(key, args);
    }

    /**
     * Adds a line that does not have the color of the first line.
     */
    static ITextComponent line(ITextComponent text, ITextComponent line) {
        return text.appendSibling(color(literal("\n"), TextFormatting.WHITE).appendSibling(line));
    }

    static ITextComponent color(ITextComponent text, TextFormatting color) {
        return text.applyTextStyle(color);
    }

    static ITextComponent hover(ITextComponent text, ITextComponent hover) {
        return text.applyTextStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
    }

    static ITextComponent click(ITextComponent text, ClickEvent.Action action, String value) {
        return text.applyTextStyle(style -> style.setClickEvent(new ClickEvent(action, value)));
    }

    /**
     * Creates text that can be clicked to copy something.
     */
    static ITextComponent copy(String value) {
        return click(color(translate("commands.bookshelf.copy"), TextFormatting.AQUA), ClickEvent.Action.COPY_TO_CLIPBOARD, value);
    }

    /**
     * Sends text that can be copied. The console gets the text in English, because it can not translate it.
     */
    static void send(CommandSource source, ITextComponent text) {
        source.sendFeedback(source.getEntity() == null ? literal(plain(text)) : line(text, copy(plain(text))), false);
    }

    /**
     * Sends an error. The console gets the text in English, because it can not translate it.
     */
    static void fail(CommandSource source, ITextComponent text) {
        source.sendErrorMessage(source.getEntity() == null ? literal(plain(text)) : text);
    }

    /**
     * Gets the text in English and without formatting. Unlike the text of the component itself, this also works on a
     * dedicated server.
     */
    static String plain(ITextComponent text) {
        final StringBuilder builder = new StringBuilder();
        final String english = text instanceof TranslationTextComponent ? ENGLISH.get(((TranslationTextComponent) text).getKey()) : null;
        if (english != null) {
            final Object[] args = ((TranslationTextComponent) text).getFormatArgs().clone();
            for (int i = 0; i < args.length; i++) {
                args[i] = args[i] instanceof ITextComponent ? plain((ITextComponent) args[i]) : args[i];
            }
            builder.append(String.format(english, args));
        }
        else {
            builder.append(text.getUnformattedComponentText());
        }
        text.getSiblings().forEach(sibling -> builder.append(plain(sibling)));
        return builder.toString();
    }
}
