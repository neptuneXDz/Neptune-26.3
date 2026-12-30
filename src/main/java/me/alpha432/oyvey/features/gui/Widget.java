package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.util.ColorUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.ScissorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Widget
        extends Feature {
    protected GuiGraphics context;
    private final List<Item> items = new ArrayList<>();
    public boolean drag;
    private int x;
    private int y;
    private int x2;
    private int y2;
    private int width;
    private int height;
    private boolean open;
    private boolean hidden = false;
    private int scrollOffset;

    public Widget(String name, int x, int y, boolean open) {
        super(name);
        this.x = x;
        this.y = y;
        this.width = 88;
        this.height = 18;
        this.open = open;
    }

    private void drag(int mouseX, int mouseY) {
        if (!this.drag) {
            return;
        }
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int nextX = this.x2 + mouseX;
        int nextY = this.y2 + mouseY;
        int visibleHeight = this.height;
        if (this.open) {
            visibleHeight += Math.min((int) this.getTotalItemHeight(),
                    Math.max(0, screenHeight - 32 - this.height));
        }
        int maxY = Math.max(32, screenHeight - visibleHeight);
        this.x = Math.max(0, Math.min(nextX, Math.max(0, screenWidth - this.width)));
        this.y = Math.max(32, Math.min(nextY, maxY));
    }

    public void drawScreen(GuiGraphics context, int mouseX, int mouseY, float partialTicks) {
        this.context = context;
        this.drag(mouseX, mouseY);
        this.clampScrollOffset();
        float totalItemHeight = this.open ? this.getTotalItemHeight() - 2.0f : 0.0f;
        int accent = ClickGuiModule.getInstance().rainbow.getValue()
                ? ColorUtil.rainbow(ClickGuiModule.getInstance().rainbowHue.getValue()).getRGB()
                : ClickGuiModule.getInstance().topColor.getValue().getRGB();
        context.fill(this.x, this.y, this.x + this.width, this.y + this.height, 0xFF171D2A);
        context.fill(this.x, this.y, this.x + 3, this.y + this.height, accent);
        context.fill(this.x + 3, this.y, this.x + this.width, this.y + this.height, 0xFF202A3A);
        drawString(this.getName().toUpperCase(), this.x + 9.0f, this.y + 5.0f, -1);
        drawString(this.open ? "−" : "+", this.x + this.width - 12.0f, this.y + 4.0f, 0xFF9AAAC0);
        if (this.open) {
            context.fill(this.x, this.y + this.height, this.x + this.width,
                    this.y + this.height + (int) totalItemHeight + 2, 0xF20C111B);
            context.fill(this.x, this.y + this.height, this.x + this.width, this.y + this.height + 1, 0xFF34445B);
        }
        ScissorUtil.enable(context, x, y + height, x + width, mc.getWindow().getGuiScaledHeight());

        if (this.open) {
            float y = (float) (this.getY() + this.getHeight()) - 3.0f - this.scrollOffset;
            for (Item item : this.getItems()) {
                if (item.isHidden()) continue;
                item.setLocation((float) this.x + 2.0f, y);
                item.setWidth(this.getWidth() - 4);
                if (item.isHovering(mouseX, mouseY)) {
                    ScissorUtil.disable(context);
                }
                item.drawScreen(context, mouseX, mouseY, partialTicks);

                if (item.isHovering(mouseX, mouseY)) {
                    ScissorUtil.enable(context);
                }
                y += (float) item.getHeight() + 2f;
            }
        }

        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int trackTop = this.y + this.height + 3;
        int trackBottom = screenHeight - 4;
        int trackHeight = Math.max(0, trackBottom - trackTop);
        int contentHeight = (int) this.getTotalItemHeight();
        int viewportHeight = Math.max(0, screenHeight - this.y - this.height - 12);
        if (this.open && contentHeight > viewportHeight && trackHeight > 0) {
            int thumbHeight = Math.max(12, trackHeight * viewportHeight / Math.max(1, contentHeight));
            thumbHeight = Math.min(trackHeight, thumbHeight);
            int maxScroll = Math.max(1, contentHeight - viewportHeight);
            int thumbY = trackTop + (trackHeight - thumbHeight) * this.scrollOffset / maxScroll;
            context.fill(this.x + this.width - 3, trackTop, this.x + this.width - 1,
                    trackBottom, 0x663A465B);
            context.fill(this.x + this.width - 3, thumbY, this.x + this.width - 1,
                    thumbY + thumbHeight, accent);
        }

        ScissorUtil.disable(context);
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
            this.x2 = this.x - mouseX;
            this.y2 = this.y - mouseY;
            OyVeyGui.getClickGui().getComponents().forEach(component -> {
                if (component.drag) {
                    component.drag = false;
                }
            });
            this.drag = true;
            return;
        }
        if (mouseButton == 1 && this.isHovering(mouseX, mouseY)) {
            this.open = !this.open;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            return;
        }
        if (!this.open) {
            return;
        }
        this.getItems().stream().filter(item -> !item.isHidden())
                .forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.drag = false;
        }
        if (!this.open) {
            return;
        }
        this.getItems().stream().filter(item -> !item.isHidden())
                .forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
    }

    public void onKeyTyped(String typedChar, int keyCode) {
        if (!this.open) {
            return;
        }
        this.getItems().stream().filter(item -> !item.isHidden())
                .forEach(item -> item.onKeyTyped(typedChar, keyCode));
    }

    public void onKeyPressed(int key) {
        if (!open) return;
        this.getItems().stream().filter(item -> !item.isHidden())
                .forEach(item -> item.onKeyPressed(key));
    }

    public void addButton(Button button) {
        this.items.add(button);
    }

    public int getX() {
        return this.x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return this.width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return this.height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public boolean isOpen() {
        return this.open;
    }

    public final List<Item> getItems() {
        return this.items;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth() && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight() - (this.open ? 2 : 0);
    }

    public void scrollBy(int amount) {
        if (!this.open) return;
        this.scrollOffset += amount;
        clampScrollOffset();
    }

    private void clampScrollOffset() {
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int viewportHeight = Math.max(0, screenHeight - this.y - this.height - 12);
        int maxOffset = Math.max(0, (int) this.getTotalItemHeight() - viewportHeight);
        this.scrollOffset = Math.max(0, Math.min(maxOffset, this.scrollOffset));
    }

    private float getTotalItemHeight() {
        float height = 0.0f;
        for (Item item : this.getItems()) {
            if (item.isHidden()) continue;
            height += (float) item.getHeight() + 2;
        }
        return height;
    }

    protected void drawString(String text, double x, double y, Color color) {
        drawString(text, x, y, color.hashCode());
    }

    protected void drawString(String text, double x, double y, int color) {
        context.drawString(mc.font, text, (int) x, (int) y, color);
    }
}