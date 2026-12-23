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

        // if input begins with "#" its a hex color
        if (value.startsWith("#")) {
            int color;
            if (value.length() == 4) {
                char[] c = value.toCharArray();
                String hex = "" + c[1] + c[1] + c[2] + c[2] + c[3] + c[3];
                color = Integer.parseInt(hex, 16);
            } else {
                color = Integer.parseInt(value.substring(1), 16);
            }

            return new Color(color);
        }

        if (value.startsWith("hsb:")) {
            int[] elements = parseColorElements(reader, value.substring(4));

            int hue = elements[0];
            if (hue < 0 || hue > 360) {
                throw CommandExceptions.invalidArgument("Hue value must be between 0-360")
                        .createWithContext(reader);
            }

            int saturation = elements[1];
            if (saturation < 0 || saturation > 100) {
                throw CommandExceptions.invalidArgument("Saturation value must be between 0-100")
                        .createWithContext(reader);
            }

            int brightness = elements[2];
            if (brightness < 0 || brightness > 100) {
                throw CommandExceptions.invalidArgument("Brightness value must be between 0-100")
                        .createWithContext(reader);
            }

            return Color.getHSBColor((float) hue / 360.0f,
                    (float) saturation / 100.0f,
                    (float) brightness / 100.0f);
        }

        Color format = parseFormatting(value);
        if (format != null) return format;

        int[] elements = parseColorElements(reader, value);
        for (int i = 0; i < elements.length; ++i) {
            int element = elements[i];
            if (element < 0 || element > 255) {
                throw CommandExceptions.invalidArgument("%s value must be between 0-255", RGBA_VALUES[i])
                        .createWithContext(reader);
            }
        }

        return new Color(elements[0],
                elements[1],
                elements[2],
                elements.length == 4 ? elements[3] : 255);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String input = builder.getRemainingLowerCase();
        if (input.isEmpty()) {
            builder.suggest("#");
            builder.suggest("hsb:");
            return builder.buildFuture();
        }

        if (input.startsWith("#")) {
            builder.suggest(input);
        } else if (input.startsWith("h")) {
            if (input.startsWith("hsb:")) builder.suggest(input);
            else builder.suggest("hsb:");
        } else if (!Character.isDigit(input.charAt(0))){
            return suggest(List.of("black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"), builder);
        }

        return builder.buildFuture();
    }

    private int[] parseColorElements(StringReader reader, String value) throws CommandSyntaxException {
        String[] parts = value.split(",");
        if (parts.length < 3) {
            throw CommandExceptions.invalidArgument("Color element must have three values (with optional alpha value), either RGB(A) or hsb:HSB")
                    .createWithContext(reader);
        }

        int[] elements = new int[parts.length];
        for (int i = 0; i < parts.length; ++i) {
            elements[i] = Integer.parseInt(parts[i]);
        }
        return elements;
    }

    private Color parseFormatting(String value) {
        return switch (value.toLowerCase(java.util.Locale.ROOT)) {
            case "black" -> Color.BLACK;
            case "dark_blue" -> new Color(0,0,170);
            case "dark_green" -> new Color(0,170,0);
            case "dark_aqua" -> new Color(0,170,170);
            case "dark_red" -> new Color(170,0,0);
            case "dark_purple" -> new Color(170,0,170);
            case "gold" -> new Color(255,170,0);
            case "gray" -> new Color(170,170,170);
            case "dark_gray" -> new Color(85,85,85);
            case "blue" -> new Color(85,85,255);
            case "green" -> new Color(85,255,85);
            case "aqua" -> new Color(85,255,255);
            case "red" -> new Color(255,85,85);
            case "light_purple" -> new Color(255,85,255);
            case "yellow" -> new Color(255,255,85);
            case "white" -> Color.WHITE;
            default -> null;
        };
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static Color getColor(CommandContext<?> ctx, String name) {
        return ctx.getArgument(name, Color.class);
    }

    public static ColorArgumentType color() {
        return new ColorArgumentType();
    }
}
