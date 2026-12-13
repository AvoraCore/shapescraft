package dev.shapescraft.geom;

import net.minecraft.core.Direction;

/**
 * How a shape is turned in the world. Shapes are modelled facing north (their "back"
 * towards negative Z) and resting on the floor.
 *
 * <p>{@code up} is the world direction the shape's own top points to. With {@code UP} the
 * piece stands on the floor, or hangs from the ceiling when {@code upsideDown} is set. With a
 * horizontal {@code up} the piece lies on its side against a wall: it is first spun by
 * {@code facing} about its own vertical axis, then tipped over so its top points to {@code up}.
 * Together that gives all 24 ways to turn a block.
 */
public record Orientation(Direction facing, boolean upsideDown, Direction up) {
    public static final Orientation DEFAULT = new Orientation(Direction.NORTH, false, Direction.UP);
    public static final int COUNT = 24;

    public Orientation(Direction facing, boolean upsideDown) {
        this(facing, upsideDown, Direction.UP);
    }

    public boolean onWall() {
        return up != Direction.UP;
    }

    /** Ceiling pieces are mirrored, not turned, so their face winding flips. */
    public boolean mirrors() {
        return upsideDown && !onWall();
    }

    public int index() {
        if (!onWall()) return facing.get2DDataValue() * 2 + (upsideDown ? 1 : 0);
        return 8 + up.get2DDataValue() * 4 + facing.get2DDataValue();
    }

    void apply(float x, float y, float z, float[] out, int at) {
        float[] h = yaw(facing, x, z);
        if (!onWall()) {
            out[at] = h[0];
            out[at + 1] = upsideDown ? 1 - y : y;
            out[at + 2] = h[1];
            return;
        }
        // tip over so the top points north (the back ends up at the bottom), then turn north to "up"
        float[] w = yaw(up, h[0], 1 - y);
        out[at] = w[0];
        out[at + 1] = h[1];
        out[at + 2] = w[1];
    }

    /** Turns a point about the block's vertical axis so that north goes to {@code to}. */
    private static float[] yaw(Direction to, float x, float z) {
        return switch (to) {
            case EAST -> new float[]{1 - z, x};
            case SOUTH -> new float[]{1 - x, 1 - z};
            case WEST -> new float[]{z, 1 - x};
            default -> new float[]{x, z};
        };
    }
}
