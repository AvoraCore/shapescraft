package dev.shapescraft;

import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public final class ShapesCraft implements ModInitializer {
    public static final String MOD_ID = "shapescraft";

    @Override
    public void onInitialize() {
        ModRegistry.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
