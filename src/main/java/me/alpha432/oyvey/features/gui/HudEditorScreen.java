package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.items.buttons.ModuleButton;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.modules.client.HudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

public class HudEditorScreen extends Screen {
    private static final int GRID_SIZE = 16;
    private static HudEditorScreen INSTANCE;

    private final ArrayList<Widget> components = new ArrayList<>();
    public HudModule currentDragging;
    public boolean anyHover;
    private Screen lastScreen;

    private HudEditorScreen() {
        super(Component.literal("Neptunia HUD Editor"));
        load();
    }

    public static void open(Screen previous) {
        HudEditorScreen screen = getInstance();
        screen.lastScreen = previous;
        Minecraft.getInstance().gui.setScreen(screen);
    }

    @Override
    public void onClose() {
        Screen previous = this.lastScreen;
        this.lastScreen = null;
        OyVey.configManager.save();
        this.minecraft.gui.setScreen(previous);
    }

    private void load() {
        Widget hud = new Widget("Hud Elements", 12, 34, true);
        OyVey.moduleManager.stream()
                .filter(module -> module.getCategory() == Module.Category.HUD && !module.hidden)
                .map(ModuleButton::new)
                .forEach(hud::addButton);
        this.components.clear();
        this.components.add(hud);
        this.components.forEach(component ->
                component.getItems().sort(Comparator.comparing(Feature::getName)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        anyHover = false;

        int width = context.guiWidth();
        int height = context.guiHeight();
        for (int x = 0; x < width; x += GRID_SIZE) {
            context.fill(x, 24, x + 1, height, 0x263D4260);
        }
        for (int y = 24; y < height; y += GRID_SIZE) {
            context.fill(0, y, width, y + 1, 0x263D4260);
        }

        context.fill(0, 0, width, 23, 0xD90A0C18);
        context.fill(0, 22, width, 23, 0xB66F4CCB);
        context.text(this.minecraft.font, "NEPTUNIA  /  HUD EDITOR", 9, 7,
                new Color(245, 225, 255).getRGB());
        String help = "DRAG TO MOVE  •  SNAP: 16 PX  •  ESC TO SAVE & CLOSE";
        int helpWidth = this.minecraft.font.width(help);
        context.text(this.minecraft.font, help,
                Math.max(9, width - helpWidth - 10), 7, new Color(185, 170, 205).getRGB());

        this.components.forEach(component -> component.drawScreen(context, mouseX, mouseY, delta));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        this.components.forEach(component ->
                component.mouseClicked((int) click.x(), (int) click.y(), click.button()));
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        this.components.forEach(component ->
                component.mouseReleased((int) click.x(), (int) click.y(), click.button()));
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount != 0) {
            for (int i = this.components.size() - 1; i >= 0; i--) {
                Widget component = this.components.get(i);
                if (component.isMouseOverPanel((int) mouseX, (int) mouseY)) {
                    component.scrollPanel(verticalAmount < 0 ? 10 : -10);
                    return true;
                }
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        this.components.forEach(component -> component.onKeyPressed(input.key()));
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        this.components.forEach(component -> component.onKeyTyped(input.codepointAsString(), 0));
        return super.charTyped(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        // The live world remains visible behind the HUD editor.
    }

    public ArrayList<Widget> getComponents() {
        return components;
    }

    public static HudEditorScreen getInstance() {
        if (INSTANCE == null) INSTANCE = new HudEditorScreen();
        return INSTANCE;
    }
}