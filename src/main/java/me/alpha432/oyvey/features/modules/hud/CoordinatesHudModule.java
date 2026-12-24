package me.alpha432.oyvey.features.modules.hud;

import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.features.modules.client.HudModule;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class CoordinatesHudModule extends HudModule {
    public final Setting<Boolean> nether = bool("Nether", false);

    private int cachedX = Integer.MIN_VALUE;
    private int cachedY = Integer.MIN_VALUE;
    private int cachedZ = Integer.MIN_VALUE;
    private boolean cachedNether;
    private ResourceKey<Level> cachedDimension;
    private String cachedText;

    public CoordinatesHudModule() {
        super("Coordinates", "Display coordinates", 150, 20);
    }

    @Override
    protected void render(Render2DEvent e) {
        super.render(e);

        if (nullCheck()) return;

        int x = mc.player.getBlockX();
        int y = mc.player.getBlockY();
        int z = mc.player.getBlockZ();
        boolean showNether = nether.getValue();
        ResourceKey<Level> dimension = mc.player.level().dimension();

        if (cachedText == null || x != cachedX || y != cachedY || z != cachedZ
                || showNether != cachedNether || !dimension.equals(cachedDimension)) {
            StringBuilder text = new StringBuilder(48)
                    .append("X: ").append(x)
                    .append(" Y: ").append(y)
                    .append(" Z: ").append(z);

            if (showNether) {
                if (dimension == Level.NETHER) {
                    text.append(" [").append(x * 8).append(", ").append(z * 8).append(']');
                } else if (dimension == Level.OVERWORLD) {
                    text.append(" [").append(Math.floorDiv(x, 8))
                            .append(", ").append(Math.floorDiv(z, 8)).append(']');
                }
            }

            cachedX = x;
            cachedY = y;
            cachedZ = z;
            cachedNether = showNether;
            cachedDimension = dimension;
            cachedText = text.toString();
            setWidth(mc.font.width(cachedText));
        }

        e.getContext().text(mc.font, cachedText, (int) getX(), (int) getY(), -1);
        setHeight(mc.font.lineHeight);
    }
}
