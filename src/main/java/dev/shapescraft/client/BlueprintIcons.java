package dev.shapescraft.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * All shape pictures for the shaping table, drawn once into one texture. The pictures are
 * rendered at the screen's real pixel size, so they stay sharp at every GUI scale.
 */
final class BlueprintIcons {
    private static final ResourceLocation ID = ShapesCraft.id("dynamic/blueprint_icons");
    private static final int COLS = 16;

    private static int pixels = -1;
    private static int texWidth;
    private static int texHeight;

    private BlueprintIcons() {
    }

    /** Draws the picture of the shape with the given library index into a square of {@code size} GUI pixels. */
    static void draw(GuiGraphics g, int shapeIndex, int x, int y, int size) {
        Minecraft mc = Minecraft.getInstance();
        int wanted = size * Math.max(1, (int) mc.getWindow().getGuiScale());
        if (wanted != pixels) build(mc, wanted);
        int u = (shapeIndex % COLS) * pixels;
        int v = (shapeIndex / COLS) * pixels;
        g.blit(ID, x, y, size, size, u, v, pixels, pixels, texWidth, texHeight);
    }

    private static void build(Minecraft mc, int px) {
        List<Shape> shapes = ShapeLibrary.all();
        int rows = (shapes.size() + COLS - 1) / COLS;
        NativeImage image = new NativeImage(COLS * px, rows * px, true);
        for (int i = 0; i < shapes.size(); i++) {
            int[] argb = IconRasterizer.render(shapes.get(i).mesh(Orientation.DEFAULT), px);
            int ox = (i % COLS) * px, oy = (i / COLS) * px;
            for (int y = 0; y < px; y++) {
                for (int x = 0; x < px; x++) {
                    image.setPixelRGBA(ox + x, oy + y, abgr(argb[y * px + x]));
                }
            }
        }
        // replacing the texture under the same id closes the old one
        mc.getTextureManager().register(ID, new DynamicTexture(image));
        pixels = px;
        texWidth = COLS * px;
        texHeight = rows * px;
    }

    private static int abgr(int argb) {
        return argb & 0xFF00FF00 | (argb >> 16) & 0xFF | (argb & 0xFF) << 16;
    }
}
