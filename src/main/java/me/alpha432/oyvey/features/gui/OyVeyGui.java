package me.alpha432.oyvey.features.gui;

import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.Feature;
import me.alpha432.oyvey.features.gui.items.Item;
import me.alpha432.oyvey.features.gui.items.buttons.ModuleButton;
import me.alpha432.oyvey.features.modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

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
    private String search = "";
    private boolean searchFocused;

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
        this.minecraft.onTextInputFocusChange(this, false);
        this.minecraft.gui.setScreen(previous);
    }

    private void setInstance() {
        INSTANCE = this;
    }

    private void load() {
        int count = 0;
        for (Module.Category category : OyVey.moduleManager.getCategories()) {
            if (category == Module.Category.HUD) continue;
            Widget panel = new Widget(category.getName(), 0, 38, true);
            panel.setWidth(132);
            OyVey.moduleManager.stream()
                    .filter(m -> m.getCategory() == category && !m.hidden)
                    .map(ModuleButton::new)
                    .forEach(panel::addButton);
            this.widgets.add(panel);
            count++;
        }
        this.widgets.forEach(panel -> panel.getItems().sort(Comparator.comparing(Feature::getName)));
        layoutPanels();
        applySearch();
    }

    private void layoutPanels() {
        int width = 132;
        int gap = 8;
        int total = this.widgets.size() * width + Math.max(0, this.widgets.size() - 1) * gap;
        int start = Math.max(12, (this.width - total) / 2);
        for (int i = 0; i < this.widgets.size(); i++) {
            Widget panel = this.widgets.get(i);
            panel.setX(start + i * (width + gap));
            panel.setY(Math.max(38, Math.min(panel.getY(), this.height - 80)));
            panel.setWidth(width);
        }
    }

    private int getSearchWidth() {
        return Math.max(96, Math.min(170, this.width - 190));
    }

    private int getSearchX() {
        return this.width - getSearchWidth() - 14;
    }

    private void applySearch() {
        String query = this.search.toLowerCase(java.util.Locale.ROOT);
        for (Widget panel : this.widgets) {
            for (Item item : panel.getItems()) {
                item.setHidden(!query.isEmpty() && !item.getName().toLowerCase(java.util.Locale.ROOT).contains(query));
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (lastScreen != null) {
            lastScreen.extractBackground(context, Integer.MIN_VALUE, Integer.MIN_VALUE, delta);
            lastScreen.extractRenderState(context, Integer.MIN_VALUE, Integer.MIN_VALUE, delta);
            context.nextStratum();
        }

        context.fill(0, 0, context.guiWidth(), context.guiHeight(), new Color(8, 10, 16, 205).getRGB());
        context.fill(0, 0, context.guiWidth(), 32, new Color(15, 18, 27, 245).getRGB());
        context.fill(0, 31, context.guiWidth(), 32, new Color(72, 105, 190, 210).getRGB());
        context.text(this.font, "NEPTUNIA", 16, 11, 0xFFF2F5FF, false);
        if (this.width >= 360) {
            context.text(this.font, "CLIENT  /  MODULES", 91, 11, 0xFF8994AA, false);
        }

        int searchWidth = getSearchWidth();
        int searchX = getSearchX();
        context.fill(searchX, 7, searchX + searchWidth, 25, new Color(31, 36, 49, 255).getRGB());
        context.fill(searchX, 7, searchX + searchWidth, 8, this.searchFocused ? 0xFF5879D0 : 0xFF3A465B);
        String searchText = this.search.isEmpty() ? "Search modules..." : this.search;
        int clearSpace = this.search.isEmpty() ? 0 : 20;
        context.enableScissor(searchX + 6, 8, searchX + searchWidth - clearSpace, 24);
        context.text(this.font, searchText, searchX + 7, 12,
                this.search.isEmpty() ? 0xFF7F899D : 0xFFE8EDFA, false);
        if (this.searchFocused) {
            int caretX = searchX + 7 + this.font.width(searchText);
            if (this.search.isEmpty() || caretX < searchX + searchWidth - clearSpace - 2) {
                context.fill(caretX, 11, caretX + 1, 21, 0xFF9DB8FF);
            }
        }
        context.disableScissor();
        if (!this.search.isEmpty()) {
            context.text(this.font, "×", searchX + searchWidth - 15, 11, 0xFF9AAAC0, false);
        }
        context.text(this.font, "RIGHT SHIFT  •  CLOSE", 16, context.guiHeight() - 14, 0xFF737E92, false);

        this.widgets.forEach(panel -> panel.drawScreen(context, mouseX, mouseY, delta));
        boolean hasVisibleModules = this.widgets.stream()
                .flatMap(panel -> panel.getItems().stream())
                .anyMatch(item -> !item.isHidden());
        if (!this.search.isEmpty() && !hasVisibleModules) {
            String message = "NO MODULES FOUND";
            context.text(this.font, message,
                    (context.guiWidth() - this.font.width(message)) / 2,
                    context.guiHeight() / 2, 0xFF8994AA, false);
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        layoutPanels();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        int searchX = getSearchX();
        int searchWidth = getSearchWidth();
        boolean inSearch = click.x() >= searchX && click.x() <= searchX + searchWidth && click.y() >= 7 && click.y() <= 25;
        boolean clearSearch = inSearch && click.x() >= searchX + searchWidth - 23;
        this.searchFocused = click.button() == InputConstants.MOUSE_BUTTON_LEFT && inSearch;
        this.minecraft.onTextInputFocusChange(this, this.searchFocused);
        if (click.button() == 1 && clearSearch && !this.search.isEmpty()) {
            this.search = "";
            applySearch();
        }
        this.widgets.forEach(panel -> panel.mouseClicked((int) click.x(), (int) click.y(), click.button()));
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        this.widgets.forEach(panel -> panel.mouseReleased((int) click.x(), (int) click.y(), click.button()));
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount != 0) {
            int amount = verticalAmount < 0 ? 12 : -12;
            boolean overPanel = false;
            for (Widget panel : this.widgets) {
                if (panel.isOpen()
                        && mouseX >= panel.getX() && mouseX <= panel.getX() + panel.getWidth()
                        && mouseY >= panel.getY() + panel.getHeight() && mouseY <= this.height) {
                    panel.scrollBy(amount);
                    overPanel = true;
                }
            }
            if (overPanel) return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (this.searchFocused && input.key() == InputConstants.KEY_ESCAPE) {
            this.searchFocused = false;
            this.minecraft.onTextInputFocusChange(this, false);
            return super.keyPressed(input);
        }
        if (this.searchFocused) {
            if (input.input() == InputConstants.KEY_BACKSPACE && !this.search.isEmpty()) {
                this.search = this.search.substring(0, this.search.length() - 1);
                applySearch();
            }
            return true;
        }
        this.widgets.forEach(panel -> panel.onKeyPressed(input.input()));
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        String typed = input.codepointAsString();
        if (this.searchFocused) {
            if (!typed.isEmpty() && typed.chars().noneMatch(Character::isISOControl)) {
                this.search += typed;
                applySearch();
            }
            return true;
        }
        this.widgets.forEach(panel -> panel.onKeyTyped(typed, input.modifiers()));
        return super.charTyped(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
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
