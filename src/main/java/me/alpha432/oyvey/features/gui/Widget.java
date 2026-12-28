package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.Button;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.util.ColorUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.ScissorUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Widget extends Feature {
    protected GuiGraphicsExtractor context;
    private final List<Item> items = new ArrayList<>();
    public boolean drag;
    private int x, y, x2, y2, width, height;
    private int scrollOffset;
    private boolean scrollDragging;
    private int scrollDragOffset;
    private boolean open;
    private boolean hidden = false;

    public Widget(String name, int x, int y, boolean open) {
        super(name);
        this.x = x;
        this.y = y;
        this.width = 88;
        this.height = 20;
        this.open = open;
    }

    private void drag(int mouseX, int mouseY) {
        if (!this.drag) return;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        this.x = clamp(this.x2 + mouseX, 0, Math.max(0, screenWidth - this.width));
        this.y = clamp(this.y2 + mouseY, 22, Math.max(22, screenHeight - 18));
    }

    private int getViewportTop() {
        return this.y + this.height - 1;
    }

    private int getViewportBottom() {
        return Math.max(getViewportTop(), mc.getWindow().getGuiScaledHeight() - 18);
    }

    private int getContentHeight() {
        return Math.max(0, Math.round(this.getTotalItemHeight() - 2.0f));
    }

    private int getMaxScroll() {
        return Math.max(0, this.getContentHeight() - (this.getViewportBottom() - this.getViewportTop()));
    }

    private int getVisiblePanelBottom() {
        if (!this.open) return this.y + this.height;
        return Math.min(this.getViewportBottom(),
                this.getViewportTop() + this.getContentHeight() - this.scrollOffset);
    }

    public boolean isMouseOverPanel(int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX <= this.x + this.width
                && mouseY >= this.y && mouseY <= this.getVisiblePanelBottom();
    }

    public void scrollPanel(int amount) {
        this.scrollOffset = clamp(this.scrollOffset + amount, 0, this.getMaxScroll());
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public void drawScreen(GuiGraphicsExtractor context, int mouseX, int mouseY, float partialTicks) {
        this.context = context;
        // Refresh conditional setting visibility before measuring or drawing the panel.
        for (Item item : this.items) item.update();

        // Keep the panel header reachable if the window is resized or the GUI scale changes.
        int screenWidth = context.guiWidth();
        int screenHeight = context.guiHeight();
        this.x = clamp(this.x, 0, Math.max(0, screenWidth - this.width));
        this.y = clamp(this.y, 22, Math.max(22, screenHeight - 18));

        this.drag(mouseX, mouseY);
        this.scrollOffset = clamp(this.scrollOffset, 0, this.getMaxScroll());
        if (this.scrollDragging && this.getMaxScroll() > 0) {
            int viewportTop = this.getViewportTop();
            int viewportBottom = this.getViewportBottom();
            int trackHeight = viewportBottom - viewportTop;
            int thumbHeight = Math.max(12, trackHeight * trackHeight
                    / Math.max(trackHeight, this.getContentHeight()));
            int thumbTravel = trackHeight - thumbHeight;
            if (thumbTravel > 0) {
                int thumbY = clamp(mouseY - this.scrollDragOffset,
                        viewportTop, viewportBottom - thumbHeight);
                this.scrollOffset = (int) ((long) (thumbY - viewportTop)
                        * this.getMaxScroll() / thumbTravel);
            }
        }

        int viewportTop = this.getViewportTop();
        int viewportBottom = this.getViewportBottom();
        int panelBottom = this.getVisiblePanelBottom();
        ClickGuiModule theme = ClickGuiModule.getInstance();
        Color accent = theme.rainbow.getValue()
                ? ColorUtil.rainbow(theme.rainbowHue.getValue()) : theme.topColor.getValue();
        Color accentEnd = theme.color.getValue();

        // The panel body stays fixed while its contents scroll beneath the header.
        context.fill(this.x + 2, this.y + 3, this.x + this.width + 2,
                panelBottom + 4, 0x55000000);
        context.fill(this.x, this.y, this.x + this.width,
                panelBottom, 0xD9101220);
        RenderUtil.rect(context, this.x, this.y, this.x + this.width,
                panelBottom, 0x665A526F, 1.0f);

        RenderUtil.horizontalGradient(context, this.x + 1, this.y + 1,
                this.x + this.width - 1, this.y + 17, accent, accentEnd);
        context.fill(this.x + 1, this.y + 17, this.x + this.width - 1,
                this.y + 18, 0xAAFFFFFF);
        drawString(this.getName().toUpperCase(), this.x + 6.0f,
                this.y + 5.0f, Color.WHITE.getRGB());
        context.fill(this.x + this.width - 11, this.y + 7,
                this.x + this.width - 7, this.y + 11, 0xDDEFE7FF);

        if (this.open && viewportBottom > viewportTop) {
            // Clip every setting and module row to the fixed content viewport.
            ScissorUtil.enable(context, this.x + 1, viewportTop,
                    this.x + this.width - 1, viewportBottom);
            float itemY = viewportTop - this.scrollOffset;
            for (Item item : this.getItems()) {
                if (item.isHidden()) continue;
                item.setLocation(this.x + 3.0f, itemY);
                item.setWidth(this.getWidth() - 6);
                item.drawScreen(context, mouseX, mouseY, partialTicks);
                itemY += item.getHeight() + 2f;
            }
            ScissorUtil.disable(context);

            int maxScroll = this.getMaxScroll();
            if (maxScroll > 0) {
                int trackHeight = viewportBottom - viewportTop;
                int thumbHeight = Math.max(12, trackHeight * trackHeight
                        / Math.max(trackHeight, this.getContentHeight()));
                int thumbTravel = trackHeight - thumbHeight;
                int thumbY = viewportTop + (int) ((long) thumbTravel
                        * this.scrollOffset / maxScroll);
                context.fill(this.x + this.width - 5, viewportTop,
                        this.x + this.width - 1, viewportBottom, 0x664F485A);
                context.fill(this.x + this.width - 5, thumbY,
                        this.x + this.width - 1, thumbY + thumbHeight,
                        this.scrollDragging ? 0xFFFFD8FF : 0xDDBB91F5);
            }
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == InputConstants.MOUSE_BUTTON_LEFT && this.isHovering(mouseX, mouseY)) {
            this.x2 = this.x - mouseX;
            this.y2 = this.y - mouseY;
            OyVeyGui.getClickGui().getComponents().forEach(component -> component.drag = false);
            this.drag = true;
            return;
        }
        if (mouseButton == InputConstants.MOUSE_BUTTON_RIGHT && this.isHovering(mouseX, mouseY)) {
            this.open = !this.open;
            if (!this.open) {
                this.scrollOffset = 0;
                this.clearInputFocus();
            }
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            return;
        }
        if (this.open && mouseButton == InputConstants.MOUSE_BUTTON_LEFT
                && this.getMaxScroll() > 0 && mouseX >= this.x + this.width - 6
                && mouseX <= this.x + this.width
                && mouseY >= this.getViewportTop() && mouseY <= this.getViewportBottom()) {
            int viewportTop = this.getViewportTop();
            int viewportBottom = this.getViewportBottom();
            int trackHeight = viewportBottom - viewportTop;
            int thumbHeight = Math.max(12, trackHeight * trackHeight
                    / Math.max(trackHeight, this.getContentHeight()));
            int thumbTravel = trackHeight - thumbHeight;
            int thumbY = viewportTop + (int) ((long) thumbTravel
                    * this.scrollOffset / this.getMaxScroll());
            this.scrollDragOffset = mouseY >= thumbY && mouseY <= thumbY + thumbHeight
                    ? mouseY - thumbY : thumbHeight / 2;
            int targetThumbY = clamp(mouseY - this.scrollDragOffset,
                    viewportTop, viewportBottom - thumbHeight);
            if (thumbTravel > 0) {
                this.scrollOffset = (int) ((long) (targetThumbY - viewportTop)
                        * this.getMaxScroll() / thumbTravel);
            }
            this.scrollDragging = true;
            return;
        }
        if (this.open && mouseY >= this.getViewportTop()
                && mouseY <= this.getViewportBottom() && mouseX >= this.x
                && mouseX <= this.x + this.width - 6) {
            this.getItems().forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == InputConstants.MOUSE_BUTTON_LEFT) {
            this.drag = false;
            this.scrollDragging = false;
        }
        if (this.open) this.getItems().forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
    }

    public void clearInputFocus() {
        for (Item item : this.items) {
            if (item instanceof me.alpha432.oyvey.features.gui.items.buttons.ModuleButton moduleButton) {
                moduleButton.clearInputFocus();
            }
        }
    }

    public void onKeyTyped(String typedChar, int keyCode) {
        if (this.open) this.getItems().forEach(item -> item.onKeyTyped(typedChar, keyCode));
    }

    public void onKeyPressed(int key) {
        if (open) this.getItems().forEach(item -> item.onKeyPressed(key));
    }

    public void addButton(Button button) { this.items.add(button); }
    public int getX() { return this.x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return this.y; }
    public void setY(int y) { this.y = y; }
    public int getWidth() { return this.width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return this.height; }
    public void setHeight(int height) { this.height = height; }
    public boolean isHidden() { return this.hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
    public boolean isOpen() { return this.open; }
    public final List<Item> getItems() { return this.items; }

    public boolean isHovering(int mouseX, int mouseY) {
        return mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY() && mouseY <= this.getY() + 18;
    }

    private float getTotalItemHeight() {
        float total = 0.0f;
        for (Item item : this.getItems()) if (!item.isHidden()) total += item.getHeight() + 2;
        return total;
    }

    protected void drawString(String text, double x, double y, Color color) {
        drawString(text, x, y, color.getRGB());
    }

    protected void drawString(String text, double x, double y, int color) {
        context.text(mc.font, text, (int) x, (int) y, color);
    }
}
