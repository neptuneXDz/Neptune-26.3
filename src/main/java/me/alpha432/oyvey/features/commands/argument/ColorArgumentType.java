package me.alpha432.oyvey.features.commands.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.alpha432.oyvey.features.commands.CommandExceptions;
import net.minecraft.ChatFormatting;

import java.awt.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static me.alpha432.oyvey.features.commands.ArgumentSuggestions.suggest;

public final class ColorArgumentType implements ArgumentType<Color> {
    private static final List<String> EXAMPLES = List.of("hsb:55,100,100", "255,0,255", "0,255,255,80");
    private static final String[] RGBA_VALUES = {"Red", "Green", "Blue", "Alpha"};

    @Override
    public Color parse(StringReader reader) throws CommandSyntaxException {
        String value = reader.getRemaining();
        reader.setCursor(reader.getTotalLength());

        if (value.startsWith("#")) {
            int color;
            if (value.length() == 4) {
                char[] c = value.toCharArray();
                color = Integer.parseInt("" + c[1] + c[1] + c[2] + c[2] + c[3] + c[3], 16);
            } else {
                color = Integer.parseInt(value.substring(1), 16);
            }
            return new Color(color);
        }

        if (value.startsWith("hsb:")) {
            int[] elements = parseColorElements(reader, value.substring(4));
            int hue = elements[0], saturation = elements[1], brightness = elements[2];
            if (hue < 0 || hue > 360) throw CommandExceptions.invalidArgument("Hue value must be between 0-360").createWithContext(reader);
            if (saturation < 0 || saturation > 100) throw CommandExceptions.invalidArgument("Saturation value must be between 0-100").createWithContext(reader);
            if (brightness < 0 || brightness > 100) throw CommandExceptions.invalidArgument("Brightness value must be between 0-100").createWithContext(reader);
            return Color.getHSBColor((float) hue / 360.0f, (float) saturation / 100.0f, (float) brightness / 100.0f);
        }

        ChatFormatting format = parseFormatting(value);
        if (format != null) return legacyColor(format);

        int[] elements = parseColorElements(reader, value);
        if (elements.length > 4) throw CommandExceptions.invalidArgument("Color accepts RGB or RGBA values").createWithContext(reader);
        for (int i = 0; i < elements.length; ++i) {
            if (elements[i] < 0 || elements[i] > 255) {
                throw CommandExceptions.invalidArgument("%s value must be between 0-255", RGBA_VALUES[i]).createWithContext(reader);
            }
        }
        return new Color(elements[0], elements[1], elements[2], elements.length == 4 ? elements[3] : 255);
    }

    private static Color legacyColor(ChatFormatting format) {
        return switch (format) {
            case BLACK -> new Color(0x000000);
            case DARK_BLUE -> new Color(0x0000AA);
            case DARK_GREEN -> new Color(0x00AA00);
            case DARK_AQUA -> new Color(0x00AAAA);
            case DARK_RED -> new Color(0xAA0000);
            case DARK_PURPLE -> new Color(0xAA00AA);
            case GOLD -> new Color(0xFFAA00);
            case GRAY -> new Color(0xAAAAAA);
            case DARK_GRAY -> new Color(0x555555);
            case BLUE -> new Color(0x5555FF);
            case GREEN -> new Color(0x55FF55);
            case AQUA -> new Color(0x55FFFF);
            case RED -> new Color(0xFF5555);
            case LIGHT_PURPLE -> new Color(0xFF55FF);
            case YELLOW -> new Color(0xFFFF55);
            case WHITE -> new Color(0xFFFFFF);
            default -> Color.WHITE;
        };
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String input = builder.getRemainingLowerCase();
        if (input.isEmpty()) {
            builder.suggest("#");
            builder.suggest("hsb:");
            return builder.buildFuture();
        }
        if (input.startsWith("#")) builder.suggest(input);
        else if (input.startsWith("h")) {
            if (input.startsWith("hsb:")) builder.suggest(input);
            else builder.suggest("hsb:");
        } else if (!Character.isDigit(input.charAt(0))) {
            return suggest(Arrays.stream(ChatFormatting.values())
                    .filter(ColorArgumentType::isColor)
                    .map(format -> format.name().toLowerCase(java.util.Locale.ROOT)), builder);
        }
        return builder.buildFuture();
    }

    private int[] parseColorElements(StringReader reader, String value) throws CommandSyntaxException {
        String[] parts = value.split(",");
        if (parts.length < 3 || parts.length > 4) {
            throw CommandExceptions.invalidArgument("Color element must have three values (with optional alpha value), either RGB(A) or hsb:HSB").createWithContext(reader);
        }
        int[] elements = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; ++i) elements[i] = Integer.parseInt(parts[i].trim());
        } catch (NumberFormatException exception) {
            throw CommandExceptions.invalidArgument("Color values must be whole numbers").createWithContext(reader);
        }
        return elements;
    }

    private static boolean isColor(ChatFormatting format) {
        return switch (format) {
            case BLACK, DARK_BLUE, DARK_GREEN, DARK_AQUA, DARK_RED, DARK_PURPLE, GOLD, GRAY,
                 DARK_GRAY, BLUE, GREEN, AQUA, RED, LIGHT_PURPLE, YELLOW, WHITE -> true;
            default -> false;
        };
    }

    private ChatFormatting parseFormatting(String value) {
        try {
            ChatFormatting format = ChatFormatting.valueOf(value.toUpperCase(java.util.Locale.ROOT));
            return isColor(format) ? format : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    @Override
    public Collection<String> getExamples() { return EXAMPLES; }

    public static Color getColor(CommandContext<?> ctx, String name) { return ctx.getArgument(name, Color.class); }

    public static ColorArgumentType color() { return new ColorArgumentType(); }
}
