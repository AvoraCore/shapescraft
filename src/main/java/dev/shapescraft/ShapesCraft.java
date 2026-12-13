package dev.shapescraft;

import dev.shapescraft.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ShapesCraft.MOD_ID)
public final class ShapesCraft {
    public static final String MOD_ID = "shapescraft";

    public ShapesCraft(IEventBus modBus) {
        ModRegistry.register(modBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
