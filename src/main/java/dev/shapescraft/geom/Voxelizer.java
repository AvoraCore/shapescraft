package dev.shapescraft.geom;

//? if <26.2 {
/*import net.minecraft.world.phys.shapes.BooleanOp;
*///?} else {
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.CubeVoxelShape;
//?}
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Turns a mesh into a collision shape by sampling a regular grid and testing each cell
 * centre against every solid with a ray parity test.
 */
public final class Voxelizer {
    public static final int RESOLUTION = 16;
    /** Width of the merged steps on slopes, in 1/16 of a block. */
    private static final int GROUP = 4;

    // slightly skewed ray direction so we never run exactly along an edge
    private static final float DX = 1f, DY = 0.000731f, DZ = 0.001379f;

    private Voxelizer() {
    }

    public static VoxelShape voxelize(Mesh mesh) {
        int r = RESOLUTION;
        float step = 1f / r;
        boolean[][][] cells = new boolean[r][r][r];
        for (int x = 0; x < r; x++) {
            for (int y = 0; y < r; y++) {
                for (int z = 0; z < r; z++) {
                    cells[x][y][z] = inside(mesh, (x + 0.5f) * step, (y + 0.5f) * step, (z + 0.5f) * step);
                }
            }
        }
        smoothSlopes(cells);
        //? if <26.2 {
        /*// join one box per run of solid cells along z; the result is optimized once at the end
        VoxelShape shape = Shapes.empty();
        *///?} else {
        BitSetDiscreteVoxelShape bits = new BitSetDiscreteVoxelShape(r, r, r);
        //?}
        boolean any = false;
        for (int x = 0; x < r; x++) {
            for (int y = 0; y < r; y++) {
                //? if <26.2 {
                /*int z = 0;
                while (z < r) {
                    if (!cells[x][y][z]) {
                        z++;
                        continue;
                    }
                    int start = z;
                    while (z < r && cells[x][y][z]) z++;
                    VoxelShape box = Shapes.create(x * step, y * step, start * step, (x + 1) * step, (y + 1) * step, z * step);
                    shape = Shapes.joinUnoptimized(shape, box, BooleanOp.OR);
                    any = true;
                *///?} else {
                for (int z = 0; z < r; z++) {
                    if (cells[x][y][z]) {
                        bits.fill(x, y, z);
                        any = true;
                    }
                //?}
                }
            }
        }
        //? if <26.2 {
        /*return any ? shape.optimize() : Shapes.empty();
        *///?} else {
        return any ? new CubeVoxelShape(bits).optimize() : Shapes.empty();
        //?}
    }

    /**
     * Turns fine 1/16 staircases on sloped and curved surfaces into steps 4/16 wide.
     * When stepping up, an entity takes the lowest step that gets it any further, so on a
     * 1/16 staircase it climbs one tiny step per tick and walking up crawls; with 4/16
     * wide steps it keeps its normal speed. Only areas where every column is one solid
     * run whose top and bottom change gradually are merged, so thin or detailed parts keep
     * their exact collision.
     */
    static void smoothSlopes(boolean[][][] cells) {
        int r = RESOLUTION;
        int[][] bottom = new int[r][r];
        int[][] top = new int[r][r];
        for (int x = 0; x < r; x++) {
            for (int z = 0; z < r; z++) {
                int lo = -1, hi = -1, runs = 0;
                for (int y = 0; y < r; y++) {
                    if (cells[x][y][z]) {
                        if (y == 0 || !cells[x][y - 1][z]) runs++;
                        if (lo < 0) lo = y;
                        hi = y + 1;
                    }
                }
                bottom[x][z] = runs == 1 ? lo : runs == 0 ? -1 : -2;
                top[x][z] = runs == 1 ? hi : runs == 0 ? -1 : -2;
            }
        }
        int c0 = GROUP / 2 - 1, c1 = GROUP / 2;
        for (int gx = 0; gx < r; gx += GROUP) {
            for (int gz = 0; gz < r; gz += GROUP) {
                fillThinEnds(bottom, top, gx, gz);
                if (!gradual(bottom, top, gx, gz)) continue;
                int lo = Math.round((bottom[gx + c0][gz + c0] + bottom[gx + c1][gz + c0]
                        + bottom[gx + c0][gz + c1] + bottom[gx + c1][gz + c1]) / 4f);
                int hi = Math.round((top[gx + c0][gz + c0] + top[gx + c1][gz + c0]
                        + top[gx + c0][gz + c1] + top[gx + c1][gz + c1]) / 4f);
                for (int x = gx; x < gx + GROUP; x++) {
                    for (int z = gz; z < gz + GROUP; z++) {
                        for (int y = 0; y < r; y++) cells[x][y][z] = y >= lo && y < hi;
                    }
                }
            }
        }
    }

    /**
     * Where a slope runs out at the floor (or the ceiling) its last columns are empty;
     * they count as zero height there so the end of the slope gets merged too.
     */
    private static void fillThinEnds(int[][] bottom, int[][] top, int gx, int gz) {
        boolean empty = false, floor = true, ceiling = true, solid = false;
        for (int x = gx; x < gx + GROUP; x++) {
            for (int z = gz; z < gz + GROUP; z++) {
                if (top[x][z] == -1) {
                    empty = true;
                } else if (top[x][z] >= 0) {
                    solid = true;
                    floor &= bottom[x][z] == 0;
                    ceiling &= top[x][z] == RESOLUTION;
                }
            }
        }
        if (!empty || !solid || !(floor || ceiling)) return;
        int level = floor ? 0 : RESOLUTION;
        for (int x = gx; x < gx + GROUP; x++) {
            for (int z = gz; z < gz + GROUP; z++) {
                if (top[x][z] == -1) {
                    bottom[x][z] = level;
                    top[x][z] = level;
                }
            }
        }
    }

    /** Whether every column of the group is one run and neighbours differ by 2/16 at most. */
    private static boolean gradual(int[][] bottom, int[][] top, int gx, int gz) {
        boolean varies = false;
        for (int x = gx; x < gx + GROUP; x++) {
            for (int z = gz; z < gz + GROUP; z++) {
                if (top[x][z] < 0) return false;
                if (x > gx && (Math.abs(top[x][z] - top[x - 1][z]) > 2 || Math.abs(bottom[x][z] - bottom[x - 1][z]) > 2)) return false;
                if (z > gz && (Math.abs(top[x][z] - top[x][z - 1]) > 2 || Math.abs(bottom[x][z] - bottom[x][z - 1]) > 2)) return false;
                varies |= top[x][z] != top[gx][gz] || bottom[x][z] != bottom[gx][gz];
            }
        }
        return varies;
    }

    public static boolean inside(Mesh mesh, float px, float py, float pz) {
        int[] hits = new int[mesh.solids()];
        for (Face f : mesh.faces()) {
            int n = f.corners();
            for (int i = 1; i + 1 < n; i++) {
                if (rayHitsTriangle(px, py, pz, f, 0, i, i + 1)) {
                    hits[f.solid()]++;
                }
            }
        }
        for (int h : hits) {
            if ((h & 1) == 1) return true;
        }
        return false;
    }

    private static boolean rayHitsTriangle(float ox, float oy, float oz, Face f, int a, int b, int c) {
        float e1x = f.x(b) - f.x(a), e1y = f.y(b) - f.y(a), e1z = f.z(b) - f.z(a);
        float e2x = f.x(c) - f.x(a), e2y = f.y(c) - f.y(a), e2z = f.z(c) - f.z(a);
        float px = DY * e2z - DZ * e2y;
        float py = DZ * e2x - DX * e2z;
        float pz = DX * e2y - DY * e2x;
        float det = e1x * px + e1y * py + e1z * pz;
        if (Math.abs(det) < 1e-9f) return false;
        float inv = 1f / det;
        float tx = ox - f.x(a), ty = oy - f.y(a), tz = oz - f.z(a);
        float u = (tx * px + ty * py + tz * pz) * inv;
        if (u < 0 || u > 1) return false;
        float qx = ty * e1z - tz * e1y;
        float qy = tz * e1x - tx * e1z;
        float qz = tx * e1y - ty * e1x;
        float v = (DX * qx + DY * qy + DZ * qz) * inv;
        if (v < 0 || u + v > 1) return false;
        float t = (e2x * qx + e2y * qy + e2z * qz) * inv;
        return t > 0;
    }
}
