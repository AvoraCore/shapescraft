package dev.shapescraft.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.shapescraft.ShapesCraft;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import java.util.List;
import net.minecraft.client.Minecraft;
//? if <1.21.3 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.6 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
*///?} elif <1.21.11 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
*///?} elif <26.1.2 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
*///?} elif >=26.4 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
//?}

/**
 * All shape pictures for the shaping table, drawn once into one texture. The pictures are
 * rendered at the screen's real pixel size, so they stay sharp at every GUI scale.
 */
final class BlueprintIcons {
    //? if <1.21.11 {
    /*private static final ResourceLocation ID = ShapesCraft.id("dynamic/blueprint_icons");
    *///?} else {
    private static final Identifier ID = ShapesCraft.id("dynamic/blueprint_icons");
    //?}
    private static final int COLS = 16;

    private static int pixels = -1;
    private static int texWidth;
    private static int texHeight;

    private BlueprintIcons() {
    }

    /** Draws the picture of the shape with the given library index into a square of {@code size} GUI pixels. */
    //? if <1.21.6 {
    /*static void draw(GuiGraphics g, int shapeIndex, int x, int y, int size) {
        Minecraft mc = Minecraft.getInstance();
        int wanted = size * Math.max(1, (int) mc.getWindow().getGuiScale());
    *///?} elif <26.1.2 {
    /*static void draw(GuiGraphics g, int shapeIndex, int x, int y, int size) {
        Minecraft mc = Minecraft.getInstance();
        int wanted = size * Math.max(1, mc.getWindow().getGuiScale());
    *///?} else {
    static void draw(GuiGraphicsExtractor g, int shapeIndex, int x, int y, int size) {
        Minecraft mc = Minecraft.getInstance();
        int wanted = size * Math.max(1, mc.getWindow().getGuiScale());
    //?}
        if (wanted != pixels) build(mc, wanted);
        int u = (shapeIndex % COLS) * pixels;
        int v = (shapeIndex / COLS) * pixels;
        //? if <1.21.3 {
        /*g.blit(ID, x, y, size, size, u, v, pixels, pixels, texWidth, texHeight);
        *///?} elif <1.21.6 {
        /*g.blit(RenderType::guiTextured, ID, x, y, u, v, size, size, pixels, pixels, texWidth, texHeight);
        *///?} else {
        g.blit(RenderPipelines.GUI_TEXTURED, ID, x, y, u, v, size, size, pixels, pixels, texWidth, texHeight);
        //?}
    }

    //? if >=26.4 {
    /*private static TextureResources texture;

    *///?}
    private static void build(Minecraft mc, int px) {
        List<Shape> shapes = ShapeLibrary.all();
        int rows = (shapes.size() + COLS - 1) / COLS;
        NativeImage image = new NativeImage(COLS * px, rows * px, true);
        for (int i = 0; i < shapes.size(); i++) {
            int[] argb = IconRasterizer.render(shapes.get(i).mesh(Orientation.DEFAULT), px);
            int ox = (i % COLS) * px, oy = (i / COLS) * px;
            for (int y = 0; y < px; y++) {
                for (int x = 0; x < px; x++) {
                    //? if <1.21.3 {
                    /*image.setPixelRGBA(ox + x, oy + y, abgr(argb[y * px + x]));
                    *///?} else {
                    image.setPixel(ox + x, oy + y, argb[y * px + x]);
                    //?}
                }
            }
        }
        // replacing the texture under the same id closes the old one (26.4: we own it and close it ourselves)
        //? if <1.21.5 {
        /*mc.getTextureManager().register(ID, new DynamicTexture(image));
        *///?} elif >=26.4 {
        /*TextureResources old = texture;
        try (image) {
            texture = TextureResources.from2dImage(() -> "shapescraft blueprint icons", image);
        }
        mc.getTextureManager().registerProvider(ID, new ExternalTextureProvider(texture));
        if (old != null) old.close();
        *///?} else {
        mc.getTextureManager().register(ID, new DynamicTexture(() -> "shapescraft blueprint icons", image));
        //?}
        pixels = px;
        texWidth = COLS * px;
        texHeight = rows * px;
    }
//? if <1.21.3 {
/*
    private static int abgr(int argb) {
        return argb & 0xFF00FF00 | (argb >> 16) & 0xFF | (argb & 0xFF) << 16;
    }
*///?} else {
//?}
}
