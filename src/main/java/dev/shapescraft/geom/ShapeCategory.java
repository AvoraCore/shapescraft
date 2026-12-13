package dev.shapescraft.geom;

public enum ShapeCategory {
    BASIC, SLOPE, ROUND, ARCH, CLASSIC, WINDOW, RAILING;

    public String translationKey() {
        return "category.shapescraft." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
