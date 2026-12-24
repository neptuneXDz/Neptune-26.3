package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;

public class FpsHudModule extends HudModule {
    private int cachedFps = Integer.MIN_VALUE;
    private String cachedText;

    public FpsHudModule() {
        super("FPS", "Display FPS", 80, 20);
    }

    @Override
    protected void render(Render2DEvent e) {
        super.render(e);

        int fps = mc.getFps();
        if (fps != cachedFps) {
            cachedFps = fps;
            cachedText = "FPS: " + fps;
            setWidth(mc.font.width(cachedText));
        }

        e.getContext().text(mc.font, cachedText, (int) getX(), (int) getY(), -1);
        setHeight(mc.font.lineHeight);
    }
}
