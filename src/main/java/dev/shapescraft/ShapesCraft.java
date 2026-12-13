package dev.shapescraft;

import dev.shapescraft.registry.ModRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public final class ShapesCraft implements ModInitializer {
    public static final String MOD_ID = "shapescraft";

    @Override
    public void onInitialize() {
        ModRegistry.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
