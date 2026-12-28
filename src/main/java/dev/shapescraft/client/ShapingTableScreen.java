package dev.shapescraft.client;

import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeCategory;
import dev.shapescraft.geom.ShapeLibrary;
import dev.shapescraft.menu.ShapingTableMenu;
import java.util.List;
import java.util.stream.Collectors;
//? if <1.21.3 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.6 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.9 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
*///?} elif <26.1.2 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

/**
 * The shaping table: material and result on the left, a blueprint sheet with every shape in the
 * middle and the list of categories on the right.
 */
public class ShapingTableScreen extends AbstractContainerScreen<ShapingTableMenu> {
    //? if <1.21.11 {
    /*private static final ResourceLocation BACKGROUND = ShapesCraft.id("textures/gui/shaping_table.png");
    *///?} else {
    private static final Identifier BACKGROUND = ShapesCraft.id("textures/gui/shaping_table.png");
    //?}
    private static final int COLS = 6;
    private static final int ROWS = 4;
    private static final int CELL = 22;
    private static final int ICON = 20;
    private static final int GRID_X = 39;
    private static final int GRID_Y = 17;
    private static final int GRID_W = COLS * CELL;
    private static final int GRID_H = ROWS * CELL;
    private static final int SCROLL_X = 175;
    private static final int LIST_X = 191;
    private static final int LIST_W = 72;
    private static final int LIST_ROW = 11;

    // blueprint colours
    private static final int PAPER = 0xFFF5F9FF;
    private static final int GRID_FINE = 0xFFD9E6F8;
    private static final int GRID_CELL = 0xFFAFC9EE;
    private static final int HOVER = 0xFFE0ECFF;
    private static final int SELECTED_FILL = 0xFFCADFFF;
    private static final int SELECTED_FRAME = 0xFF2457C5;
    private static final int LIST_SELECTED = 0xFF7DB4F2;
    private static final int TEXT = 0xFF232A36;

    /** Index into the categories, or -1 for all shapes. */
    private int category = -1;
    private List<Shape> visible = ShapeLibrary.all();
    private int firstRow;
    private float scroll;
    private boolean dragging;

    public ShapingTableScreen(ShapingTableMenu menu, Inventory inventory, Component title) {
        //? if <26.1.2 {
        /*super(menu, inventory, title);
        this.imageWidth = 270;
        this.imageHeight = 214;
        *///?} else {
        super(menu, inventory, title, 270, 214);
        //?}
        this.inventoryLabelX = 55;
        this.inventoryLabelY = 121;
    }

    private static Component categoryLabel(int index) {
        return index < 0 ? Component.translatable("category.shapescraft.all")
                : Component.translatable(ShapeCategory.values()[index].translationKey());
    }

    private void selectCategory(int index) {
        category = index;
        visible = index < 0 ? ShapeLibrary.all()
                : ShapeLibrary.all().stream().filter(s -> s.category() == ShapeCategory.values()[index]).collect(Collectors.toList());
        setScroll(0);
    }

    /** The category row under the mouse (-1 = all), or {@link Integer#MIN_VALUE} for none. */
    private int categoryAt(double mouseX, double mouseY) {
        int x = (int) Math.floor(mouseX - leftPos - LIST_X);
        int y = (int) Math.floor(mouseY - topPos - GRID_Y);
        if (x < 0 || x >= LIST_W || y < 0) return Integer.MIN_VALUE;
        int row = y / LIST_ROW;
        return row <= ShapeCategory.values().length ? row - 1 : Integer.MIN_VALUE;
    }

    private int totalRows() {
        return (visible.size() + COLS - 1) / COLS;
    }

    private int hiddenRows() {
        return Math.max(0, totalRows() - ROWS);
    }

    /** The library index of the shape under the mouse, or -1. */
    private int indexAt(double mouseX, double mouseY) {
        int gx = (int) Math.floor(mouseX - leftPos - GRID_X);
        int gy = (int) Math.floor(mouseY - topPos - GRID_Y);
        if (gx < 0 || gy < 0 || gx >= GRID_W || gy >= GRID_H) return -1;
        int index = (firstRow + gy / CELL) * COLS + gx / CELL;
        return index < visible.size() ? ShapeLibrary.indexOf(visible.get(index)) : -1;
    }

    @Override
    //? if <1.21.1 {
    /*public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    *///?} elif <1.21.3 {
    /*protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    *///?} elif <1.21.6 {
    /*protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(RenderType::guiTextured, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    *///?} elif <26.1.2 {
    /*protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    *///?} elif >=26.4 {
    /*public void extractBackground(GuiGraphicsExtractor g) {
        super.extractBackground(g);
        int mouseX = g.mouseX(), mouseY = g.mouseY();
        g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    *///?} else {
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        super.extractBackground(g, mouseX, mouseY, partial);
        g.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 512, 256);
    //?}

        int hovered = indexAt(mouseX, mouseY);
        int selected = menu.selectedIndex();
        drawSheet(g, hovered, selected);
        drawScrollbar(g);
        drawCategories(g, mouseX, mouseY);

        // name of the shape under the mouse, or else the chosen one
        int shown = hovered >= 0 ? hovered : selected;
        if (shown >= 0 && shown < ShapeLibrary.all().size()) {
            Shape shape = ShapeLibrary.all().get(shown);
            Component name = Component.translatable(shape.translationKey());
            int cx = leftPos + GRID_X + GRID_W / 2;
            //? if <26.1.2 {
            /*g.drawString(font, name, cx - font.width(name) / 2, topPos + GRID_Y + GRID_H + 4, TEXT, false);
            if (shown == selected) {
                Component yield = Component.translatable("gui.shapescraft.yield", shape.yield());
                g.drawString(font, yield, leftPos + 21 - font.width(yield) / 2, topPos + 94, TEXT, false);
            *///?} else {
            g.text(font, name, cx - font.width(name) / 2, topPos + GRID_Y + GRID_H + 4, TEXT, false);
            if (shown == selected) {
                Component yield = Component.translatable("gui.shapescraft.yield", shape.yield());
                g.text(font, yield, leftPos + 21 - font.width(yield) / 2, topPos + 94, TEXT, false);
            //?}
            }
        }
    }

    //? if <26.1.2 {
    /*private void drawSheet(GuiGraphics g, int hovered, int selected) {
    *///?} else {
    private void drawSheet(GuiGraphicsExtractor g, int hovered, int selected) {
    //?}
        int x0 = leftPos + GRID_X, y0 = topPos + GRID_Y;
        frame(g, x0 - 1, y0 - 1, GRID_W + 2, GRID_H + 2);
        g.fill(x0, y0, x0 + GRID_W, y0 + GRID_H, PAPER);
        for (int i = 0; i < GRID_W; i += CELL / 2) g.fill(x0 + i, y0, x0 + i + 1, y0 + GRID_H, i % CELL == 0 ? GRID_CELL : GRID_FINE);
        for (int i = 0; i < GRID_H; i += CELL / 2) g.fill(x0, y0 + i, x0 + GRID_W, y0 + i + 1, i % CELL == 0 ? GRID_CELL : GRID_FINE);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int index = (firstRow + row) * COLS + col;
                if (index >= visible.size()) break;
                int global = ShapeLibrary.indexOf(visible.get(index));
                int x = x0 + col * CELL, y = y0 + row * CELL;
                if (global == selected) {
                    g.fill(x + 1, y + 1, x + CELL, y + CELL, SELECTED_FILL);
                    //? if <1.21.11 {
                    /*outline(g, x + 1, y + 1, CELL - 1, CELL - 1, SELECTED_FRAME);
                    outline(g, x + 2, y + 2, CELL - 3, CELL - 3, SELECTED_FRAME);
                    *///?} elif <26.1.2 {
                    /*g.renderOutline(x + 1, y + 1, CELL - 1, CELL - 1, SELECTED_FRAME);
                    g.renderOutline(x + 2, y + 2, CELL - 3, CELL - 3, SELECTED_FRAME);
                    *///?} else {
                    g.outline(x + 1, y + 1, CELL - 1, CELL - 1, SELECTED_FRAME);
                    g.outline(x + 2, y + 2, CELL - 3, CELL - 3, SELECTED_FRAME);
                    //?}
                } else if (global == hovered) {
                    g.fill(x + 1, y + 1, x + CELL, y + CELL, HOVER);
                }
                BlueprintIcons.draw(g, global, x + 1 + (CELL - 1 - ICON) / 2, y + 1 + (CELL - 1 - ICON) / 2, ICON);
            }
        }
    }

    //? if <26.1.2 {
    /*private void drawScrollbar(GuiGraphics g) {
    *///?} else {
    private void drawScrollbar(GuiGraphicsExtractor g) {
    //?}
        int sx = leftPos + SCROLL_X, sy = topPos + GRID_Y;
        frame(g, sx - 1, sy - 1, 14, GRID_H + 2);
        g.fill(sx, sy, sx + 12, sy + GRID_H, 0xFF8B8B8B);
        int knobY = sy + (int) ((GRID_H - 15) * scroll);
        boolean active = hiddenRows() > 0;
        g.fill(sx, knobY, sx + 12, knobY + 15, 0xFF555555);
        g.fill(sx, knobY, sx + 11, knobY + 14, 0xFFFFFFFF);
        g.fill(sx + 1, knobY + 1, sx + 11, knobY + 14, active ? 0xFFC6C6C6 : 0xFF9A9A9A);
    }

    //? if <26.1.2 {
    /*private void drawCategories(GuiGraphics g, int mouseX, int mouseY) {
    *///?} else {
    private void drawCategories(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    //?}
        int x0 = leftPos + LIST_X, y0 = topPos + GRID_Y;
        frame(g, x0 - 1, y0 - 1, LIST_W + 2, GRID_H + 2);
        g.fill(x0, y0, x0 + LIST_W, y0 + GRID_H, PAPER);
        int hover = categoryAt(mouseX, mouseY);
        for (int i = -1; i < ShapeCategory.values().length; i++) {
            int y = y0 + (i + 1) * LIST_ROW;
            if (i == category) {
                g.fill(x0, y, x0 + LIST_W, y + LIST_ROW, LIST_SELECTED);
            } else if (i == hover) {
                g.fill(x0, y, x0 + LIST_W, y + LIST_ROW, HOVER);
            }
            //? if <26.1.2 {
            /*g.drawString(font, categoryLabel(i), x0 + 3, y + 2, TEXT, false);
            *///?} else {
            g.text(font, categoryLabel(i), x0 + 3, y + 2, TEXT, false);
            //?}
        }
    }

    //? if <1.21.11 {
    /*/^* A one pixel wide rectangle outline. ^/
    private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /^* A sunken vanilla-style frame around an area. ^/
    private static void frame(GuiGraphics g, int x, int y, int w, int h) {
    *///?} elif <26.1.2 {
    /*/^* A sunken vanilla-style frame around an area. ^/
    private static void frame(GuiGraphics g, int x, int y, int w, int h) {
    *///?} else {
    /** A sunken vanilla-style frame around an area. */
    private static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
    //?}
        g.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        g.fill(x, y, x + w - 1, y + h - 1, 0xFF373737);
    }

    @Override
    //? if <26.1.2 {
    /*protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        super.renderTooltip(g, mouseX, mouseY);
    *///?} elif >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        int mouseX = g.mouseX(), mouseY = g.mouseY();
    *///?} else {
    protected void extractTooltip(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        super.extractTooltip(g, mouseX, mouseY);
    //?}
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            Shape shape = ShapeLibrary.all().get(index);
            //? if <1.21.6 {
            /*g.renderTooltip(font, Component.translatable("gui.shapescraft.shape_tooltip",
            *///?} else {
            g.setTooltipForNextFrame(font, Component.translatable("gui.shapescraft.shape_tooltip",
            //?}
                    Component.translatable(shape.translationKey()), shape.yield()), mouseX, mouseY);
        }
    }

    @Override
    //? if <1.21.9 {
    /*public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = categoryAt(mouseX, mouseY);
    *///?} else {
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int row = categoryAt(event.x(), event.y());
    //?}
        if (row != Integer.MIN_VALUE) {
            if (row != category) {
                selectCategory(row);
                //? if <26.4 {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                //?} else {
                /*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                *///?}
            }
            return true;
        }
        //? if <1.21.9 {
        /*int index = indexAt(mouseX, mouseY);
        *///?} else {
        int index = indexAt(event.x(), event.y());
        //?}
        if (index >= 0 && menu.clickMenuButton(minecraft.player, index)) {
            //? if <26.4 {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
            //?} else {
            /*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE));
            *///?}
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
            return true;
        }
        //? if <1.21.9 {
        /*double sx = mouseX - leftPos - SCROLL_X;
        double sy = mouseY - topPos - GRID_Y;
        if (sx >= 0 && sx < 12 && sy >= 0 && sy < GRID_H) {
            dragging = true;
            dragTo(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
        *///?} else {
        double sx = event.x() - leftPos - SCROLL_X;
        double sy = event.y() - topPos - GRID_Y;
        if (sx >= 0 && sx < 12 && sy >= 0 && sy < GRID_H) {
            dragging = true;
            dragTo(event.y());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
        //?}
    }

    @Override
    //? if <1.21.9 {
    /*public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging && hiddenRows() > 0) {
            dragTo(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    *///?} else {
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging && hiddenRows() > 0) {
            dragTo(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    //?}
    }

    private void dragTo(double mouseY) {
        float top = topPos + GRID_Y + 7.5f;
        setScroll(((float) mouseY - top) / (GRID_H - 15f));
    }

    private void setScroll(float value) {
        scroll = Math.max(0f, Math.min(1f, value));
        firstRow = Math.round(scroll * hiddenRows());
    }

    @Override
    //? if <1.21.9 {
    /*public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    *///?} else {
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    //?}
    }

    @Override
    //? if <1.21.1 {
    /*public boolean mouseScrolled(double x, double y, double scrollY) {
    *///?} else {
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
    //?}
        if (hiddenRows() > 0) {
            setScroll(scroll - (float) scrollY / hiddenRows());
            return true;
        }
        //? if <1.21.1 {
        /*return super.mouseScrolled(x, y, scrollY);
        *///?} else {
        return super.mouseScrolled(x, y, scrollX, scrollY);
        //?}
    }
}
