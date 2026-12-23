package me.alpha432.oyvey.features.gui.items.buttons;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.awt.Color;

public class Button extends Item {
    private boolean state;

    public Button(String name) {
        super(name);
        this.height = 15;
    }

    @Override
    public void drawScreen(GuiGraphicsExtractor context, int mouseX, int mouseY, float partialTicks) {
        boolean enabled = this.getState();
        boolean hovered = this.isHovering(mouseX, mouseY);
        int background = hovered ? 0xAA373047 : 0x55302D3C;
        context.fill((int) this.x, (int) this.y, (int) (this.x + this.width),
                (int) (this.y + this.height - 1), background);

        if (enabled) {
            Color accent = ClickGuiModule.getInstance().rainbow.getValue()
                    ? me.alpha432.oyvey.util.ColorUtil.rainbow(ClickGuiModule.getInstance().rainbowHue.getValue())
                    : ClickGuiModule.getInstance().color.getValue();
            context.fill((int) this.x, (int) this.y + 1, (int) this.x + 2,
                    (int) (this.y + this.height - 2), accent.getRGB());
            context.fill((int) (this.x + this.width - 7), (int) this.y + 5,
                    (int) (this.x + this.width - 3), (int) this.y + 9, accent.getRGB());
        } else {
            context.fill((int) (this.x + this.width - 7), (int) this.y + 5,
                    (int) (this.x + this.width - 3), (int) this.y + 9, 0x887E788B);
        }

        drawString(context, this.getName(), this.x + 6.0f,
                this.y + 3.0f, enabled ? 0xFFF7EFFF : (hovered ? 0xFFE1DCE8 : 0xFFAAA5B2));
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == InputConstants.MOUSE_BUTTON_LEFT && this.isHovering(mouseX, mouseY)) {
            this.onMouseClick();
        }
    }

    public void onMouseClick() {
        this.state = !this.state;
        this.toggle();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
    }

    public void toggle() {
    }

    public boolean getState() {
        return this.state;
    }

    @Override
    public int getHeight() {
        return 14;
    }

    public boolean isHovering(int mouseX, int mouseY) {
        for (Widget widget : OyVeyGui.getClickGui().getComponents()) {
            if (widget.drag) return false;
        }
        return (float) mouseX >= this.getX() && (float) mouseX <= this.getX() + (float) this.getWidth()
                && (float) mouseY >= this.getY() && (float) mouseY < this.getY() + (float) this.height;
    }
}
