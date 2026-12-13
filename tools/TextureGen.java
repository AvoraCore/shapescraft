import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Generates the ShapesCraft textures. Run from the repository root:
 * <pre>java tools/TextureGen.java</pre>
 */
public class TextureGen {
    static final String OUT = "src/main/resources/assets/shapescraft/textures/";

    // palette
    static final int WOOD_DARK = 0xFF5A3D22;
    static final int WOOD_MID = 0xFF7E5732;
    static final int WOOD_LIGHT = 0xFF9C7144;
    static final int WOOD_HI = 0xFFB98A55;
    static final int SLATE = 0xFF4E5A63;
    static final int SLATE_HI = 0xFF71808A;
    static final int STEEL = 0xFFB5BCC2;
    static final int STEEL_DARK = 0xFF6F777D;
    static final int STEEL_HI = 0xFFE4E9EC;
    static final int BRASS = 0xFFC9A13B;
    static final int BRASS_DARK = 0xFF8A6A1E;
    static final int BRASS_HI = 0xFFF0D27A;
    static final int CHALK = 0xFFE8E2D0;
    static final int OUTLINE = 0xFF2B1D10;

    public static void main(String[] args) throws Exception {
        write("block/shaping_table_top.png", tableTop());
        write("block/shaping_table_side.png", tableEdge());
        write("block/shaping_table_steel.png", steel());
        write("block/shaping_table_tablet.png", tablet());
        write("block/shaping_table_saw.png", sawBlade());
        write("block/shaping_table_bottom.png", oakUnderside());
        write("item/turning_key.png", turningKey());
        write("item/pattern_copier.png", patternCopier());
        write("gui/shaping_table.png", gui());
    }

    static void write(String name, BufferedImage img) throws Exception {
        File f = new File(OUT + name);
        f.getParentFile().mkdirs();
        ImageIO.write(img, "png", f);
        System.out.println("wrote " + f);
    }

    static BufferedImage img(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    static int shade(int argb, int delta) {
        int r = clamp(((argb >> 16) & 255) + delta);
        int g = clamp(((argb >> 8) & 255) + delta);
        int b = clamp((argb & 255) + delta);
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    /** Horizontal boards with grain noise. */
    static BufferedImage planks(Random rnd) {
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            int board = y / 4;
            int offset = (board % 2) * 7;
            for (int x = 0; x < 16; x++) {
                int c = (y % 4 == 3) ? WOOD_DARK : WOOD_MID;
                if (y % 4 == 0) c = WOOD_LIGHT;
                if (((x + offset) % 16) == 0 && y % 4 != 3) c = WOOD_DARK;
                c = shade(c, rnd.nextInt(9) - 4);
                im.setRGB(x, y, c);
            }
        }
        return im;
    }

    static final int OAK_HI = 0xFFE4C89A;
    static final int OAK_LIGHT = 0xFFD3B07C;
    static final int OAK_MID = 0xFFBF9862;
    static final int OAK_DARK = 0xFF9C7646;
    static final int MAT = 0xFF2E373D;
    static final int MAT_LINE = 0xFF425058;
    static final int ACCENT = 0xFF4FC6D6;
    static final int IRON = 0xFF2A2D31;
    static final int IRON_HI = 0xFF41464C;
    static final int IRON_DARK = 0xFF18191B;

    /** Light oak with long, straight grain along x. */
    static int oak(Random rnd, int x, int y) {
        int c = (y * 5 + x / 6) % 9 == 0 ? OAK_MID : OAK_LIGHT;
        if ((y * 7 + 3) % 11 == 0 && x % 5 != 0) c = shade(OAK_LIGHT, -10);
        return shade(c, rnd.nextInt(5) - 2);
    }

    /**
     * Table top seen from above: a light oak frame around an inlaid charcoal cutting mat with a
     * fine grid, a cyan measuring edge and the slot the saw blade comes up through.
     */
    static BufferedImage tableTop() {
        Random rnd = new Random(11);
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean mat = x >= 2 && x <= 13 && y >= 2 && y <= 13;
                int c = mat ? ((x - 2) % 4 == 3 || (y - 2) % 4 == 3 ? MAT_LINE : MAT) : oak(rnd, x, y);
                if (mat) c = shade(c, rnd.nextInt(3) - 1);
                // a thin shadow line where the mat sits in the wood
                if (!mat && (x == 1 || y == 1) && x >= 1 && y >= 1 && x <= 14 && y <= 14) c = shade(OAK_DARK, -6);
                im.setRGB(x, y, c);
            }
        }
        for (int x = 2; x <= 13; x++) im.setRGB(x, 13, x % 2 == 0 ? ACCENT : shade(ACCENT, -40));
        for (int y = 2; y <= 13; y++) im.setRGB(2, y, y % 2 == 1 ? ACCENT : shade(ACCENT, -40));
        // blade slot at x = 12, z = 4..11
        for (int y = 4; y < 12; y++) {
            im.setRGB(12, y, 0xFF111315);
            im.setRGB(11, y, shade(MAT, -8));
        }
        return im;
    }

    /** Edge of the oak top and shelf: grain along x with a light bevel on top and a dark line below. */
    static BufferedImage tableEdge() {
        Random rnd = new Random(17);
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = y % 2 == 0 ? OAK_HI : oak(rnd, x, y);
                if (y % 2 == 1 && rnd.nextInt(6) == 0) c = OAK_MID;
                im.setRGB(x, y, shade(c, rnd.nextInt(5) - 2));
            }
        }
        return im;
    }

    /** Matt black powder-coated steel with a faint sheen. */
    static BufferedImage steel() {
        Random rnd = new Random(23);
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = (x + y) % 16 == 0 ? IRON_HI : IRON;
                if (x == 15 || y == 15) c = IRON_DARK;
                im.setRGB(x, y, shade(c, rnd.nextInt(5) - 2));
            }
        }
        return im;
    }

    /** Underside of the oak boards, a little darker than the top. */
    static BufferedImage oakUnderside() {
        Random rnd = new Random(7);
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int c = y % 8 == 7 ? OAK_DARK : shade(oak(rnd, x, y), -14);
                im.setRGB(x, y, c);
            }
        }
        return im;
    }

    /** A drawing tablet: a thin black bezel around a blue screen showing a wedge being drawn. */
    static BufferedImage tablet() {
        Random rnd = new Random(29);
        BufferedImage im = img(16, 16);
        int screen = 0xFF1F4E86, grid = 0xFF2E64A3, ink = 0xFFE6F2FF;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean bezel = x < 1 || y < 1 || x > 14 || y > 14;
                int c = bezel ? IRON : (x % 3 == 0 || y % 3 == 0 ? grid : screen);
                if (!bezel) c = shade(c, rnd.nextInt(3) - 1);
                im.setRGB(x, y, c);
            }
        }
        // a wedge in side view: base, back and the sloping face
        for (int i = 0; i <= 8; i++) {
            im.setRGB(3 + i, 12, ink);
            im.setRGB(11, 4 + i, ink);
            im.setRGB(3 + i, 12 - i, ink);
        }
        for (int x = 3; x <= 12; x += 3) im.setRGB(x, 13, ACCENT);
        im.setRGB(13, 2, ACCENT);
        return im;
    }

    /** A round saw blade with teeth and a brass hub; transparent around it. */
    static BufferedImage sawBlade() {
        BufferedImage im = img(16, 16);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double dx = x - 7.5, dy = y - 7.5, r = Math.sqrt(dx * dx + dy * dy);
                double a = Math.atan2(dy, dx);
                int c = 0;
                if (r < 1.6) c = BRASS;
                else if (r < 2.3) c = BRASS_DARK;
                else if (r < 6.3) c = (r > 4.2 && r < 5.0) ? STEEL_HI : (dx + dy < 0 ? STEEL : shade(STEEL, -14));
                else if (r < 7.6 && ((int) Math.floor((a + Math.PI) / (2 * Math.PI) * 18) % 2 == 0)) c = STEEL_DARK;
                im.setRGB(x, y, c);
            }
        }
        return im;
    }

    /** A brass T-handle key with a square steel bit. */
    static BufferedImage turningKey() {
        BufferedImage im = img(16, 16);
        int[][] handle = {{2, 3}, {3, 2}, {4, 2}, {5, 3}, {3, 4}, {2, 5}, {4, 4}, {5, 5}, {4, 6}, {3, 6}, {6, 4}, {2, 4}, {5, 4}, {3, 3}, {4, 3}, {3, 5}, {4, 5}};
        for (int[] p : handle) im.setRGB(p[0], p[1], BRASS);
        im.setRGB(3, 3, BRASS_HI);
        im.setRGB(4, 3, BRASS_HI);
        im.setRGB(3, 4, 0x00000000); // ring hole
        im.setRGB(4, 4, 0x00000000);
        im.setRGB(5, 5, BRASS_DARK);
        im.setRGB(4, 6, BRASS_DARK);
        // shaft
        for (int i = 0; i < 6; i++) {
            im.setRGB(6 + i, 6 + i, STEEL);
            im.setRGB(7 + i, 6 + i, STEEL_DARK);
            im.setRGB(6 + i, 5 + i, STEEL_HI);
        }
        // square bit
        for (int y = 11; y < 14; y++) for (int x = 11; x < 14; x++) im.setRGB(x, y, STEEL_DARK);
        im.setRGB(11, 11, STEEL_HI);
        im.setRGB(12, 11, STEEL);
        return im;
    }

    /** A small slate tablet with a chalk shape and a brass clip. */
    static BufferedImage patternCopier() {
        BufferedImage im = img(16, 16);
        for (int y = 3; y < 15; y++) for (int x = 3; x < 13; x++) im.setRGB(x, y, (x == 3 || y == 14) ? 0xFF323A40 : SLATE);
        for (int y = 3; y < 15; y++) im.setRGB(12, y, 0xFF323A40);
        for (int x = 5; x < 11; x++) { im.setRGB(x, 2, BRASS); im.setRGB(x, 3, BRASS_DARK); }
        im.setRGB(6, 2, BRASS_HI);
        for (int i = 0; i < 5; i++) { im.setRGB(5 + i, 12, CHALK); im.setRGB(5, 7 + i, CHALK); im.setRGB(5 + i, 12 - i, CHALK); }
        return im;
    }

    /** Vanilla-style panel: 270x214 with material slot, result slot and inventory; the shape sheet is drawn in code. */
    static BufferedImage gui() {
        int w = 270, h = 214;
        BufferedImage im = img(512, 256);
        int bg = 0xFFC6C6C6;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) im.setRGB(x, y, bg);
        // outer border with rounded corners
        for (int x = 2; x < w - 2; x++) { im.setRGB(x, 0, 0xFF000000); im.setRGB(x, h - 1, 0xFF000000); }
        for (int y = 2; y < h - 2; y++) { im.setRGB(0, y, 0xFF000000); im.setRGB(w - 1, y, 0xFF000000); }
        im.setRGB(1, 1, 0xFF000000); im.setRGB(w - 2, 1, 0xFF000000);
        im.setRGB(1, h - 2, 0xFF000000); im.setRGB(w - 2, h - 2, 0xFF000000);
        for (int[] c : new int[][]{{0, 0}, {1, 0}, {0, 1}, {w - 1, 0}, {w - 2, 0}, {w - 1, 1}, {0, h - 1}, {1, h - 1}, {0, h - 2}, {w - 1, h - 1}, {w - 2, h - 1}, {w - 1, h - 2}}) {
            im.setRGB(c[0], c[1], 0);
        }
        // highlight / shadow bevel
        for (int x = 2; x < w - 3; x++) { im.setRGB(x, 1, 0xFFFFFFFF); im.setRGB(x, 2, 0xFFFFFFFF); }
        for (int y = 2; y < h - 3; y++) { im.setRGB(1, y, 0xFFFFFFFF); im.setRGB(2, y, 0xFFFFFFFF); }
        for (int x = 3; x < w - 2; x++) { im.setRGB(x, h - 2, 0xFF555555); im.setRGB(x, h - 3, 0xFF555555); }
        for (int y = 3; y < h - 2; y++) { im.setRGB(w - 2, y, 0xFF555555); im.setRGB(w - 3, y, 0xFF555555); }

        slot(im, 12, 24);  // material
        bigSlot(im, 8, 64);  // result
        // arrow from material down to result
        int ax = 20;
        for (int y = 45; y < 58; y++) { im.setRGB(ax, y, 0xFF8B8B8B); im.setRGB(ax + 1, y, 0xFF8B8B8B); }
        for (int i = 0; i < 5; i++) for (int x = ax - 4 + i; x <= ax + 5 - i; x++) im.setRGB(x, 57 + i, 0xFF8B8B8B);
        // inventory
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) slot(im, 54 + col * 18, 131 + row * 18);
        for (int col = 0; col < 9; col++) slot(im, 54 + col * 18, 189);
        return im;
    }

    static void slot(BufferedImage im, int x, int y) {
        for (int i = 0; i < 18; i++) for (int j = 0; j < 18; j++) {
            int c = 0xFF8B8B8B;
            if (i == 17 || j == 17) c = 0xFFFFFFFF;
            if (i == 0 || j == 0) c = 0xFF373737;
            if ((i == 0 && j == 17) || (i == 17 && j == 0)) c = 0xFF8B8B8B;
            im.setRGB(x + i, y + j, c);
        }
    }

    static void bigSlot(BufferedImage im, int x, int y) {
        for (int i = 0; i < 26; i++) for (int j = 0; j < 26; j++) {
            int c = 0xFF8B8B8B;
            if (i == 25 || j == 25) c = 0xFFFFFFFF;
            if (i == 0 || j == 0) c = 0xFF373737;
            im.setRGB(x + i, y + j, c);
        }
    }
}
