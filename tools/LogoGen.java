import dev.shapescraft.client.IconRasterizer;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.Shape;
import dev.shapescraft.geom.ShapeLibrary;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws the mod logo: three shapes in the shaping table's blueprint style on a sheet of
 * graph paper. Needs the compiled mod classes and the Minecraft jar on the class path, e.g.
 * java -cp "build/classes/java/main;build/moddev/artifacts/minecraft-patched-<version>.jar;..." tools/LogoGen.java
 */
public class LogoGen {
    static final int SIZE = 256;
    static final int PAPER = 0xFFF5F9FF;
    static final int MINOR = 0xFFDCE6F6;
    static final int MAJOR = 0xFFB9CCEC;
    static final int INK = 0xFF1C2E5C;

    public static void main(String[] args) throws Exception {
        BufferedImage im = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        int radius = 30, border = 5;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double d = cornerDistance(x, y, radius);
                if (d > radius) continue;
                int c;
                if (d > radius - border || x < border || y < border || x >= SIZE - border || y >= SIZE - border) c = INK;
                else if ((x - 8) % 32 == 0 || (y - 8) % 32 == 0) c = MAJOR;
                else if ((x - 8) % 8 == 0 || (y - 8) % 8 == 0) c = MINOR;
                else c = PAPER;
                im.setRGB(x, y, c);
            }
        }
        // back row first, so the stairs in front overlap them
        draw(im, ShapeLibrary.CYLINDER, 112, 14, 30);
        draw(im, ShapeLibrary.HEMISPHERE, 112, 130, 34);
        draw(im, ShapeLibrary.STAIRS, 156, 50, 88);
        File out = new File("src/main/resources/shapescraft_logo.png");
        ImageIO.write(im, "png", out);
        System.out.println("wrote " + out);
    }

    static void draw(BufferedImage im, Shape shape, int size, int ox, int oy) {
        int[] px = IconRasterizer.render(shape.mesh(Orientation.DEFAULT), size);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int src = px[y * size + x];
                int a = src >>> 24;
                if (a == 0) continue;
                int tx = ox + x, ty = oy + y;
                if (tx < 0 || ty < 0 || tx >= SIZE || ty >= SIZE) continue;
                im.setRGB(tx, ty, blend(im.getRGB(tx, ty), src, a));
            }
        }
    }

    static int blend(int dst, int src, int a) {
        int r = ((src >> 16 & 255) * a + (dst >> 16 & 255) * (255 - a)) / 255;
        int g = ((src >> 8 & 255) * a + (dst >> 8 & 255) * (255 - a)) / 255;
        int b = ((src & 255) * a + (dst & 255) * (255 - a)) / 255;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Distance from the nearest rounded-corner centre, or 0 away from the corners. */
    static double cornerDistance(int x, int y, int r) {
        double cx = x < r ? r : (x >= SIZE - r ? SIZE - 1 - r : x);
        double cy = y < r ? r : (y >= SIZE - r ? SIZE - 1 - r : y);
        if (cx == x || cy == y) return 0;
        return Math.hypot(x - cx, y - cy);
    }
}
