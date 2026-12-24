package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.items.buttons.ModuleButton;
import me.alpha432.oyvey.features.modules.Module;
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

public class OyVeyGui extends Screen {
    private static OyVeyGui INSTANCE;
    private static Color colorClipboard = null;

    static {
        INSTANCE = new OyVeyGui();
    }

    private Screen lastScreen;
    private final ArrayList<Widget> widgets = new ArrayList<>();

    public OyVeyGui() {
        super(Component.literal("Neptunia"));
        setInstance();
        load();
    }

    public static OyVeyGui getInstance() {
        if (INSTANCE == null) INSTANCE = new OyVeyGui();
        return INSTANCE;
    }

    public static OyVeyGui getClickGui() {
        return getInstance();
    }

    public static void open(Screen previous) {
        OyVeyGui gui = getInstance();
        gui.lastScreen = previous;
        Minecraft.getInstance().gui.setScreen(gui);
    }

    @Override
    public void onClose() {
        Screen previous = this.lastScreen;
        this.lastScreen = null;
        this.minecraft.gui.setScreen(previous);
    }

    private void setInstance() {
        INSTANCE = this;
    }

    private void load() {
        int x = -84;
        for (Module.Category category : OyVey.moduleManager.getCategories()) {
            if (category == Module.Category.HUD || category == Module.Category.CLIENT) continue;
            Widget panel = new Widget(category.getName(), x += 90, 28, true);
            OyVey.moduleManager.stream()
                    .filter(m -> m.getCategory() == category && !m.hidden)
                    .map(ModuleButton::new)
                    .forEach(panel::addButton);
            this.widgets.add(panel);
        }
        this.widgets.forEach(components -> components.getItems().sort(Comparator.comparing(Feature::getName)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (lastScreen != null) {
            lastScreen.extractBackground(context, Integer.MIN_VALUE, Integer.MIN_VALUE, delta);
            lastScreen.extractRenderState(context, Integer.MIN_VALUE, Integer.MIN_VALUE, delta);
            context.nextStratum();
        }

        context.fill(0, 0, context.guiWidth(), context.guiHeight(), new Color(7, 8, 17, 145).getRGB());
        context.fill(0, 0, context.guiWidth(), 22, new Color(10, 11, 23, 210).getRGB());
        context.fill(0, 21, context.guiWidth(), 22, new Color(175, 100, 245, 180).getRGB());
        context.text(this.minecraft.font, "NEPTUNIA", 9, 7, new Color(245, 225, 255).getRGB());
        context.text(this.minecraft.font, "26.3  /  CLICK GUI", 78, 7, new Color(165, 157, 185).getRGB());
        this.widgets.forEach(components -> components.drawScreen(context, mouseX, mouseY, delta));

        String footer = "NEPTUNIA  •  RIGHT SHIFT";
        int footerWidth = this.minecraft.font.width(footer);
        context.text(this.minecraft.font, footer, context.guiWidth() - footerWidth - 8,
                context.guiHeight() - 12, new Color(185, 165, 210, 190).getRGB());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        // Only one text or keybind setting should own keyboard input at a time.
        this.widgets.forEach(Widget::clearInputFocus);
        this.widgets.forEach(components -> components.mouseClicked((int) click.x(), (int) click.y(), click.button()));
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        this.widgets.forEach(components -> components.mouseReleased((int) click.x(), (int) click.y(), click.button()));
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount != 0) {
            for (int i = this.widgets.size() - 1; i >= 0; i--) {
                Widget component = this.widgets.get(i);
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
        this.widgets.forEach(component -> component.onKeyPressed(input.key()));
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        this.widgets.forEach(component -> component.onKeyTyped(input.codepointAsString(), 0));
        return super.charTyped(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        // Neptunia draws its own translucent background.
    }

    public final ArrayList<Widget> getComponents() {
        return this.widgets;
    }

    public int getTextOffset() {
        return -6;
    }

    public static Color getColorClipboard() {
        return colorClipboard;
    }

    public static void setColorClipboard(Color color) {
        colorClipboard = color;
    }
}
