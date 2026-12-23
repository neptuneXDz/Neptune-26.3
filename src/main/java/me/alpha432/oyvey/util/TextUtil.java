package me.alpha432.oyvey.util;

import dev.cattyn.catformat.CatFormat;
import dev.cattyn.catformat.CatFormatImpl;
import dev.cattyn.catformat.text.Modifier;
import dev.cattyn.catformat.text.TextWrapper;
import me.alpha432.oyvey.OyVey;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class TextUtil {
    private static CatFormat<MutableComponent> formatter;

    private TextUtil() {
        throw new AssertionError("Can't create an instance of utility class");
    }

    public static void init() {
        if (formatter != null) throw new IllegalStateException("Formatter is already initialized");
        formatter = new CatFormatImpl<>(new MinecraftTextWrapper());
        initColors();
    }

    public static MutableComponent text(String content, Object... obj) {
        if (obj == null || obj.length == 0) {
            return formatter.format(content);
        }
        return formatter.format(content, obj);
    }

    public static CatFormat<MutableComponent> getFormatter() {
        return formatter;
    }

    private static void initColors() {
        formatter.add("global", () -> OyVey.colorManager.getColorAsInt());
    }

    private static final class MinecraftTextWrapper implements TextWrapper<MutableComponent> {
        @Override
        public MutableComponent colored(MutableComponent text, int color) {
            return text.withStyle(style -> style.withColor(color));
        }

        @Override
        public MutableComponent concat(MutableComponent text, MutableComponent text2) {
            return text.append(text2);
        }

        @Override
        public MutableComponent modify(MutableComponent text, int modifiers) {
            return text.withStyle(style -> {
                Style result = style;
                if (Modifier.BOLD.isIn(modifiers)) result = result.withBold(true);
                if (Modifier.ITALIC.isIn(modifiers)) result = result.withItalic(true);
                if (Modifier.UNDERLINE.isIn(modifiers)) result = result.withUnderlined(true);
                if (Modifier.STRIKETHROUGH.isIn(modifiers)) result = result.withStrikethrough(true);
                if (Modifier.OBFUSCATED.isIn(modifiers)) result = result.withObfuscated(true);
                return result;
            });
        }

        @Override
        public MutableComponent newText(String content) {
            return Component.literal(content);
        }
    }
}
