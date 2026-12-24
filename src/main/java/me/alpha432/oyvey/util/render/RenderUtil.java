package me.alpha432.oyvey.util.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.Color;

public final class RenderUtil {
    private RenderUtil() {
    }

    public static void rect(GuiGraphicsExtractor context, float x1, float y1, float x2, float y2, int color) {
        context.fill(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2), color);
    }

    public static void rect(GuiGraphicsExtractor context, float x1, float y1, float x2, float y2, int color, float width) {
        int w = Math.max(1, Math.round(width));
        int left = Math.round(x1), top = Math.round(y1), right = Math.round(x2), bottom = Math.round(y2);
        context.fill(left, top, right, top + w, color);
        context.fill(right - w, top, right, bottom, color);
        context.fill(left, bottom - w, right, bottom, color);
        context.fill(left, top, left + w, bottom, color);
    }

    public static void horizontalGradient(GuiGraphicsExtractor context, float x1, float y1, float x2, float y2, Color left, Color right) {
        gradient(context, Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2),
                left.getRGB(), left.getRGB(), right.getRGB(), right.getRGB());
    }

    public static void verticalGradient(GuiGraphicsExtractor context, float x1, float y1, float x2, float y2, Color top, Color bottom) {
        gradient(context, Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2),
                top.getRGB(), bottom.getRGB(), bottom.getRGB(), top.getRGB());
    }

    public static void gradient(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2,
                                int topLeft, int bottomLeft, int bottomRight, int topRight) {
        int width = Math.max(0, x2 - x1);
        if (width == 0 || y2 <= y1) return;

        // A four-pixel strip keeps the gradient smooth while avoiding one draw call per pixel.
        int segments = Math.max(1, (width + 3) / 4);
        for (int i = 0; i < segments; i++) {
            int left = x1 + (i * width) / segments;
            int right = x1 + ((i + 1) * width) / segments;
            float amount = ((left + right) * 0.5f - x1) / width;
            graphics.fillGradient(left, y1, right, y2,
                    blend(topLeft, topRight, amount), blend(bottomLeft, bottomRight, amount));
        }
    }

    private static int blend(int from, int to, float amount) {
        int a = Math.round(((from >>> 24) & 255) * (1 - amount) + ((to >>> 24) & 255) * amount);
        int r = Math.round(((from >>> 16) & 255) * (1 - amount) + ((to >>> 16) & 255) * amount);
        int g = Math.round(((from >>> 8) & 255) * (1 - amount) + ((to >>> 8) & 255) * amount);
        int b = Math.round((from & 255) * (1 - amount) + (to & 255) * amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
