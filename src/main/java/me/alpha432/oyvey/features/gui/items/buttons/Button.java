package me.alpha432.oyvey.features.gui.items.buttons;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.gui.OyVeyGui;
import me.alpha432.oyvey.features.gui.Widget;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.util.render.RenderUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class Button
        extends Item {
    private boolean state;

    public Button(String name) {
        super(name);
        this.height = 15;
    }

    @Override
    public void drawScreen(GuiGraphicsExtractor context, int mouseX, int mouseY, float partialTicks) {
        boolean hovered = this.isHovering(mouseX, mouseY);
        int accent = ClickGuiModule.getInstance().rainbow.getValue()
                ? me.alpha432.oyvey.util.ColorUtil.rainbow(ClickGuiModule.getInstance().rainbowHue.getValue()).getRGB()
                : ClickGuiModule.getInstance().topColor.getValue().getRGB();
        int background = hovered ? 0xFF29384C : 0xFF182231;
        context.fill((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), background);
        if (this.getState()) {
            context.fill((int) this.x, (int) this.y, (int) this.x + 2, (int) (this.y + this.height), accent);
        }
        text(context, this.getName(), this.x + 7.0f, this.y + 3.0f,
                this.getState() ? 0xFFFFFFFF : (hovered ? 0xFFD8E3F1 : 0xFF91A0B4));
        int dot = this.getState() ? accent : 0xFF526176;
        context.fill((int) (this.x + this.width - 9), (int) (this.y + 5),
                (int) (this.x + this.width - 5), (int) (this.y + 9), dot);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.isHovering(mouseX, mouseY)) {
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
            if (!widget.drag) continue;
            return false;
        }
        return (float) mouseX >= this.getX() && (float) mouseX <= this.getX() + (float) this.getWidth() && (float) mouseY >= this.getY() && (float) mouseY < this.getY() + (float) this.height;
    }
}