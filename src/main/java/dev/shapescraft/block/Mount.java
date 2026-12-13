package dev.shapescraft.block;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;

/** Whether a shaped piece stands on the floor or ceiling, or lies on its side with its top towards a direction. */
public enum Mount implements StringRepresentable {
    FLOOR("floor", Direction.UP),
    NORTH("north", Direction.NORTH),
    EAST("east", Direction.EAST),
    SOUTH("south", Direction.SOUTH),
    WEST("west", Direction.WEST);

    private final String name;
    private final Direction up;

    Mount(String name, Direction up) {
        this.name = name;
        this.up = up;
    }

    /** The world direction the piece's own top points to. */
    public Direction up() {
        return up;
    }

    public static Mount pointingTo(Direction up) {
        return switch (up) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> FLOOR;
        };
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
