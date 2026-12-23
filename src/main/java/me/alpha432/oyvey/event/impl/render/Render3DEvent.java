package me.alpha432.oyvey.event.impl.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.alpha432.oyvey.event.Event;
import net.minecraft.client.renderer.SubmitNodeCollector;

public class Render3DEvent extends Event {
    private final PoseStack matrix;
    private final SubmitNodeCollector collector;
    private final float partialTicks;

    public Render3DEvent(PoseStack matrix, SubmitNodeCollector collector, float partialTicks) {
        this.matrix = matrix;
        this.collector = collector;
        this.partialTicks = partialTicks;
    }

    public PoseStack getMatrix() { return matrix; }
    public SubmitNodeCollector getCollector() { return collector; }
    public float getPartialTicks() { return partialTicks; }
}
