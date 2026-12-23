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
    private boolean open;
    private boolean hidden = false;

    public Widget(String name, int x, int y, boolean open) {
        super(name);
        this.x = x;
        this.y = y;
        this.width = 88;
        this.height = 18;
        this.open = open;
    }

    private void drag(int mouseX, int mouseY) {
        if (!this.drag) return;
        this.x = this.x2 + mouseX;
        this.y = this.y2 + mouseY;
    }

    public void drawScreen(GuiGraphicsExtractor context, int mouseX, int mouseY, float partialTicks) {
        this.context = context;
        this.drag(mouseX, mouseY);
        float totalItemHeight = this.open ? this.getTotalItemHeight() - 2.0f : 0.0f;
        int color = ClickGuiModule.getInstance().topColor.getValue().getRGB();
        context.fill(this.x, this.y - 1, this.x + this.width, this.y + this.height - 6,
                ClickGuiModule.getInstance().rainbow.getValue()
                        ? ColorUtil.rainbow(ClickGuiModule.getInstance().rainbowHue.getValue()).getRGB() : color);
        if (this.open) {
            RenderUtil.rect(context, this.x, this.y + 12.5f, this.x + this.width,
                    this.y + this.height + totalItemHeight, 0x77000000);
        }
        drawString(this.getName(), this.x + 3.0f, this.y - 4.0f - OyVeyGui.getClickGui().getTextOffset(), -1);
        ScissorUtil.enable(context, x, 0, x + width, mc.getWindow().getGuiScaledHeight());

        if (this.open) {
            float itemY = this.getY() + this.getHeight() - 3.0f;
            for (Item item : this.getItems()) {
                if (item.isHidden()) continue;
                item.setLocation(this.x + 2.0f, itemY);
                item.setWidth(this.getWidth() - 4);
                if (item.isHovering(mouseX, mouseY)) ScissorUtil.disable(context);
                item.drawScreen(context, mouseX, mouseY, partialTicks);
                if (item.isHovering(mouseX, mouseY)) ScissorUtil.enable(context);
                itemY += item.getHeight() + 2f;
            }
        }
        ScissorUtil.disable(context);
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
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            return;
        }
        if (this.open) this.getItems().forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));
    }

    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == InputConstants.MOUSE_BUTTON_LEFT) this.drag = false;
        if (this.open) this.getItems().forEach(item -> item.mouseReleased(mouseX, mouseY, releaseButton));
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
                && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight() - (this.open ? 2 : 0);
    }

    private float getTotalItemHeight() {
        float total = 0.0f;
        for (Item item : this.getItems()) total += item.getHeight() + 2;
        return total;
    }

    protected void drawString(String text, double x, double y, Color color) {
        drawString(text, x, y, color.getRGB());
    }

    protected void drawString(String text, double x, double y, int color) {
        context.text(mc.font, text, (int) x, (int) y, color);
    }
}
