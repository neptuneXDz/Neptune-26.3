package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.BuildConfig;
import me.alpha432.oyvey.util.TextUtil;
import net.minecraft.network.chat.Component;

public class WatermarkHudModule extends HudModule {
    private static final String WATERMARK_TEMPLATE = "{global} %s {} %s";
    private static final String FULL_VERSION_TEMPLATE =
            "{global} %s {} %s/${BuildConfig.BRANCH}-${BuildConfig.HASH}";

    public final Setting<String> text = str("Text", BuildConfig.NAME);
    public final Setting<Boolean> fullVersion = new Setting<>("FullVersion", false);

    private String cachedLabel;
    private boolean cachedFullVersion;
    private boolean hasCachedWidth;

    public WatermarkHudModule() {
        super("Watermark", "Display watermark", 100, 10);
        if (BuildConfig.USING_GIT) {
            register(fullVersion);
        }
    }

    @Override
    protected void render(Render2DEvent e) {
        super.render(e);
        String label = text.getValue();
        boolean showFullVersion = fullVersion.getValue() && BuildConfig.USING_GIT;
        String watermarkString = showFullVersion ? FULL_VERSION_TEMPLATE : WATERMARK_TEMPLATE;

        // Rebuild the component each frame so the {global} colour remains animated.
        Component component = TextUtil.text(watermarkString, label, BuildConfig.VERSION);
        e.getContext().text(mc.font, component, (int) getX(), (int) getY(), -1);

        if (!hasCachedWidth || !java.util.Objects.equals(label, cachedLabel)
                || showFullVersion != cachedFullVersion) {
            setWidth(mc.font.width(component));
            cachedLabel = label;
            cachedFullVersion = showFullVersion;
            hasCachedWidth = true;
        }
        setHeight(mc.font.lineHeight);
    }
}
