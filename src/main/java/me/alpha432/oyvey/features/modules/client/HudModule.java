package me.alpha432.oyvey.features.modules.client;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.event.impl.render.Render2DEvent;
import me.alpha432.oyvey.event.system.Subscribe;
import me.alpha432.oyvey.features.gui.HudEditorScreen;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.client.gui.screens.ChatScreen;
import org.joml.Vector2f;

public abstract class HudModule extends Module {
    private static final int SNAP_SIZE = 16;
    public final Setting<Vector2f> pos = vec2f("Position", 0.5f, 0.5f);

    private float dragX, dragY, width, height;
    private boolean dragging, button;

    public HudModule(String name, String description, float width, float height) {
        super(name, description, Category.HUD);
        this.width = width;
        this.height = height;
    }

    public float getX() {
        float screenWidth = mc.getWindow().getGuiScaledWidth();
        float x = screenWidth * pos.getValue().x();
        // Keep HUD elements visible if the window or GUI scale changes after saving a layout.
        return clamp(x, 0, Math.max(0, screenWidth - width));
    }

    public float getY() {
        float screenHeight = mc.getWindow().getGuiScaledHeight();
        float heightWithChat = screenHeight - 14;
        float baseY = screenHeight * pos.getValue().y();
        float combined = baseY + getHeight();

        if (mc.gui.screen() instanceof ChatScreen) {
            baseY = Math.min(combined, heightWithChat) - getHeight();
        }
        // Apply bounds after the chat adjustment so the element remains on-screen at every GUI scale.
        return clamp(baseY, 0, Math.max(0, screenHeight - height));
    }

    @Subscribe
    public void onRender2DHud(Render2DEvent event) {
        render(event);
    }

    @Subscribe
    public void onMouse(MouseInputEvent event) {
        if (!(mc.gui.screen() instanceof HudEditorScreen) || nullCheck()) return;

        if (event.getAction() == 0) {
            button = false;
            dragging = false;
            HudEditorScreen.getInstance().currentDragging = null;
        }

        if (event.getAction() == 1 && event.getButton() == 0 && isHovering()) {
            button = true;
        }
    }

    protected void render(Render2DEvent event) {
        if (!(mc.gui.screen() instanceof HudEditorScreen) || nullCheck()) return;

        float x = getX();
        float y = getY();

        if (button) {
            if (!dragging && isHovering() && HudEditorScreen.getInstance().currentDragging == null) {
                dragX = getMouseX() - x;
                dragY = getMouseY() - y;
                dragging = true;
                HudEditorScreen.getInstance().currentDragging = this;
            }

            if (dragging) {
                float screenWidth = mc.getWindow().getGuiScaledWidth();
                float screenHeight = mc.getWindow().getGuiScaledHeight();
                float finalX = clamp(snap(getMouseX() - dragX), 0, Math.max(0, screenWidth - width));
                float finalY = clamp(snap(getMouseY() - dragY), 0, Math.max(0, screenHeight - height));

                pos.setValue(new Vector2f(finalX, finalY)
                        .div(screenWidth, screenHeight));
            }
        } else {
            dragging = false;
        }

        boolean shouldDrawDescription = isHovering() && !HudEditorScreen.getInstance().anyHover;
        if (HudEditorScreen.getInstance().currentDragging != null) {
            shouldDrawDescription = HudEditorScreen.getInstance().currentDragging == this;
        }

        if (shouldDrawDescription) {
            int textWidth = mc.font.width(getName());
            int textHeight = mc.font.lineHeight;
            float textX = x + width + 5;
            if (textX + textWidth > mc.getWindow().getGuiScaledWidth()) {
                textX = x - 5 - textWidth;
            }
            event.getContext().text(mc.font, getName(),
                    (int) textX, (int) (y + height / 2f - textHeight / 2f), -1);
            HudEditorScreen.getInstance().anyHover = true;
        }

        RenderUtil.rect(event.getContext(),
                x - 1, y - 1, x + width + 1, y + height + 1,
                OyVey.colorManager.getColor().getRGB(), 1.0f);
    }

    private static float snap(float value) {
        return Math.round(value / SNAP_SIZE) * SNAP_SIZE;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public int getMouseX() {
        return (int) (mc.mouseHandler.xpos() / mc.getWindow().getGuiScale());
    }

    public int getMouseY() {
        return (int) (mc.mouseHandler.ypos() / mc.getWindow().getGuiScale());
    }

    public void setBounds(float x, float y, float width, float height) {
        this.width = width;
        this.height = height;
        pos.setValue(new Vector2f(x, y)
                .div(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight()));
    }

    public boolean isHovering() {
        float x = getX();
        float y = getY();
        int mouseX = getMouseX();
        int mouseY = getMouseY();

        return mouseX >= x - 1 && mouseX <= x + width + 1
                && mouseY >= y - 1 && mouseY <= y + height + 1;
    }

    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public void setWidth(float width) { this.width = width; }
    public void setHeight(float height) { this.height = height; }
}